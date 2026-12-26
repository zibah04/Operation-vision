package com.zibah04.operationvision

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class CameraDiagnosticsActivity : AppCompatActivity() {
    private lateinit var report: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = "Camera diagnostics"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 22, 22, 22)
            setBackgroundColor(0xFF101820.toInt())
        }
        root.addView(TextView(this).apply {
            text = "OPERATION VISION  /  SENSOR LAB"
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(0xFF8ED8C5.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Camera capability report"
            textSize = 25f
            setPadding(0, 12, 0, 8)
            setTextColor(0xFFFFFFFF.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Reads the camera metadata exposed by Android. No photos are taken and nothing is uploaded."
            textSize = 14f
            setTextColor(0xFFB9C7D2.toInt())
        })
        val refresh = Button(this).apply {
            text = "SCAN CAMERAS"
            isAllCaps = false
            setOnClickListener { scan() }
        }
        root.addView(refresh)
        report = TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFE6EDF3.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(0, 16, 0, 20)
            text = "Ready to scan."
        }
        val scroll = ScrollView(this).apply { addView(report) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(Button(this).apply {
            text = "BACK TO CAMERA"
            isAllCaps = false
            setOnClickListener { finish() }
        })
        setContentView(root)
        scan()
    }

    @Suppress("DEPRECATION")
    private fun scan() {
        val output = StringBuilder()
        try {
            val manager = getSystemService(CAMERA_SERVICE) as CameraManager
            val ids = manager.cameraIdList
            output.appendLine("DEVICE")
            output.appendLine("Android API: ${Build.VERSION.SDK_INT}")
            output.appendLine("Camera IDs exposed: ${ids.size}")
            output.appendLine()

            for (id in ids) {
                val c = manager.getCameraCharacteristics(id)
                val facing = when (c.get(CameraCharacteristics.LENS_FACING)) {
                    CameraCharacteristics.LENS_FACING_BACK -> "BACK"
                    CameraCharacteristics.LENS_FACING_FRONT -> "FRONT"
                    CameraCharacteristics.LENS_FACING_EXTERNAL -> "EXTERNAL"
                    else -> "UNKNOWN"
                }
                val level = when (c.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL_3"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> "EXTERNAL"
                    else -> "UNKNOWN"
                }
                val capabilities = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: intArrayOf()
                val logicalMulti = capabilities.contains(
                    CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA
                )
                output.appendLine("CAMERA ID: $id")
                output.appendLine("Facing: $facing")
                output.appendLine("Hardware level: $level")
                output.appendLine("Logical multi-camera: ${if (logicalMulti) "YES" else "NO"}")
                output.appendLine("RAW: ${capabilities.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)}")
                output.appendLine("Manual sensor: ${capabilities.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR)}")
                output.appendLine("Burst capture: ${capabilities.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_BURST_CAPTURE)}")
                output.appendLine("Physical camera IDs: ${c.physicalCameraIds.joinToString().ifBlank { "Not exposed" }}")
                output.appendLine("Focal lengths: ${c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.joinToString { String.format(Locale.US, "%.2f mm", it) } ?: "Not reported"}")
                val sensor = c.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
                output.appendLine("Sensor size: ${sensor?.let { String.format(Locale.US, "%.2f × %.2f mm", it.width, it.height) } ?: "Not reported"}")
                output.appendLine()
            }

            output.appendLine("SIMULTANEOUS CAMERA SUPPORT")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val combinations = manager.concurrentCameraIds
                if (combinations.isEmpty()) {
                    output.appendLine("Android reports no concurrent camera combinations.")
                } else {
                    output.appendLine("Android reports ${combinations.size} supported combination(s):")
                    combinations.forEachIndexed { index, set ->
                        output.appendLine("${index + 1}. ${set.sorted().joinToString(" + ") { "ID $it" }}")
                    }
                }
            } else {
                output.appendLine("Concurrent camera query requires Android 11 (API 30) or newer.")
            }
            output.appendLine()
            output.appendLine("IMPORTANT")
            output.appendLine("A listed concurrent combination means the OS advertises simultaneous use. It does not guarantee every resolution/stream combination will work, nor does it prove that hidden physical lenses are individually accessible.")
            output.appendLine("This scan reads metadata only; it does not open multiple camera streams.")
        } catch (e: Exception) {
            output.appendLine("SCAN ERROR")
            output.appendLine(e.javaClass.simpleName + ": " + (e.localizedMessage ?: "Unknown error"))
            output.appendLine()
            output.appendLine("Some manufacturers restrict camera metadata. This app does not attempt privileged access or root workarounds.")
        }
        report.text = output.toString()
    }
}
