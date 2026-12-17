package it.crm.puliziaprofessionale

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Cliente(
    val nome: String,
    val telefono: String,
    val email: String,
    val note: String
)

data class Ordine(val cliente: String, val importo: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CRMApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CRMApp() {
    val ctx = LocalContext.current
    var pagina by remember { mutableStateOf("Clienti") }
    var clienti by remember { mutableStateOf(caricaClienti(ctx)) }
    var ordini by remember { mutableStateOf(caricaOrdini(ctx)) }
    var nome by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var clienteOrdine by remember { mutableStateOf("") }
    var importo by remember { mutableStateOf("") }
    var appuntamento by remember { mutableStateOf("") }
    var agenda by remember {
        mutableStateOf(ctx.getSharedPreferences("crm", 0).getString("agenda", "") ?: "")
    }
    var ricerca by remember { mutableStateOf("") }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("CRM Pulizia Professionale") })
            },
            bottomBar = {
                NavigationBar {
                    listOf("Clienti", "Agenda", "Ordini", "Mappa").forEach { p ->
                        NavigationBarItem(
                            selected = pagina == p,
                            onClick = { pagina = p },
                            icon = {},
                            label = { Text(p) }
                        )
                    }
                }
            }
        ) { pad ->
            Column(
                Modifier.padding(pad).padding(16.dp).fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (pagina) {
                    "Clienti" -> {
                        Text("Nuovo cliente", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            nome, { nome = it },
                            label = { Text("Nome attività") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            telefono, { telefono = it },
                            label = { Text("Telefono") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            email, { email = it },
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            note, { note = it },
                            label = { Text("Referenza e note") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (nome.isNotBlank()) {
                                    clienti = clienti + Cliente(nome, telefono, email, note)
                                    salvaClienti(ctx, clienti)
                                    nome = ""
                                    telefono = ""
                                    email = ""
                                    note = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Salva cliente")
                        }

                        HorizontalDivider()
                        Text("Clienti salvati: ${clienti.size}")

                        LazyColumn {
                            items(clienti) { c ->
                                ListItem(
                                    headlineContent = { Text(c.nome) },
                                    supportingContent = {
                                        Text("${c.telefono} · ${c.email} · ${c.note}")
                                    }
                                )
                            }
                        }
                    }

                    "Agenda" -> {
                        Text("Agenda appuntamenti", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            appuntamento, { appuntamento = it },
                            label = { Text("Data, ora e cliente") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (appuntamento.isNotBlank()) {
                                    agenda = (agenda + "\n" + appuntamento).trim()
                                    ctx.getSharedPreferences("crm", 0)
                                        .edit().putString("agenda", agenda).apply()
                                    appuntamento = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Aggiungi appuntamento")
                        }

                        Text(agenda.ifBlank { "Nessun appuntamento inserito." })
                    }

                    "Ordini" -> {
                        Text("Ordini e vendite", style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            clienteOrdine, { clienteOrdine = it },
                            label = { Text("Nome cliente") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            importo, { importo = it },
                            label = { Text("Importo €") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                val valore = importo.replace(",", ".").toDoubleOrNull()
                                if (clienteOrdine.isNotBlank() && valore != null) {
                                    ordini = ordini + Ordine(clienteOrdine, valore)
                                    salvaOrdini(ctx, ordini)
                                    clienteOrdine = ""
                                    importo = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Salva ordine")
                        }

                        Text("Totale vendite: € ${"%.2f".format(ordini.sumOf { it.importo })}")

                        LazyColumn {
                            items(ordini) { o ->
                                ListItem(
                                    headlineContent = { Text(o.cliente) },
                                    supportingContent = {
                                        Text("€ ${"%.2f".format(o.importo)}")
                                    }
                                )
                            }
                        }
                    }

                    "Mappa" -> {
                        Text("Ricerca attività su Google Maps",
                            style = MaterialTheme.typography.titleLarge)

                        OutlinedTextField(
                            ricerca, { ricerca = it },
                            label = { Text("Attività o categoria") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (ricerca.isNotBlank()) {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("geo:0,0?q=" + Uri.encode(ricerca))
                                    )
                                    ctx.startActivity(intent)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Apri Google Maps")
                        }

                        Text("Puoi cercare alberghi, ristoranti, uffici e altre attività.")
                    }
                }
            }
        }
    }
}

fun caricaClienti(c: Context): List<Cliente> {
    return try {
        val a = JSONArray(
            c.getSharedPreferences("crm", 0).getString("clienti", "[]")
        )
        (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Cliente(
                o.optString("n"),
                o.optString("t"),
                o.optString("e"),
                o.optString("x")
            )
        }
    } catch (e: Exception) {
        emptyList()
    }
}

fun salvaClienti(c: Context, lista: List<Cliente>) {
    val a = JSONArray()
    lista.forEach {
        a.put(
            JSONObject()
                .put("n", it.nome)
                .put("t", it.telefono)
                .put("e", it.email)
                .put("x", it.note)
        )
    }
    c.getSharedPreferences("crm", 0)
        .edit().putString("clienti", a.toString()).apply()
}

fun caricaOrdini(c: Context): List<Ordine> {
    return try {
        val a = JSONArray(
            c.getSharedPreferences("crm", 0).getString("ordini", "[]")
        )
        (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Ordine(o.optString("c"), o.optDouble("v"))
        }
    } catch (e: Exception) {
        emptyList()
    }
}

fun salvaOrdini(c: Context, lista: List<Ordine>) {
    val a = JSONArray()
    lista.forEach {
        a.put(
            JSONObject()
                .put("c", it.cliente)
                .put("v", it.importo)
        )
    }
    c.getSharedPreferences("crm", 0)
        .edit().putString("ordini", a.toString()).apply()
}
