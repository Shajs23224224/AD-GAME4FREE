package com.shajs.adgame4free.core.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import com.shajs.adgame4free.core.model.ScreenKind

/**
 * Conservative ad-dismiss helper.
 * Requires an explicit target package configured by the user, ad-related UI text,
 * and a clickable, clearly-labelled close control. Never clicks ad creatives.
 */
class AdDismissAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var lastActionAt = 0L
    private var verificationPending = false
    private var lastClickedLabel = ""

    override fun onServiceConnected() {
        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or AccessibilityEvent.TYPE_WINDOWS_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 350
            flags = flags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        publish("Servicio de accesibilidad conectado. Esperando la app objetivo.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || verificationPending) return
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return
        val targetPackage = prefs.getString(KEY_TARGET_PACKAGE, "").orEmpty()
        if (targetPackage.isBlank() || event.packageName?.toString() != targetPackage) return
        val now = System.currentTimeMillis()
        if (now - lastActionAt < ACTION_COOLDOWN_MS) return

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != targetPackage) return
        if (!containsAdEvidence(root)) return

        val candidate = findCloseControl(root) ?: run {
            publish("Señales de anuncio detectadas; todavía no hay un control de cierre seguro.")
            return
        }
        val label = candidate.first
        val clickable = candidate.second
        lastClickedLabel = label
        lastActionAt = now
        verificationPending = true
        val clicked = clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        clickable.recycle()
        root.recycle()
        if (!clicked) {
            verificationPending = false
            publish("Se encontró un posible cierre, pero Android no permitió activarlo.")
            return
        }
        publish("Control de cierre activado. Verificando que el anuncio desaparezca…")
        handler.postDelayed({ verifyDismissal(targetPackage, label) }, VERIFY_DELAY_MS)
    }

    private fun containsAdEvidence(root: AccessibilityNodeInfo): Boolean {
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        var visited = 0
        while (stack.isNotEmpty() && visited < MAX_NODES) {
            val node = stack.removeFirst()
            visited++
            val text = (node.text?.toString().orEmpty() + " " +
                node.contentDescription?.toString().orEmpty()).lowercase()
            if (AD_MARKERS.any { marker -> text.contains(marker) }) {
                stack.forEach { it.recycle() }
                return true
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let(stack::add)
            if (node !== root) node.recycle()
        }
        return false
    }

    private fun findCloseControl(root: AccessibilityNodeInfo): Pair<String, AccessibilityNodeInfo>? {
        val display = resources.displayMetrics
        val screenWidth = display.widthPixels
        val screenHeight = display.heightPixels
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        var visited = 0
        while (stack.isNotEmpty() && visited < MAX_NODES) {
            val node = stack.removeFirst()
            visited++
            val text = node.text?.toString()?.trim()?.lowercase().orEmpty()
            val desc = node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()
            val label = when {
                text in CLOSE_LABELS -> text
                desc in CLOSE_LABELS -> desc
                else -> ""
            }
            if (label.isNotEmpty() && node.isVisibleToUser && node.isEnabled) {
                val bounds = Rect().also(node::getBoundsInScreen)
                val inTopRight = bounds.centerX() > screenWidth * 0.62f &&
                    bounds.centerY() < screenHeight * 0.42f
                val explicitClose = label in setOf("close", "cerrar", "dismiss", "cerrar anuncio")
                val xGlyph = label in setOf("x", "×", "✕", "✖") &&
                    inTopRight && (node.isClickable ||
                    node.className?.toString()?.contains("Button", true) == true)
                if ((explicitClose || xGlyph) && (node.isClickable || node.parent?.isClickable == true)) {
                    val clickable = if (node.isClickable) AccessibilityNodeInfo.obtain(node)
                        else AccessibilityNodeInfo.obtain(node.parent)
                    stack.forEach { it.recycle() }
                    node.recycle()
                    return label to clickable
                }
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let(stack::add)
            if (node !== root) node.recycle()
        }
        return null
    }

    private fun verifyDismissal(targetPackage: String, label: String) {
        val root = rootInActiveWindow
        val stillLooksLikeAd = root != null &&
            root.packageName?.toString() == targetPackage && containsAdEvidence(root)
        root?.recycle()
        verificationPending = false
        if (stillLooksLikeAd) {
            publish("El anuncio sigue visible tras intentar «$label». No se repetirá automáticamente.")
        } else {
            publish("El contenido publicitario anterior ya no está visible. Verificación visual pendiente.")
        }
    }

    private fun publish(message: String) {
        sendBroadcast(Intent(ACTION_STATUS).setPackage(packageName).putExtra(EXTRA_MESSAGE, message))
    }

    override fun onInterrupt() {
        verificationPending = false
        publish("Android interrumpió el servicio de accesibilidad.")
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    companion object {
        const val ACTION_STATUS = "com.shajs.adgame4free.ACCESSIBILITY_STATUS"
        const val EXTRA_MESSAGE = "message"
        const val PREFS = "ad_game4free_settings"
        const val KEY_TARGET_PACKAGE = "target_package"
        const val KEY_ENABLED = "safe_close_enabled"
        private const val ACTION_COOLDOWN_MS = 5000L
        private const val VERIFY_DELAY_MS = 1400L
        private const val MAX_NODES = 500
        private val AD_MARKERS = listOf("advertisement", "advertising", "sponsored", "anuncio", "publicidad", "patrocinado")
        private val CLOSE_LABELS = setOf("close", "cerrar", "dismiss", "cerrar anuncio", "x", "×", "✕", "✖")
    }
}
