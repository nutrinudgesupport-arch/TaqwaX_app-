package com.taqwax.app.service.aiblur

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.CompatibilityList
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import timber.log.Timber
import java.nio.MappedByteBuffer

class NsfwClassifierHelper(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var gpuDelegate: GpuDelegate? = null
    
    // Model architecture config (assuming standard MobileNetV2 based NSFW classifier)
    private val modelName = "nsfw_classifier.tflite"
    private val inputImageWidth = 224
    private val inputImageHeight = 224
    
    // Threshold required to trigger a blurred screen
    private val nsfwThreshold = 0.85f

    init {
        setupInterpreter()
    }

    private fun setupInterpreter() {
        try {
            val model: MappedByteBuffer = FileUtil.loadMappedFile(context, modelName)
            val options = Interpreter.Options()

            val compatList = CompatibilityList()
            if (compatList.isDelegateSupportedOnThisDevice) {
                val delegateOptions = compatList.bestOptionsForThisDevice
                gpuDelegate = GpuDelegate(delegateOptions)
                options.addDelegate(gpuDelegate)
                Timber.d("TFLite: GPU Delegate successfully initialized.")
            } else {
                options.setNumThreads(4)
                Timber.d("TFLite: Falling back to CPU with 4 threads.")
            }

            interpreter = Interpreter(model, options)
        } catch (e: Exception) {
            Timber.e(e, "TFLite: Failed to initialize the interpreter. Ensure model exists in assets.")
        }
    }

    fun isNsfw(bitmap: Bitmap): Boolean {
        if (interpreter == null) return false

        try {
            // 1. Process image for TFLite MobileNetV2 architecture
            var tensorImage = TensorImage(DataType.FLOAT32)
            tensorImage.load(bitmap)

            val imageProcessor = ImageProcessor.Builder()
                .add(ResizeOp(inputImageHeight, inputImageWidth, ResizeOp.ResizeMethod.BILINEAR))
                .add(NormalizeOp(0f, 255f)) // Normalize 0..1
                .build()

            tensorImage = imageProcessor.process(tensorImage)

            // 2. Prepare output tensor (assuming model outputs classes: e.g., 0: NSFW, 1: SFW, etc.)
            // Adjust bounds/shape based on the exact tflite model you drop into assets.
            // Example: [1, 2] -> index 0 contains NSFW probability.
            val probabilityBuffer = Array(1) { FloatArray(2) }

            // 3. Run Inference
            val startTime = System.currentTimeMillis()
            interpreter?.run(tensorImage.buffer, probabilityBuffer)
            val endTime = System.currentTimeMillis()
            
            val nsfwProbability = probabilityBuffer[0][0] // Assuming index 0 is NSFW
            val isExplicit = nsfwProbability >= nsfwThreshold

            Timber.i("TFLite Inference time: ${endTime - startTime}ms | NSFW Prob: $nsfwProbability | Triggered: $isExplicit")
            
            return isExplicit
        } catch (e: Exception) {
            Timber.e(e, "TFLite: Error running inference on frame.")
            return false
        }
    }

    fun close() {
        interpreter?.close()
        gpuDelegate?.close()
        interpreter = null
        gpuDelegate = null
    }
}
