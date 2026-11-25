package com.example.teht3comp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import com.example.teht3comp.ui.theme.Teht3CompTheme
import androidx.core.content.edit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Teht3CompTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    val materialBlue700 = Color(0xFF1976D2)
// state of the menu
    var expanded by remember { mutableStateOf(false) }
    var screen by remember { mutableIntStateOf(0) }   // 0 = pääsivu, 1 = asetukset
    val ctx = LocalContext.current.applicationContext
    val prefs = remember {
        ctx.getSharedPreferences("taksamittari", Context.MODE_PRIVATE)
    }
    var naytettavaTaksa by rememberSaveable {
        mutableStateOf("Taksa")
    }

    var matkanPituus by rememberSaveable { mutableStateOf(prefs.getString("matkanPituus", "") ?: "") }
    var alkuMaksu by rememberSaveable { mutableStateOf(prefs.getString("alkuMaksu", "") ?: "") }
    var kilsaHinta by rememberSaveable { mutableStateOf(prefs.getString("kilsaHinta", "") ?: "") }

    //LocalActivity.current
    val localFocusManager = LocalFocusManager.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Taksamittari  ") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = materialBlue700,

                    ),
                navigationIcon = {
                    IconButton(onClick = { if (screen == 1) screen = 0 }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Takaisin")
                    }
                },
                actions = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Asetukset")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(text = { Text("Asetukset") }, onClick = {
                            expanded = false
                            screen = 1
                        })
                    }
                }
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val matka = matkanPituus.replace(',', '.').toDoubleOrNull() ?: 0.0
                val lahto = alkuMaksu.replace(',', '.').toDoubleOrNull() ?: 0.0
                val kilometri = kilsaHinta.replace(',', '.').toDoubleOrNull() ?: 0.0
                val taksa = lahto + (matka * kilometri)
                if (taksa != 0.0) {
                    naytettavaTaksa = "%.2f €".format(taksa)
                } else {
                    naytettavaTaksa = "Tarkista arvot"
                }

            }) {
                Text("+")
            }
        },

        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .consumeWindowInsets(innerPadding)
                    .padding(innerPadding)
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            localFocusManager.clearFocus()
                        })
                    }
                ,
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally

            ) {
                when (screen) {
                    0 -> {
                        Text("Matkan pituus (km)")

                        TextField(
                            value = matkanPituus,
                            onValueChange = { matkanPituus = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )

                        Text(text = naytettavaTaksa, color = Color.Red, fontSize = 48.sp, modifier = Modifier.padding(10.dp, top = 70.dp))
                    }
                    1 -> {
                        Text("Lähtömaksu (€)")

                        TextField(
                            value = alkuMaksu,
                            onValueChange = { alkuMaksu = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )

                        Text(text = "Kilometritaksa (€/km)", modifier = Modifier.padding(top = 40.dp))

                        TextField(
                            value = kilsaHinta,
                            onValueChange = { kilsaHinta = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )

                        Button(onClick = {
                            prefs.edit {
                                putString("alkuMaksu", alkuMaksu)
                                putString("kilsaHinta", kilsaHinta)
                            }
                            screen = 0
                        }) { Text("Tallenna") }
                    }
                }
            }
        },
        // bottomBar = { BottomAppBar(Modifier.background(materialBlue700) ) { Text("BottomAppBar") } }
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Teht3CompTheme {
        Greeting("Android")
    }
}