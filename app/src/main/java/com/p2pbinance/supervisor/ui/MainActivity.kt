package com.p2pbinance.supervisor.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.p2pbinance.supervisor.R
import com.p2pbinance.supervisor.data.repository.PriceRepository
import com.p2pbinance.supervisor.databinding.ActivityMainBinding
import com.p2pbinance.supervisor.utils.SettingsManager
import com.p2pbinance.supervisor.worker.WorkManagerHelper
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var settingsManager: SettingsManager
    private lateinit var repository: PriceRepository
    private val decimalFormat = DecimalFormat("#,##0.00")
    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    companion object {
        private const val PERMISSION_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsManager = SettingsManager(this)
        repository = PriceRepository(this)

        setupUI()
        checkPermissions()
        updateUI()
        refreshPrice()
    }

    private fun setupUI() {
        binding.toggleMonitoringButton.setOnClickListener {
            toggleMonitoring()
        }

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.chartsButton.setOnClickListener {
            startActivity(Intent(this, ChartsActivity::class.java))
        }

        binding.statusCard.setOnClickListener {
            refreshPrice()
        }
    }

    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Permiso Requerido")
                    .setMessage(getString(R.string.permission_required))
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val isMonitoring = WorkManagerHelper.isMonitoringActive(this)

        if (isMonitoring) {
            binding.statusText.text = getString(R.string.monitoring_active)
            binding.statusText.setTextColor(getColor(R.color.price_increase))
            binding.toggleMonitoringButton.text = getString(R.string.stop_monitoring)
            binding.toggleMonitoringButton.setIconResource(android.R.drawable.ic_media_pause)
        } else {
            binding.statusText.text = getString(R.string.monitoring_inactive)
            binding.statusText.setTextColor(getColor(R.color.price_decrease))
            binding.toggleMonitoringButton.text = getString(R.string.start_monitoring)
            binding.toggleMonitoringButton.setIconResource(android.R.drawable.ic_media_play)
        }

        // Update price info
        val lastPrice = settingsManager.lastPrice
        val lastCheckTime = settingsManager.lastCheckTime

        if (lastPrice > 0) {
            binding.currentPriceText.text = "${decimalFormat.format(lastPrice)} VES"
        }

        if (lastCheckTime > 0) {
            binding.lastUpdateText.text = dateFormat.format(Date(lastCheckTime))
        }
    }

    private fun toggleMonitoring() {
        val isMonitoring = WorkManagerHelper.isMonitoringActive(this)

        if (isMonitoring) {
            WorkManagerHelper.stopPriceMonitoring(this)
            Toast.makeText(this, "Monitoreo detenido", Toast.LENGTH_SHORT).show()
        } else {
            WorkManagerHelper.startPriceMonitoring(this)
            Toast.makeText(
                this,
                "Monitoreo iniciado (cada ${settingsManager.checkInterval} min)",
                Toast.LENGTH_SHORT
            ).show()
        }

        updateUI()
    }

    private fun refreshPrice() {
        lifecycleScope.launch {
            try {
                val result = repository.getCurrentUsdtVesPrice()
                if (result.isSuccess) {
                    val priceData = result.getOrNull()!!
                    binding.currentPriceText.text = "${decimalFormat.format(priceData.price)} VES"
                    binding.lastUpdateText.text = dateFormat.format(Date(priceData.timestamp))

                    // Calculate change
                    val lastPrice = settingsManager.lastPrice
                    if (lastPrice > 0) {
                        val change = ((priceData.price - lastPrice) / lastPrice) * 100
                        val changeStr = if (change >= 0) {
                            "+${decimalFormat.format(change)}%"
                        } else {
                            "${decimalFormat.format(change)}%"
                        }
                        binding.priceChangeText.text = changeStr
                        binding.priceChangeText.setTextColor(
                            if (change >= 0) getColor(R.color.price_increase)
                            else getColor(R.color.price_decrease)
                        )
                    }

                    Toast.makeText(this@MainActivity, "Precio actualizado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.error_api),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.error_network),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
