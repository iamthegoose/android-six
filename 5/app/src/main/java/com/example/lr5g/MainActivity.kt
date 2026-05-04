package com.example.lr5g

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.roundToInt
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var gravitySensor: Sensor? = null

    private lateinit var tvAngles: TextView
    private lateinit var ivBubble: ImageView

    private var maxRadius: Float = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAngles = findViewById(R.id.tvAngles)
        ivBubble = findViewById(R.id.ivBubble)

        val density = resources.displayMetrics.density
        maxRadius = 125f * density

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        gravitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
    }

    override fun onResume() {
        super.onResume()
        gravitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        val x = event.values[0]
        val y = event.values[1]

        val angleX = Math.toDegrees(asin((x / 9.8f).coerceIn(-1f, 1f).toDouble())).roundToInt()
        val angleY = Math.toDegrees(asin((y / 9.8f).coerceIn(-1f, 1f).toDouble())).roundToInt()

        tvAngles.text = "X: $angleX° | Y: $angleY°"

        var deltaX = -(x / 9.8f) * maxRadius
        var deltaY = (y / 9.8f) * maxRadius

        val distance = sqrt(deltaX * deltaX + deltaY * deltaY)
        if (distance > maxRadius) {
            val scale = maxRadius / distance
            deltaX *= scale
            deltaY *= scale
        }

        ivBubble.translationX = deltaX
        ivBubble.translationY = deltaY

        val bubbleBackground = ivBubble.background as GradientDrawable
        if (abs(angleX) <= 2 && abs(angleY) <= 2) {
            bubbleBackground.setColor(Color.parseColor("#4CAF50"))
        } else {
            bubbleBackground.setColor(Color.parseColor("#F44336"))
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}