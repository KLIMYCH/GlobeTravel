package com.example.globetravel.ui

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.globetravel.domain.model.*
import com.example.globetravel.viewmodel.GlobeViewModel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobeScreen(vm: GlobeViewModel) {
    val state by vm.state.collectAsState()
    var sheet by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(0) }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf(TransportType.PLANE) }
    var bulk by remember { mutableStateOf("1. Москва - Владивосток - самолет\n2. Владивосток - Южно-Сахалинск - машина") }
    var parsed by remember { mutableStateOf<List<TravelRoute>>(emptyList()) }
    var errors by remember { mutableStateOf<List<String>>(emptyList()) }
    val context = LocalContext.current
    val json = remember { Json.encodeToString(state.routes) }

    Box(Modifier.fillMaxSize().background(Color(0xFF050B18))) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webChromeClient = WebChromeClient()
                    webViewClient = WebViewClient()
                    loadUrl("file:///android_asset/globe.html")
                }
            },
            update = { web ->
                val payload = Json.encodeToString(state.routes)
                web.evaluateJavascript("window.setRoutes && window.setRoutes(${org.json.JSONObject.quote(payload)}); window.setPlayback && window.setPlayback(${state.playing}, ${state.speed});", null)
                state.selectedRouteId?.let { id ->
                    web.evaluateJavascript("window.focusRoute && window.focusRoute(${org.json.JSONObject.quote(id)});", null)
                }
            }
        )
        Row(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Public, null, tint = Color(0xFF65CFFF))
            Spacer(Modifier.width(8.dp))
            Text("GLOBE TRAVEL", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.weight(1f))
            Surface(color = Color(0xAA14243B), shape = RoundedCornerShape(20.dp)) {
                Text("${state.routes.size} маршрутов", Modifier.padding(horizontal=12.dp, vertical=8.dp), color=Color.White)
            }
        }
        Column(Modifier.align(Alignment.BottomEnd).padding(16.dp), horizontalAlignment = Alignment.End) {
            FilledTonalIconButton(onClick = { vm.togglePlay() }) {
                Icon(if (state.playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Пауза/пуск")
            }
            Spacer(Modifier.height(10.dp))
            FloatingActionButton(onClick = { sheet = true }, containerColor = Color(0xFF65CFFF), contentColor = Color(0xFF061323)) {
                Icon(Icons.Default.Menu, "Маршруты")
            }
        }
        if (sheet) {
            ModalBottomSheet(onDismissRequest = { sheet = false }, containerColor = Color(0xFF101D31)) {
                Column(Modifier.fillMaxWidth().padding(horizontal=18.dp).padding(bottom=24.dp)) {
                    Text("Маршруты", style=MaterialTheme.typography.headlineSmall, color=Color.White)
                    Spacer(Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        SegmentedButton(selected=mode==0, onClick={mode=0}, shape=SegmentedButtonDefaults.itemShape(0,2)) { Text("По одному") }
                        SegmentedButton(selected=mode==1, onClick={mode=1}, shape=SegmentedButtonDefaults.itemShape(1,2)) { Text("Списком") }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (mode == 0) {
                        CityField("Точка А", from, state.cities) { from = it }
                        CityField("Точка Б", to, state.cities) { to = it }
                        Text("Вид транспорта", color=Color.LightGray)
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded=expanded, onExpandedChange={expanded=!expanded}) {
                            OutlinedTextField(value="${transport.emoji} ${transport.title}", onValueChange={}, readOnly=true,
                                modifier=Modifier.menuAnchor().fillMaxWidth(), trailingIcon={ExposedDropdownMenuDefaults.TrailingIcon(expanded)})
                            ExposedDropdownMenu(expanded=expanded, onDismissRequest={expanded=false}) {
                                TransportType.entries.forEach { item -> DropdownMenuItem(text={Text("${item.emoji} ${item.title}")}, onClick={transport=item; expanded=false}) }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            Button(onClick={
                                val a=state.cities.firstOrNull{it.name.equals(from.trim(),true)}
                                val b=state.cities.firstOrNull{it.name.equals(to.trim(),true)}
                                if(a!=null && b!=null) { vm.add(TravelRoute(java.util.UUID.randomUUID().toString(),a,b,transport)); from="";to="" }
                                else errors=listOf("Выберите города из списка")
                            }, modifier=Modifier.weight(1f)) { Text("Добавить маршрут") }
                            OutlinedButton(onClick={from="";to="";errors=emptyList()}) { Text("Очистить") }
                        }
                    } else {
                        OutlinedTextField(value=bulk, onValueChange={bulk=it}, label={Text("Маршруты: город - город - транспорт")},
                            modifier=Modifier.fillMaxWidth().height(130.dp))
                        Button(onClick={
                            val result=com.example.globetravel.domain.RouteTextParser(state.cities).parse(bulk)
                            parsed=result.routes; errors=result.errors
                        }, modifier=Modifier.fillMaxWidth()) { Text("Импортировать") }
                        parsed.forEach { route ->
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text("${route.transport.emoji} ${route.from.name} → ${route.to.name}", Modifier.weight(1f), color=Color.White)
                                TextButton(onClick={parsed=parsed.filterNot{it.id==route.id}}) { Text("Убрать") }
                            }
                        }
                        if(parsed.isNotEmpty()) Button(onClick={vm.addAll(parsed);parsed=emptyList()}, modifier=Modifier.fillMaxWidth()) { Text("Добавить выбранные (${parsed.size})") }
                    }
                    errors.forEach { Text(it, color=Color(0xFFFF8B8B), style=MaterialTheme.typography.bodySmall) }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("Скорость", color=Color.White)
                        Slider(value=state.speed, onValueChange=vm::setSpeed, valueRange=0.5f..5f, modifier=Modifier.weight(1f))
                        Text(String.format("%.1fx",state.speed), color=Color.White)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        Text("Добавленные маршруты", color=Color.White, modifier=Modifier.weight(1f))
                        TextButton(onClick=vm::clear) { Text("Очистить всё") }
                    }
                    LazyColumn(Modifier.heightIn(max=230.dp)) {
                        items(state.routes, key={it.id}) { route ->
                            Row(Modifier.fillMaxWidth().padding(vertical=4.dp), verticalAlignment=Alignment.CenterVertically) {
                                Text(route.transport.emoji, modifier=Modifier.padding(end=8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${route.from.name} → ${route.to.name}", color=Color.White)
                                    Text("${route.transport.title} · ${com.example.globetravel.domain.GlobeMath.distanceKm(route.from,route.to)} км",
                                        color=Color.LightGray, style=MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick={vm.focus(route.id)}) { Text("Показать") }
                                IconButton(onClick={vm.remove(route.id)}) { Icon(Icons.Default.Delete, null, tint=Color.LightGray) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityField(label: String, value: String, cities: List<City>, onValue: (String)->Unit) {
    var expanded by remember { mutableStateOf(false) }
    val matches = remember(value,cities) { if(value.isBlank()) emptyList() else cities.filter{it.name.contains(value,true)}.take(6) }
    ExposedDropdownMenuBox(expanded=expanded && matches.isNotEmpty(), onExpandedChange={expanded=it}) {
        OutlinedTextField(value=value, onValueChange={onValue(it);expanded=true}, label={Text(label)},
            modifier=Modifier.menuAnchor().fillMaxWidth(), singleLine=true)
        ExposedDropdownMenu(expanded=expanded && matches.isNotEmpty(), onDismissRequest={expanded=false}) {
            matches.forEach { city -> DropdownMenuItem(text={Text("${city.name}, ${city.country}")}, onClick={onValue(city.name);expanded=false}) }
        }
    }
}
