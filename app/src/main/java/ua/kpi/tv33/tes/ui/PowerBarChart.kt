package ua.kpi.tv33.tes.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry

// Діаграма історії розрахунків (MPAndroidChart через AndroidView)
@Composable
fun PowerBarChart(values: List<Float>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                setScaleEnabled(false)
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = values.mapIndexed { index, value -> BarEntry(index.toFloat(), value) }
            val dataSet = BarDataSet(entries, "Потужність, МВт")
            chart.data = BarData(dataSet)
            chart.invalidate()
        }
    )
}
