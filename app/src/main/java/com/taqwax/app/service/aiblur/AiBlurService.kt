package com.taqwax.app.service.aiblur

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.taqwax.app.MainActivity
import com.taqwax.app.R
import com.taqwax.app.TaqwaXApp
import java.io.ByteArrayOutputStream
import android.graphics.Bitmap
import kotlinx.coroutines.*
import timber.log.Timber

/**
 * On-Device AI Blur Service utilizing MediaProjection to intercept frames
 * and TFLite to classify NSFW content in real-time.
 */
class AiBlurService : Service() {

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    
    private var windowManager: WindowManager? = null
    private var blurOverlayView: android.view.View? = null
    private var isOverlayShowing = false
    
    private var nsfwClassifier: NsfwClassifierHelper? = null

    companion object {
        const val ACTION_START = "com.taqwax.app.START_AI_BLUR"
        const val ACTION_STOP = "com.taqwax.app.STOP_AI_BLUR"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "data"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
                val data = intent.getParcelableExtra<Intent>(EXTRA_DATA)
                if (resultCode != 0 && data != null) {
                    startAiBlur(resultCode, data)
                } else {
                    stopSelf()
                }
            }
            ACTION_STOP -> stopAiBlur()
        }
        return START_NOT_STICKY
    }

    private fun startAiBlur(resultCode: Int, data: Intent) {
        Timber.d("Starting AI Blur Service...")
        startForeground(102, createNotification()) // Required for MediaProjection

        // Initialize TFLite model safely
        nsfwClassifier = NsfwClassifierHelper(this)

        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = mpm.getMediaProjection(resultCode, data)

        if (mediaProjection == null) {
            Timber.e("MediaProjection is null")
            stopSelf()
            return
        }

        setupImageReader()
        setupOverlayView()
        
        // Start processing frames
        processFrames()
    }

    private fun setupImageReader() {
        val dm = resources.displayMetrics
        val width = dm.widthPixels / 2 // Downscale for faster TFLite inference
        val height = dm.heightPixels / 2 
        val density = dm.densityDpi

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "TaqwaX_ScreenCapture",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, null
        )
    }

    private fun setupOverlayView() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        // In a real implementation we would inflate an XML layout with a blur/overlay
        // For now, we instantiate a placeholder view
        blurOverlayView = android.widget.FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.parseColor("#E6000000")) // Semi-transparent black
        }
    }

    private fun showOverlay() {
        if (!isOverlayShowing && blurOverlayView != null) {
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) 
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY 
                else WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }
            MainScope().launch {
                try {
                    windowManager?.addView(blurOverlayView, params)
                    isOverlayShowing = true
                } catch (e: Exception) {
                    Timber.e(e, "Failed to show blur overlay")
                }
            }
        }
    }

    private fun hideOverlay() {
        if (isOverlayShowing && blurOverlayView != null) {
            MainScope().launch {
                try {
                    windowManager?.removeView(blurOverlayView)
                    isOverlayShowing = false
                } catch (e: Exception) {}
            }
        }
    }

    // Pre-allocate a single bitmap to reuse across frames to prevent OOM
    private var reusableBitmap: Bitmap? = null

    private fun processFrames() {
        imageReader?.setOnImageAvailableListener({ reader ->
            val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
            
            val planes = image.planes
            val buffer = planes[0].buffer
            val pixelStride = planes[0].pixelStride
            val rowStride = planes[0].rowStride
            val rowPadding = rowStride - pixelStride * image.width
            val bitmapWidth = image.width + rowPadding / pixelStride

            // Allocate only once or when dimensions change
            if (reusableBitmap == null || reusableBitmap?.width != bitmapWidth || reusableBitmap?.height != image.height) {
                reusableBitmap?.recycle()
                reusableBitmap = Bitmap.createBitmap(bitmapWidth, image.height, Bitmap.Config.ARGB_8888)
            }
            
            reusableBitmap?.copyPixelsFromBuffer(buffer)
            image.close()

            // Pass the reused bitmap into a thread-safe execution block
            val snapshot = Bitmap.createBitmap(reusableBitmap!!)
            
            // Run async to avoid blocking ImageReader pipe
            scope.launch {
                val isNsfw = nsfwClassifier?.isNsfw(snapshot) == true
                snapshot.recycle() // Clean up the working snapshot
                
                withContext(Dispatchers.Main) {
                    if (isNsfw) showOverlay() else hideOverlay()
                }
            }
        }, null)
    }

    private fun stopAiBlur() {
        Timber.d("Stopping AI Blur Service...")
        hideOverlay()
        virtualDisplay?.release()
        imageReader?.close()
        mediaProjection?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, TaqwaXApp.CHANNEL_PROTECTION)
            .setContentTitle("Screen Monitoring Active")
            .setContentText("TaqwaX AI Blur is protecting your screen.")
            .setSmallIcon(android.R.drawable.sym_def_app_icon)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAiBlur()
        scope.cancel()
        nsfwClassifier?.close()
    }
}
