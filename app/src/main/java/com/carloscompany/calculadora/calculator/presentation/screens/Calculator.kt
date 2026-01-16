package com.carloscompany.calculadora.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

@Composable
fun CalculatorCompose() {

    var pantalla by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // DISPLAY
        Text(
            text = pantalla.ifEmpty { "0" },
            fontSize = 36.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            textAlign = TextAlign.End
        )

        Spacer(modifier = Modifier.height(8.dp))

        // BOTONES NUMÉRICOS
        val botones = listOf(
            "7", "8", "9",
            "4", "5", "6",
            "1", "2", "3",
            "0"
        )

        botones.chunked(3).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fila.forEach { texto ->
                    CalculatorButton(
                        texto = texto,
                        modifier = Modifier.weight(1f)
                    ) {
                        pantalla += texto
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // BOTONES DE OPERACIÓN
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("+", "-", "×", "÷").forEach { op ->
                CalculatorButton(op, Modifier.weight(1f)) {
                    // Evitar duplicar operadores
                    if (pantalla.isNotEmpty() && pantalla.last() !in "+-×÷") {
                        pantalla += op
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // BOTÓN IGUAL
        Button(
            onClick = {
                val resultado = try {
                    evaluarExpresion(pantalla)
                } catch (e: Exception) {
                    "Error"
                }
                pantalla = resultado
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text("=", fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // BOTÓN C (Clear)
        Button(
            onClick = {
                pantalla = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text("C", fontSize = 20.sp)
        }
    }
}

@Composable
fun CalculatorButton(
    texto: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp)
    ) {
        Text(text = texto, fontSize = 20.sp)
    }
}

// Función para evaluar expresiones simples con + - × ÷
fun evaluarExpresion(expr: String): String {
    if (expr.isEmpty()) return ""

    val tokens = mutableListOf<String>()
    var numero = ""

    // Separar números y operadores
    for (c in expr) {
        if (c.isDigit() || c == '.') {
            numero += c
        } else if (c in "+-×÷") {
            if (numero.isNotEmpty()) tokens.add(numero)
            tokens.add(c.toString())
            numero = ""
        }
    }
    if (numero.isNotEmpty()) tokens.add(numero)

    // Primero × y ÷
    var i = 0
    while (i < tokens.size) {
        val op = tokens[i]
        if (op == "×" || op == "÷") {
            val a = tokens[i - 1].toDouble()
            val b = tokens[i + 1].toDouble()
            val res = if (op == "×") a * b else if (b == 0.0) return "Error" else a / b
            tokens[i - 1] = res.toString()
            tokens.removeAt(i) // operador
            tokens.removeAt(i) // siguiente número
            i--
        }
        i++
    }

    // Luego + y -
    i = 0
    while (i < tokens.size) {
        val op = tokens[i]
        if (op == "+" || op == "-") {
            val a = tokens[i - 1].toDouble()
            val b = tokens[i + 1].toDouble()
            val res = if (op == "+") a + b else a - b
            tokens[i - 1] = res.toString()
            tokens.removeAt(i)
            tokens.removeAt(i)
            i--
        }
        i++
    }

    return tokens.firstOrNull() ?: ""
}

@Preview(showBackground = true)
@Composable
fun CalculatorComposePreview() {
    CalculatorCompose()
}
