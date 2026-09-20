package ua.kpi.tv33.tes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.kpi.tv33.tes.domain.PowerCalculator
import ua.kpi.tv33.tes.ui.AuthScreen
import ua.kpi.tv33.tes.ui.InfoScreen
import ua.kpi.tv33.tes.ui.PowerBarChart
import ua.kpi.tv33.tes.ui.theme.TeplovaESTheme

// Екрани застосунку
private enum class Screen { AUTH, INFO, CALCULATOR }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeplovaESTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var screen by remember { mutableStateOf(Screen.AUTH) }

    when (screen) {
        Screen.AUTH -> AuthScreen(onAuthorized = { screen = Screen.INFO })
        Screen.INFO -> InfoScreen(
            onOpenCalculator = { screen = Screen.CALCULATOR },
            onLogout = { screen = Screen.AUTH }
        )
        Screen.CALCULATOR -> CalculatorScreen(onBack = { screen = Screen.INFO })
    }
}

@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    val calculator = remember { PowerCalculator() }

    var gasFlow by remember { mutableStateOf("120") }
    var heatValue by remember { mutableStateOf("34") }
    var efficiency by remember { mutableStateOf("52") }

    var power by remember { mutableStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<Float>() }

    val animatedPower by animateFloatAsState(
        targetValue = power,
        animationSpec = tween(durationMillis = 700),
        label = "power"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Теплова електростанція\nна природному газі",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(20.dp))

        ParamField("Витрата газу, тис. м³/год", gasFlow) { gasFlow = it }
        ParamField("Теплотворність, МДж/м³", heatValue) { heatValue = it }
        ParamField("ККД, %", efficiency) { efficiency = it }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                val b = calculator.parse(gasFlow)
                val q = calculator.parse(heatValue)
                val e = calculator.parse(efficiency)
                if (b == null || q == null || e == null) {
                    error = "Перевірте правильність введених значень"
                } else {
                    error = null
                    power = calculator.electricPower(b, q, e).toFloat()
                    history.add(power)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Розрахувати потужність")
        }

        Spacer(modifier = Modifier.height(16.dp))
        val message = error
        if (message != null) {
            Text(text = message, color = MaterialTheme.colorScheme.error)
        } else {
            ResultCard(value = "%.1f МВт".format(animatedPower))
        }

        if (history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Історія розрахунків", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            PowerBarChart(
                values = history.toList(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}

@Composable
private fun ParamField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
private fun ResultCard(value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Прогноз потужності", fontSize = 18.sp)
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorScreenPreview() {
    TeplovaESTheme {
        CalculatorScreen(onBack = {})
    }
}
