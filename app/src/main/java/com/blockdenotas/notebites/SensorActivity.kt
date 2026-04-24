package com.blockdenotas.notebites

import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class SensorActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var vibrator: Vibrator

    private var sensorLuz: Sensor? = null
    private var sensorAcel: Sensor? = null

    private lateinit var txtLuz: TextView
    private lateinit var txtEstadoMovimiento: TextView
    private lateinit var txtHistorial: TextView
    private lateinit var btnBluetooth: Button
    private lateinit var btnHistorial: Button

    private val historialEventos = mutableListOf<String>()
    private var ultimoDato = ""

    // Estado de protección
    private var dispositivoEnMovimiento = false

    // Para evitar spam de eventos
    private var ultimoModoLuz = ""
    private var ultimoEstadoMovimiento = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor)

        txtLuz = findViewById(R.id.txtLuz)
        txtEstadoMovimiento = findViewById(R.id.txtAcel)
        txtHistorial = findViewById(R.id.txtHistorial)
        btnBluetooth = findViewById(R.id.btnBluetooth)
        btnHistorial = findViewById(R.id.btnVerHistorial)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

        sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        sensorAcel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Permiso brillo global
        if (!Settings.System.canWrite(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = android.net.Uri.parse("package:$packageName")
            startActivity(intent)
        }

        btnBluetooth.setOnClickListener {
            if (dispositivoEnMovimiento) {
                Toast.makeText(
                    this,
                    "Dispositivo en movimiento. Acción bloqueada.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (ultimoDato.isEmpty()) {
                Toast.makeText(this, "No hay datos para enviar", Toast.LENGTH_SHORT).show()
            } else {
                enviarDatosBluetooth(ultimoDato)
            }
        }

        btnHistorial.setOnClickListener {
            val intent = Intent(this, HistorialActivity::class.java)
            intent.putStringArrayListExtra("historial", ArrayList(historialEventos))
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        sensorLuz?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        sensorAcel?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {

            // SENSOR DE LUZ
            Sensor.TYPE_LIGHT -> {
                val luz = event.values[0]
                txtLuz.text = "Luz: $luz lx"
                ultimoDato = "Luz: $luz lx"
                aplicarBrilloGlobal(luz)
            }

            // ACELERÓMETRO → PROTECCIÓN
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val mag = sqrt(x * x + y * y + z * z)

                evaluarMovimiento(mag)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    // ─────────────────────────────────────
    // BRILLO GLOBAL SEGÚN LUZ
    // ─────────────────────────────────────
    private fun aplicarBrilloGlobal(luz: Float) {

        if (!Settings.System.canWrite(this)) return

        val modo = when {
            luz < 10 -> {
                ajustarBrillo(40)
                "Modo Cine (luz baja)"
            }
            luz < 1000 -> {
                ajustarBrillo(128)
                "Modo Lectura (luz media)"
            }
            else -> {
                ajustarBrillo(255)
                "Modo Exterior (luz alta)"
            }
        }

        if (modo != ultimoModoLuz) {
            ultimoModoLuz = modo
            agregarHistorial(modo)
        }
    }

    private fun ajustarBrillo(valor: Int) {
        Settings.System.putInt(
            contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            valor
        )
    }

    // ─────────────────────────────────────
    // PROTECCIÓN POR MOVIMIENTO
    // ─────────────────────────────────────
    private fun evaluarMovimiento(mag: Float) {

        val estado = if (mag >= 12) "MOVIMIENTO" else "ESTABLE"

        if (estado == ultimoEstadoMovimiento) return
        ultimoEstadoMovimiento = estado

        if (estado == "MOVIMIENTO") {
            dispositivoEnMovimiento = true
            txtEstadoMovimiento.text = "⚠ Dispositivo en movimiento\nAcciones críticas bloqueadas"
            agregarHistorial("Dispositivo en movimiento")
            vibrar(150)
        } else {
            dispositivoEnMovimiento = false
            txtEstadoMovimiento.text = "Dispositivo estable"
            agregarHistorial("Dispositivo estable")
        }
    }

    // ─────────────────────────────────────
    // HISTORIAL LIMPIO
    // ─────────────────────────────────────
    private fun agregarHistorial(evento: String) {
        historialEventos.add(evento)
        txtHistorial.text = historialEventos.joinToString("\n")
    }

    // ─────────────────────────────────────
    // VIBRACIÓN
    // ─────────────────────────────────────
    @RequiresPermission(android.Manifest.permission.VIBRATE)
    private fun vibrar(ms: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    ms,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
        } else {
            vibrator.vibrate(ms)
        }
    }

    // ─────────────────────────────────────
    // BLUETOOTH (PROTEGIDO)
    // ─────────────────────────────────────
    fun enviarDatosBluetooth(data: String) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Permiso Bluetooth requerido", Toast.LENGTH_SHORT).show()
            return
        }

        val adapter = BluetoothAdapter.getDefaultAdapter()
        if (adapter == null || !adapter.isEnabled) return

        val device = adapter.bondedDevices.firstOrNull() ?: return
        val uuid = java.util.UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        try {
            val socket = device.createRfcommSocketToServiceRecord(uuid)
            socket.connect()
            socket.outputStream.write(data.toByteArray())
            socket.close()
            Toast.makeText(this, "Dato enviado", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error Bluetooth", Toast.LENGTH_SHORT).show()
        }
    }
}
