package com.p2pbinance.supervisor.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.p2pbinance.supervisor.R
import com.p2pbinance.supervisor.data.models.P2PFilter
import com.p2pbinance.supervisor.data.models.TradeType
import com.p2pbinance.supervisor.data.repository.PriceRepository
import com.p2pbinance.supervisor.databinding.ActivityChartsBinding
import com.p2pbinance.supervisor.utils.FilterManager
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ChartsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChartsBinding
    private lateinit var repository: PriceRepository
    private lateinit var filterManager: FilterManager
    private lateinit var filterAdapter: FilterAdapter

    private var currentFilter: P2PFilter? = null
    private val decimalFormat = DecimalFormat("#,##0.00")
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChartsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repository = PriceRepository(this)
        filterManager = FilterManager(this)

        setupFiltersRecyclerView()
        setupCharts()
        setupButtons()

        loadFilters()
        loadPriceHistory()
        loadVolumeDistribution()
    }

    private fun setupFiltersRecyclerView() {
        filterAdapter = FilterAdapter(
            onApply = { filter ->
                applyFilter(filter)
            },
            onDelete = { filter ->
                deleteFilter(filter)
            }
        )

        binding.filtersRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@ChartsActivity)
            adapter = filterAdapter
        }
    }

    private fun setupCharts() {
        // Setup Price History Chart
        binding.priceHistoryChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                labelRotationAngle = -45f
            }

            axisRight.isEnabled = false
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
            }

            legend.isEnabled = true
        }

        // Setup Volume Distribution Chart
        binding.volumeDistributionChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(false)
            setDrawGridBackground(false)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
            }

            axisRight.isEnabled = false
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.LTGRAY
                axisMinimum = 0f
            }

            legend.isEnabled = true
        }
    }

    private fun setupButtons() {
        binding.createFilterButton.setOnClickListener {
            showFilterDialog()
        }

        binding.refreshPriceChartButton.setOnClickListener {
            loadPriceHistory()
        }

        binding.refreshVolumeChartButton.setOnClickListener {
            loadVolumeDistribution()
        }

        binding.refreshAllFab.setOnClickListener {
            loadPriceHistory()
            loadVolumeDistribution()
        }
    }

    private fun loadFilters() {
        val filters = filterManager.getSavedFilters()
        filterAdapter.submitList(filters)

        binding.noFiltersText.visibility = if (filters.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showFilterDialog(filter: P2PFilter? = null) {
        val dialog = FilterDialog(filter) { newFilter ->
            filterManager.addFilter(newFilter)
            loadFilters()
            Toast.makeText(this, "Filtro guardado", Toast.LENGTH_SHORT).show()
        }
        dialog.show(supportFragmentManager, "FilterDialog")
    }

    private fun applyFilter(filter: P2PFilter) {
        currentFilter = filter
        filterManager.setActiveFilter(filter.name)

        binding.priceChartSubtitle.text = "Filtro: ${filter.name}"
        binding.volumeChartSubtitle.text = "Filtro: ${filter.name}"

        loadPriceHistory()
        loadVolumeDistribution()

        Toast.makeText(this, "Filtro aplicado: ${filter.name}", Toast.LENGTH_SHORT).show()
    }

    private fun deleteFilter(filter: P2PFilter) {
        filterManager.removeFilter(filter.name)
        loadFilters()

        if (currentFilter?.name == filter.name) {
            currentFilter = null
            filterManager.setActiveFilter(null)
            binding.priceChartSubtitle.text = "Sin filtro activo"
            binding.volumeChartSubtitle.text = "Sin filtro activo"
        }

        Toast.makeText(this, "Filtro eliminado", Toast.LENGTH_SHORT).show()
    }

    private fun loadPriceHistory() {
        lifecycleScope.launch {
            try {
                val tradeType = currentFilter?.tradeType ?: TradeType.BUY
                val twentyFourHoursAgo = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24)

                val history = repository.getPriceHistoryByTimeRange(tradeType, twentyFourHoursAgo)

                if (history.isEmpty()) {
                    Toast.makeText(
                        this@ChartsActivity,
                        "No hay datos históricos. El monitoreo guardará datos automáticamente.",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val entries = mutableListOf<Entry>()
                val minPriceEntries = mutableListOf<Entry>()
                val maxPriceEntries = mutableListOf<Entry>()
                val labels = mutableListOf<String>()

                history.forEachIndexed { index, data ->
                    entries.add(Entry(index.toFloat(), data.avgPrice.toFloat()))
                    minPriceEntries.add(Entry(index.toFloat(), data.minPrice.toFloat()))
                    maxPriceEntries.add(Entry(index.toFloat(), data.maxPrice.toFloat()))
                    labels.add(timeFormat.format(Date(data.timestamp)))
                }

                // Create datasets
                val avgDataSet = LineDataSet(entries, "Precio Promedio").apply {
                    color = getColor(R.color.binance_yellow)
                    setCircleColor(getColor(R.color.binance_yellow))
                    lineWidth = 2f
                    circleRadius = 3f
                    setDrawValues(false)
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                }

                val minDataSet = LineDataSet(minPriceEntries, "Precio Mínimo").apply {
                    color = getColor(R.color.price_decrease)
                    setCircleColor(getColor(R.color.price_decrease))
                    lineWidth = 1.5f
                    circleRadius = 2f
                    setDrawValues(false)
                    enableDashedLine(10f, 5f, 0f)
                }

                val maxDataSet = LineDataSet(maxPriceEntries, "Precio Máximo").apply {
                    color = getColor(R.color.price_increase)
                    setCircleColor(getColor(R.color.price_increase))
                    lineWidth = 1.5f
                    circleRadius = 2f
                    setDrawValues(false)
                    enableDashedLine(10f, 5f, 0f)
                }

                val lineData = LineData(avgDataSet, minDataSet, maxDataSet)

                binding.priceHistoryChart.apply {
                    data = lineData
                    xAxis.valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return if (value.toInt() in labels.indices) {
                                labels[value.toInt()]
                            } else ""
                        }
                    }
                    invalidate()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@ChartsActivity,
                    "Error cargando historial: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun loadVolumeDistribution() {
        lifecycleScope.launch {
            try {
                val result = repository.getPriceVolumeDistribution(currentFilter)

                if (result.isSuccess) {
                    val volumeData = result.getOrNull()!!

                    if (volumeData.isEmpty()) {
                        Toast.makeText(
                            this@ChartsActivity,
                            "No hay datos de volumen disponibles",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    val entries = mutableListOf<BarEntry>()
                    val labels = mutableListOf<String>()

                    volumeData.forEachIndexed { index, data ->
                        entries.add(BarEntry(index.toFloat(), data.volume.toFloat()))
                        labels.add(decimalFormat.format(data.price))
                    }

                    val dataSet = BarDataSet(entries, "Volumen USDT").apply {
                        color = getColor(R.color.binance_yellow)
                        valueTextColor = Color.BLACK
                        valueTextSize = 10f
                        setDrawValues(true)
                    }

                    val barData = BarData(dataSet)

                    binding.volumeDistributionChart.apply {
                        data = barData
                        xAxis.valueFormatter = object : ValueFormatter() {
                            override fun getFormattedValue(value: Float): String {
                                return if (value.toInt() in labels.indices) {
                                    labels[value.toInt()]
                                } else ""
                            }
                        }
                        xAxis.labelRotationAngle = -45f
                        invalidate()
                    }

                } else {
                    Toast.makeText(
                        this@ChartsActivity,
                        "Error: ${result.exceptionOrNull()?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ChartsActivity,
                    "Error cargando distribución: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
