package com.sciencekiduniya.smartfingercontrol

import android.content.Context
import android.os.SystemClock
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.MediaImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.hypot

class HandGestureDetector(
    context: Context,
    private val onGesture: (String) -> Unit
) {
    private val lastSent = AtomicLong(0)
    private val landmarker: HandLandmarker? = try {
        val base = BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build()
        HandLandmarker.createFromOptions(
            context,
            HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(base)
                .setRunningMode(RunningMode.VIDEO)
                .setNumHands(1)
                .setMinHandDetectionConfidence(0.55f)
                .setMinTrackingConfidence(0.5f)
                .build()
        )
    } catch (_: Exception) { null }

    fun analyze(proxy: ImageProxy) {
        try {
            val mediaImage = proxy.image ?: return
            val mpImage = MediaImageBuilder(mediaImage)
                .setRotation(proxy.imageInfo.rotationDegrees)
                .build()
            val result = landmarker?.detectForVideo(mpImage, SystemClock.uptimeMillis()) ?: return
            val hand = result.landmarks().firstOrNull() ?: return
            if (hand.size < 21) return

            fun up(tip: Int, pip: Int) = hand[tip].y() < hand[pip].y()
            val index = up(8, 6)
            val middle = up(12, 10)
            val ring = up(16, 14)
            val pinky = up(20, 18)
            val thumbIndex = hypot(
                (hand[4].x() - hand[8].x()).toDouble(),
                (hand[4].y() - hand[8].y()).toDouble()
            )
            val fingersUp = listOf(index, middle, ring, pinky).count { it }

            val command = when {
                thumbIndex < 0.045 -> "TAP"
                fingersUp == 4 -> "NOTIFICATIONS"
                fingersUp == 3 -> "HOME"
                index && middle && !ring && !pinky -> "SCROLL_DOWN"
                index && !middle && !ring && !pinky -> "SCROLL_UP"
                fingersUp == 0 -> "BACK"
                else -> null
            }

            if (command != null) {
                val now = SystemClock.elapsedRealtime()
                val previous = lastSent.get()
                if (now - previous > 1400 && lastSent.compareAndSet(previous, now)) {
                    onGesture(command)
                }
            }
        } catch (_: Exception) {
            // Ignore an occasional camera frame; next frame will be analyzed.
        } finally {
            proxy.close()
        }
    }
}
