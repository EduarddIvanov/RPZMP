package ua.kpi.tv33.tes.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.ui.components.LabeledField
import ua.kpi.tv33.tes.ui.components.ScreenTitle
import ua.kpi.tv33.tes.ui.components.SubmitButton
import ua.kpi.tv33.tes.ui.viewmodel.StationViewModel

// Екран форми: введення параметрів станції з валідацією
@Composable
fun AddReadingScreen(
    viewModel: StationViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.form.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        ScreenTitle("Новий запис")

        LabeledField(
            label = "Назва станції",
            value = state.stationName,
            onChange = viewModel::onNameChange,
            error = state.errors.name
        )
        LabeledField(
            label = "Витрата газу, тис. м³/год",
            value = state.gasFlow,
            onChange = viewModel::onGasFlowChange,
            error = state.errors.gasFlow,
            numeric = true
        )
        LabeledField(
            label = "Теплотворність, МДж/м³",
            value = state.heatValue,
            onChange = viewModel::onHeatValueChange,
            error = state.errors.heatValue,
            numeric = true
        )
        LabeledField(
            label = "ККД, %",
            value = state.efficiency,
            onChange = viewModel::onEfficiencyChange,
            error = state.errors.efficiency,
            numeric = true
        )

        Spacer(modifier = Modifier.height(16.dp))
        SubmitButton(
            text = "Розрахувати і зберегти",
            loading = state.isSaving,
            onClick = { viewModel.save(onDone = onSaved) }
        )

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}
