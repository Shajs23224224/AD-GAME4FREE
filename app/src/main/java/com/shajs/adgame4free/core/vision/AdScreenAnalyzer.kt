package com.shajs.adgame4free.core.vision

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.shajs.adgame4free.core.model.ScreenKind
import com.shajs.adgame4free.core.model.ScreenObservation
import com.shajs.adgame4free.core.learning.AdaptiveLearningStore
import java.util.Locale

/**
 * Local-only visual analysis. It never taps, clicks, or stores recognized ad text.
 * A close candidate is a visual hint, not authorization to interact with it.
 */
class AdScreenAnalyzer {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private var learningStore: AdaptiveLearningStore? = null

    fun attachLearningStore(store: AdaptiveLearningStore) { learningStore = store }

    fun analyze(bitmap: Bitmap, onResult: (ScreenObservation) -> Unit) {
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { result -> onResult(classify(result, bitmap.width, bitmap.height)) }
            .addOnFailureListener {
                onResult(ScreenObservation(
                    kind = ScreenKind.UNKNOWN,
                    confidence = 0f,
                    summary = "No se pudo analizar este fotograma."
                ))
            }
    }

    private fun classify(result: Text, width: Int, height: Int): ScreenObservation {
        val elements = result.textBlocks.flatMap { block ->
            block.lines.flatMap { line -> line.elements }
        }
        val normalized = elements.map { it.text.lowercase(Locale.ROOT).trim() }
        val adSignals = normalized.count { token ->
            token in AD_TERMS || AD_PHRASES.any { phrase -> token.contains(phrase) }
        }
        val skipDetected = normalized.any { it in SKIP_TERMS }
        val closeCandidates = elements.count { element ->
            val box = element.boundingBox ?: Rect()
            val token = element.text.trim().lowercase(Locale.ROOT)
            val inCorner = box.centerX() > width * 0.70f && box.centerY() < height * 0.35f
            inCorner && (token in CLOSE_TERMS || looksLikeCloseGlyph(token))
        }

        val screenArea = width.toLong() * height.toLong()
        val textArea = elements.mapNotNull { it.boundingBox }
            .sumOf { it.width().toLong() * it.height().toLong() }
        val sparseScreen = screenArea > 0 && textArea.toDouble() / screenArea < 0.22
        val hasAdSignal = adSignals > 0 || skipDetected

        val kind = when {
            hasAdSignal && (skipDetected || closeCandidates > 0 || sparseScreen) ->
                ScreenKind.POSSIBLE_AD_FULLSCREEN
            hasAdSignal -> ScreenKind.POSSIBLE_AD_EMBEDDED
            elements.isNotEmpty() -> ScreenKind.NO_AD_SIGNAL
            else -> ScreenKind.UNKNOWN
        }
        val confidence = when {
            kind == ScreenKind.POSSIBLE_AD_FULLSCREEN -> (0.52f + adSignals * 0.08f +
                (if (skipDetected) 0.12f else 0f) + (if (closeCandidates > 0) 0.08f else 0f)).coerceAtMost(0.92f)
            kind == ScreenKind.POSSIBLE_AD_EMBEDDED -> (0.45f + adSignals * 0.08f).coerceAtMost(0.78f)
            kind == ScreenKind.NO_AD_SIGNAL -> 0.60f
            else -> 0.10f
        }
        val summary = when (kind) {
            ScreenKind.POSSIBLE_AD_FULLSCREEN -> "Posible anuncio a pantalla completa. Revisión visual pendiente."
            ScreenKind.POSSIBLE_AD_EMBEDDED -> "Posibles señales de anuncio integrado en la pantalla."
            ScreenKind.NO_AD_SIGNAL -> "No se encontraron señales suficientes de anuncio."
            ScreenKind.UNKNOWN -> "Pantalla no identificable con confianza."
        }
        val signature = learningStore?.signature(kind.name, closeCandidates, skipDetected).orEmpty()
        val learnedConfidence = if (signature.isNotEmpty()) learningStore?.adjustConfidence(signature, confidence) ?: confidence else confidence
        return ScreenObservation(kind, learnedConfidence, closeCandidates, skipDetected, summary = summary)
    }

    private fun looksLikeCloseGlyph(value: String): Boolean =
        value == "×" || value == "✕" || value == "✖"

    fun close() = recognizer.close()

    private companion object {
        val AD_TERMS = setOf("ad", "ads", "advertisement", "advertising", "anuncio", "publicidad", "sponsored", "patrocinado")
        val AD_PHRASES = setOf("watch", "reward", "continue", "continue watching")
        val SKIP_TERMS = setOf("skip", "omitir", "saltar", "close", "cerrar")
        val CLOSE_TERMS = setOf("x", "×", "✕", "✖", "close", "cerrar")
    }
}
