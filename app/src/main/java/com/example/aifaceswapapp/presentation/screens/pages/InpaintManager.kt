package com.example.aifaceswapapp.presentation.screens.pages

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import java.nio.ByteBuffer
import java.nio.ByteOrder

class InpaintManager(context: Context) {
    private var interpreter: Interpreter? = null
    private val modelPath = "deepfillv2.tflite"
    private val inputSize = 256 // DeepFill v2 standard size

    init {
        try {
            val model = FileUtil.loadMappedFile(context, modelPath)
            val options = Interpreter.Options()
            interpreter = Interpreter(model, options)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun inpaint(originalBitmap: Bitmap, maskBitmap: Bitmap): Bitmap? {
        val interp = interpreter ?: return null

        // 1. Prepare Inputs
        // Image Input: [1, 256, 256, 3]
        // Mask Input: [1, 256, 256, 1]
        
        val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, inputSize, inputSize, true)
        val resizedMask = Bitmap.createScaledBitmap(maskBitmap, inputSize, inputSize, true)
        
        val imgBuffer = convertBitmapToByteBuffer(resizedBitmap)
        val maskBuffer = convertMaskToByteBuffer(resizedMask)
        
        val inputs = arrayOf<Any>(imgBuffer, maskBuffer)
        
        // Output: [1, 256, 256, 3]
        val outputBuffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
        outputBuffer.order(ByteOrder.nativeOrder())
        val outputs = mutableMapOf<Int, Any>()
        outputs[0] = outputBuffer
        
        try {
            interp.runForMultipleInputsOutputs(inputs, outputs)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        
        // 2. Convert Output back to Bitmap
        outputBuffer.rewind()
        val resultBitmap = Bitmap.createBitmap(inputSize, inputSize, Bitmap.Config.ARGB_8888)
        for (y in 0 until inputSize) {
            for (x in 0 until inputSize) {
                val r = (outputBuffer.float * 255).toInt().coerceIn(0, 255)
                val g = (outputBuffer.float * 255).toInt().coerceIn(0, 255)
                val b = (outputBuffer.float * 255).toInt().coerceIn(0, 255)
                resultBitmap.setPixel(x, y, Color.rgb(r, g, b))
            }
        }
        
        // Scale back to original size
        return Bitmap.createScaledBitmap(resultBitmap, originalBitmap.width, originalBitmap.height, true)
    }

    private fun convertBitmapToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 3 * 4)
        byteBuffer.order(ByteOrder.nativeOrder())
        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        for (pixel in pixels) {
            byteBuffer.putFloat((Color.red(pixel) / 255.0f))
            byteBuffer.putFloat((Color.green(pixel) / 255.0f))
            byteBuffer.putFloat((Color.blue(pixel) / 255.0f))
        }
        return byteBuffer
    }

    private fun convertMaskToByteBuffer(bitmap: Bitmap): ByteBuffer {
        val byteBuffer = ByteBuffer.allocateDirect(1 * inputSize * inputSize * 1 * 4)
        byteBuffer.order(ByteOrder.nativeOrder())
        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        for (pixel in pixels) {
            // Mask is 1 for pixels to be removed, 0 for others
            val alpha = Color.alpha(pixel)
            byteBuffer.putFloat(if (alpha > 50) 1.0f else 0.0f)
        }
        return byteBuffer
    }
    
    fun close() {
        interpreter?.close()
    }
}
