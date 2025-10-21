package cl.restaurant.menu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cl.restaurant.menu.ui.theme.RestaurantMenuTheme
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import cl.restaurant.menu.model.CuentaMesa
import cl.restaurant.menu.model.ItemMenu


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RestaurantMenuTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaRestaurante()
                }
            }
        }
    }
}


private val formatoChileno: NumberFormat = NumberFormat.getCurrencyInstance(
    Locale.Builder().setLanguage("es").setRegion("CL").build()
)

@Composable
fun PantallaRestaurante() {

    val pastelDeChoclo = ItemMenu("Pastel de Choclo", 12000)
    val cazuela = ItemMenu("Cazuela", 10000)

    var cantidadPastel by remember { mutableStateOf("0") }
    var cantidadCazuela by remember { mutableStateOf("0") }
    var incluirPropina by remember { mutableStateOf(true) }


    val cantPastelInt = cantidadPastel.toIntOrNull() ?: 0
    val cantCazuelaInt = cantidadCazuela.toIntOrNull() ?: 0

    // Crear cuenta y agregar items
    val cuenta = CuentaMesa(mesa = 1)
    cuenta.aceptarPropina = incluirPropina
    if (cantPastelInt > 0) {
        cuenta.agregarItem(pastelDeChoclo, cantPastelInt)
    }
    if (cantCazuelaInt > 0) {
        cuenta.agregarItem(cazuela, cantCazuelaInt)
    }

    // Calculo de todos los valores
    val subtotalPastel = pastelDeChoclo.precio * cantPastelInt
    val subtotalCazuela = cazuela.precio * cantCazuelaInt
    val totalSinPropina = cuenta.calcularTotalSinPropina()
    val propina = cuenta.calcularPropina()
    val totalConPropina = cuenta.calcularTotalConPropina()

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (plato1Ref, plato2Ref, totalesRef) = createRefs()

        PlatoItem(
            item = pastelDeChoclo,
            cantidad = cantidadPastel,
            onCantidadChange = { cantidadPastel = it },
            subtotal = subtotalPastel,
            imagenId = R.drawable.pastel_de_choclo,
            modifier = Modifier.constrainAs(plato1Ref) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        PlatoItem(
            item = cazuela,
            cantidad = cantidadCazuela,
            onCantidadChange = { cantidadCazuela = it },
            subtotal = subtotalCazuela,
            imagenId = R.drawable.cazuela,
            modifier = Modifier.constrainAs(plato2Ref) {
                top.linkTo(plato1Ref.bottom, margin = 24.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        Column(
            modifier = Modifier.constrainAs(totalesRef) {
                bottom.linkTo(parent.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Incluir propina (10%)")
                Spacer(Modifier.weight(1f))
                Switch(
                    checked = incluirPropina,
                    onCheckedChange = { incluirPropina = it }
                )
            }
            Spacer(Modifier.height(8.dp))
            TotalRow("Total sin propina: ", formatoChileno.format(totalSinPropina))
            TotalRow("Propina: ", formatoChileno.format(propina))
            TotalRow("Total a pagar: ", formatoChileno.format(totalConPropina), isTotal = true)
        }
    }
}

@Composable
fun PlatoItem(
    item: ItemMenu,
    cantidad: String,
    onCantidadChange: (String) -> Unit,
    subtotal: Int,
    imagenId: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = imagenId),
            contentDescription = item.nombre,
            modifier = Modifier.size(80.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.nombre, fontWeight = FontWeight.Bold)
            Text("Precio: ${formatoChileno.format(item.precio)}")
            Text("Subtotal: ${formatoChileno.format(subtotal)}", fontWeight = FontWeight.SemiBold)
        }
        OutlinedTextField(
            value = cantidad,
            onValueChange = onCantidadChange,
            label = { Text("Cant.") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(90.dp)
        )
    }
}


@Composable
fun TotalRow(label: String, value: String, isTotal: Boolean = false) {
    val fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = fontWeight)
        Spacer(Modifier.weight(1f))
        Text(value, fontWeight = fontWeight)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPantallaRestaurante() {
    RestaurantMenuTheme {
        PantallaRestaurante()
    }
}

