package com.example.gastosmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GastoItem(
    val concepto: String,
    val categoria: String,
    val monto: Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GastoSmartApp()
                }
            }
        }
    }
}

@Composable
fun GastoSmartApp() {
    var seccionActual by remember { mutableIntStateOf(0) }
    val listaGastos = remember {
        mutableStateListOf(
            GastoItem("Supermercado semanal", "Alimentos", 1250.00),
            GastoItem("Pago de internet y luz", "Servicios", 890.00),
            GastoItem("Recarga de gasolina", "Transporte", 650.00)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "GastoSmart - Finanzas Personales",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { seccionActual = 0 },
                modifier = Modifier.weight(1f)
            ) {
                Text("1. Resumen")
            }
            OutlinedButton(
                onClick = { seccionActual = 1 },
                modifier = Modifier.weight(1f)
            ) {
                Text("2. Registrar")
            }
            OutlinedButton(
                onClick = { seccionActual = 2 },
                modifier = Modifier.weight(1f)
            ) {
                Text("3. Release")
            }
        }

        when (seccionActual) {
            0 -> SeccionResumen(listaGastos)
            1 -> SeccionRegistrarGasto(
                onAgregarGasto = { nuevo ->
                    listaGastos.add(0, nuevo)
                    seccionActual = 0
                }
            )
            2 -> SeccionInformacionRelease()
        }
    }
}

@Composable
fun SeccionResumen(gastos: List<GastoItem>) {
    val total = gastos.sumOf { it.monto }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "Balance de Gastos del Mes", fontSize = 14.sp)
                Text(
                    text = "$${String.format("%.2f", total)} MXN",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Movimientos registrados: ${gastos.size}", fontSize = 13.sp)
            }
        }

        Text(text = "Historial de Movimientos", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        gastos.forEach { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = item.concepto, fontWeight = FontWeight.Bold)
                        Text(text = "Categoría: ${item.categoria}", fontSize = 13.sp)
                    }
                    Text(
                        text = "$${String.format("%.2f", item.monto)}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SeccionRegistrarGasto(onAgregarGasto: (GastoItem) -> Unit) {
    var concepto by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Alimentos") }
    var montoTexto by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Registrar Nuevo Gasto", fontWeight = FontWeight.Bold, fontSize = 16.sp)

            OutlinedTextField(
                value = concepto,
                onValueChange = { concepto = it },
                label = { Text("Concepto (ej. Cafetería)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoría") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = montoTexto,
                onValueChange = { montoTexto = it },
                label = { Text("Monto en MXN") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (errorMensaje.isNotEmpty()) {
                Text(text = errorMensaje, fontSize = 13.sp)
            }

            Button(
                onClick = {
                    val monto = montoTexto.toDoubleOrNull()
                    if (concepto.isBlank() || monto == null || monto <= 0.0) {
                        errorMensaje = "Ingresa un concepto válido y un monto mayor a cero."
                    } else {
                        onAgregarGasto(GastoItem(concepto.trim(), categoria.trim(), monto))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Movimiento")
            }
        }
    }
}

@Composable
fun SeccionInformacionRelease() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "Ficha Técnica de Compilación y Despliegue", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = "Aplicación: GastoSmart (com.example.gastosmart)", fontSize = 14.sp)
            Text(text = "Versión de lanzamiento: 1.0.0 (versionCode 1)", fontSize = 14.sp)
            Text(text = "Formato de empaquetado: Android App Bundle (.aab)", fontSize = 14.sp)
            Text(text = "Firma digital: Certificado RSA 2048-bit (Keystore .jks)", fontSize = 14.sp)
            Text(text = "Canal de distribución: Google Play Console (Internal Testing)", fontSize = 14.sp)
            Text(text = "Política de seguridad: Minificación R8 y cifrado HTTPS", fontSize = 14.sp)
        }
    }
}
