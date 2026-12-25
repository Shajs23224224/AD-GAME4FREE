package com.shajs.adgame4free.core.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.Rect
import com.shajs.adgame4free.core.learning.AdaptiveLearningStore
import com.shajs.adgame4free.core.diagnostics.LocalStatsStore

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
        if (root.packageName?.toString() != targetPackage) {
            root.recycle()
            return
        }
        if (!containsAdEvidence(root)) {
            root.recycle()
            return
        }

        val candidates = findCloseControls(root)
        if (candidates.size != 1) {
            candidates.forEach { it.second.recycle() }
            root.recycle()
            publish(if (candidates.isEmpty())
                "Señales de anuncio detectadas; esperando un control de cierre inequívoco."
            else "Hay varios controles posibles. No se realizará ninguna acción.")
            return
        }
        val label = candidates.single().first
        val clickable = candidates.single().second
        lastClickedLabel = label
        lastActionAt = now
        verificationPending = true
        LocalStatsStore(this).recordCloseAttempt()
        val clicked = clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        clickable.recycle()
        root.recycle()
        if (!clicked) {
            LocalStatsStore(this).recordCloseResult(false)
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
                if (node !== root) node.recycle()
                stack.forEach { it.recycle() }
                return true
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let(stack::add)
            if (node !== root) node.recycle()
        }
        return hasFreshVisualAdSignal()
    }

    private fun hasFreshVisualAdSignal(): Boolean {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val kind = prefs.getString("last_visual_kind", "UNKNOWN")
        val confidence = prefs.getFloat("last_visual_confidence", 0f)
        val observedAt = prefs.getLong("last_visual_at", 0L)
        val fresh = System.currentTimeMillis() - observedAt <= VISUAL_SIGNAL_MAX_AGE_MS
        return fresh && confidence >= MIN_VISUAL_CONFIDENCE &&
            kind in setOf("POSSIBLE_AD_FULLSCREEN", "POSSIBLE_AD_EMBEDDED")
    }

    private fun findCloseControls(root: AccessibilityNodeInfo): List<Pair<String, AccessibilityNodeInfo>> {
        val display = resources.displayMetrics
        val screenWidth = display.widthPixels
        val screenHeight = display.heightPixels
        val found = mutableListOf<Pair<String, AccessibilityNodeInfo>>()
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
                if ((explicitClose || xGlyph) && node.isClickable) {
                    found.add(label to AccessibilityNodeInfo.obtain(node))
                }
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let(stack::add)
            if (node !== root) node.recycle()
        }
        stack.forEach { it.recycle() }
        return found
    }

    private fun verifyDismissal(targetPackage: String, label: String) {
        val root = rootInActiveWindow
        val foregroundPackage = root?.packageName?.toString()
        val stillLooksLikeAd = root != null && foregroundPackage == targetPackage && containsAdEvidence(root)
        root?.recycle()
        verificationPending = false
        val signature = getSharedPreferences(PREFS, MODE_PRIVATE).getString("last_visual_signature", "").orEmpty()
        when {
            root == null -> publish("No se pudo verificar el resultado. No se repetirá automáticamente.")
            foregroundPackage != targetPackage -> publish("La app objetivo dejó de estar en primer plano. Verificación incompleta; no se repetirá.")
            stillLooksLikeAd -> {
                AdaptiveLearningStore(this).recordOutcome(signature, false)
                LocalStatsStore(this).recordCloseResult(false)
                publish("El anuncio sigue visible tras intentar «$label». No se repetirá automáticamente.")
            }
            else -> {
                AdaptiveLearningStore(this).recordOutcome(signature, true)
                LocalStatsStore(this).recordCloseResult(true)
                publish("La app objetivo sigue en primer plano y el contenido publicitario ya no aparece en el árbol accesible.")
            }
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
        private const val MIN_VISUAL_CONFIDENCE = 0.65f
        private const val VISUAL_SIGNAL_MAX_AGE_MS = 3200L
        private val AD_MARKERS = listOf("advertisement", "advertising", "sponsored", "anuncio", "publicidad", "patrocinado")
        private val CLOSE_LABELS = setOf("close", "cerrar", "dismiss", "cerrar anuncio", "x", "×", "✕", "✖")
    }
}
