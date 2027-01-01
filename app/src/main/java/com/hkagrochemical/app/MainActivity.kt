package com.hkagrochemical.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.BitmapFactory
import coil.compose.AsyncImage
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { AgroApp() } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgroApp() {
    val context = LocalContext.current
    val categories = listOf("कीटनाशक / Insecticides", "फफूंदनाशक / Fungicides", "खरपतवारनाशक / Herbicides", "पोषक तत्व / Nutrients", "बीज एवं अन्य / Seeds & Others")
    data class AgroProduct(val company: String, val name: String, val type: String, val note: String, val url: String)
    val productPhotos = mapOf(
        "Ulala" to "https://in.upl-ltd.com/product_images/ULALA.png",
        "Confidor" to "https://www.cropscience.bayer.in/wp-content/uploads/2024/04/confidor-slide-2.png",
        "Nativo" to "https://d21wnpygiixlkt.cloudfront.net/assets/Crop%20Protection%20Content/CP%20products/Fungicides%20final%20packshots/Nativo-new%20packshot.jpg",
        "Vesnit Complete" to "https://crop-protection.basf.in/sites/basf.in/files/inline-images/Vesnit%20Complete%201.2%20L.png",
        "Acrobat Complete" to "https://dujjhct8zer0r.cloudfront.net/media/prod_image/16630752271766492492.webp"
    )
    val products = listOf(
        AgroProduct("UPL", "Ulala", "कीटनाशक / Insecticide", "कंपनी के अनुसार: रस चूसने वाले कीटों के लिए। फसल और कीट के अनुसार लेबल जाँचें।", "https://www.upl-ltd.com/in"),
        AgroProduct("UPL", "Saaf", "फफूंदनाशक / Fungicide", "कंपनी के अनुसार: फफूंदजनित रोगों के लिए उत्पाद।", "https://www.upl-ltd.com/in"),
        AgroProduct("UPL", "Sweep Power", "खरपतवारनाशक / Herbicide", "खरपतवार नियंत्रण उत्पाद; फसल-विशिष्ट लेबल देखें।", "https://www.upl-ltd.com/in/crop-protection"),
        AgroProduct("UPL", "Electron", "बीज उपचार / Seed Treatment", "कंपनी के अनुसार बीज उपचार श्रेणी का उत्पाद।", "https://www.upl-ltd.com/in"),
        AgroProduct("UPL", "Macarena", "बायोसॉल्यूशन / Biosolution", "कंपनी के अनुसार बायोस्टिमुलेंट श्रेणी।", "https://www.upl-ltd.com/in"),
        AgroProduct("UPL", "Zeba", "जल संरक्षण / Water Conservation", "मिट्टी में नमी संरक्षण श्रेणी का उत्पाद।", "https://www.upl-ltd.com/in"),
        AgroProduct("Bayer", "Decis 2.8", "कीटनाशक / Insecticide", "आधिकारिक Bayer उत्पाद सूची में उपलब्ध; फसल व कीट के लिए लेबल देखें।", "https://www.bayercropscience.in/en/all-products"),
        AgroProduct("Bayer", "Folicur", "फफूंदनाशक / Fungicide", "आधिकारिक Bayer उत्पाद सूची में उपलब्ध; फसल व रोग के लिए लेबल देखें।", "https://www.bayercropscience.in/en/all-products"),
        AgroProduct("Bayer", "Nativo", "फफूंदनाशक / Fungicide", "आधिकारिक Bayer उत्पाद सूची में उपलब्ध; फसल व रोग के लिए लेबल देखें।", "https://www.bayercropscience.in/en/all-products"),
        AgroProduct("Bayer", "Confidor", "कीटनाशक / Insecticide", "आधिकारिक Bayer उत्पाद सूची में उपलब्ध; फसल व कीट के लिए लेबल देखें।", "https://www.bayercropscience.in/en/all-products"),
        AgroProduct("Bayer", "Roundup Speed", "खरपतवारनाशक / Herbicide", "आधिकारिक Bayer उत्पाद सूची में उपलब्ध; उपयोग से पहले फसल/स्थान की अनुमति जाँचें।", "https://www.bayercropscience.in/en/all-products"),
        AgroProduct("BASF", "Vesnit Complete", "खरपतवारनाशक / Herbicide", "BASF के आधिकारिक भारतीय कैटलॉग में सूचीबद्ध। लेबल और फसल की अनुमति जाँचें।", "https://crop-protection.basf.in/hi/Herbicide/Vesnit"),
        AgroProduct("BASF", "Acrobat Complete", "फफूंदनाशक / Fungicide", "BASF फसल सुरक्षा उत्पाद; आधिकारिक जानकारी और लेबल देखें।", "https://crop-protection.basf.in/en/product-information"),
        AgroProduct("BASF", "Exponus", "कीटनाशक / Insecticide", "BASF के आधिकारिक भारतीय पोर्टल पर उत्पाद जानकारी उपलब्ध।", "https://crop-protection.basf.in/en")
    )
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var crop by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    var weatherCity by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf("शहर लिखकर मौसम देखें। / Enter a city to check weather.") }
    var loadingWeather by remember { mutableStateOf(false) }
    var cropPhoto by remember { mutableStateOf<Uri?>(null) }
    var productPhoto by remember { mutableStateOf<Uri?>(null) }
    val cropPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { cropPhoto = it }
    val productPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { productPhoto = it }
    val cropPreview = remember(cropPhoto) { cropPhoto?.let { uri -> try { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null } } }
    val productPreview = remember(productPhoto) { productPhoto?.let { uri -> try { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null } } }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF287A3D))) {
        Scaffold(topBar = { TopAppBar(title = { Text("🌿 H.K AGRO CHEMICAL", fontWeight = FontWeight.Bold) }) }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Text("किसानों के लिए कृषि सहायता | Farmer Support", style = MaterialTheme.typography.titleMedium) }
                item { Text("मौसम की जानकारी | Weather", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(weatherCity, { weatherCity = it }, label = { Text("शहर / City") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Button(enabled = !loadingWeather, onClick = {
                        loadingWeather = true
                        Thread {
                            val result = fetchWeather(weatherCity)
                            (context as? ComponentActivity)?.runOnUiThread { weather = result; loadingWeather = false }
                        }.start()
                    }, modifier = Modifier.fillMaxWidth()) { Text(if (loadingWeather) "मौसम देखा जा रहा है..." else "मौसम देखें / Get Weather") }
                }
                item { ElevatedCard(Modifier.fillMaxWidth()) { Text(weather, Modifier.padding(16.dp)) } }
                item { Text("उत्पाद श्रेणियाँ | Product Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                items(categories) { c -> ElevatedCard(Modifier.fillMaxWidth()) { Text(c, Modifier.padding(16.dp), fontWeight = FontWeight.SemiBold) } }
                item { Text("कंपनी उत्पाद कैटलॉग | Company Products", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                items(products) { p ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            productPhotos[p.name]?.let { photo ->
                                AsyncImage(model = photo, contentDescription = "${p.name} असली पैक फोटो", modifier = Modifier.fillMaxWidth().height(170.dp))
                            }
                            Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("\${p.company} • \${p.type}", style = MaterialTheme.typography.labelMedium)
                            Text(p.note, style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(p.url))) }) { Text("कंपनी की आधिकारिक जानकारी / Official details") }
                        }
                    }
                }
                item { Text("फसल की बीमारी / Crop Problem", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(crop, { crop = it }, label = { Text("फसल का नाम / Crop") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(symptoms, { symptoms = it }, label = { Text("बीमारी या लक्षण / Symptoms") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
                item {
                    OutlinedButton(onClick = { cropPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) { Text(if (cropPhoto == null) "बीमारी की फोटो चुनें / Add disease photo" else "बीमारी की फोटो चुनी गई / Disease photo selected") }
                }
                item { cropPreview?.let { preview -> ElevatedCard(Modifier.fillMaxWidth()) { Image(bitmap = preview, contentDescription = "Crop disease photo", modifier = Modifier.fillMaxWidth().height(190.dp)) } } }
                item { Text("दवाई / Product Photo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(product, { product = it }, label = { Text("दवाई / उत्पाद का नाम") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    OutlinedButton(onClick = { productPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) { Text(if (productPhoto == null) "दवाई के पैक की फोटो चुनें / Add product photo" else "दवाई की फोटो चुनी गई / Product photo selected") }
                }
                item { productPreview?.let { preview -> ElevatedCard(Modifier.fillMaxWidth()) { Image(bitmap = preview, contentDescription = "Medicine package photo", modifier = Modifier.fillMaxWidth().height(190.dp)) } } }
                item { Text("ग्राहक पंजीकरण | Customer Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(name, { name = it }, label = { Text("नाम / Name") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(mobile, { mobile = it }, label = { Text("मोबाइल / Mobile") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(city, { city = it }, label = { Text("शहर / City") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(state, { state = it }, label = { Text("राज्य / State") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Text("आपकी दी गई जानकारी और चुनी गई फोटो WhatsApp पर भेजी जाएगी। फोटो से बीमारी की पक्की पहचान या दवा की खुराक ऐप अपने-आप तय नहीं करता। उत्पाद का लेबल और कृषि विशेषज्ञ की सलाह मानें।", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = {
                        val msg = "H.K AGRO CHEMICAL enquiry\nName: $name\nMobile: $mobile\nCity/State: $city, $state\nCrop: $crop\nSymptoms: $symptoms\nProduct: $product\nWeather city: $weatherCity\nWeather: $weather"
                        val uris = listOfNotNull(cropPhoto, productPhoto)
                        try {
                            if (uris.size == 1) {
                                val i = Intent(Intent.ACTION_SEND).apply { type = "image/*"; putExtra(Intent.EXTRA_STREAM, uris[0]); putExtra(Intent.EXTRA_TEXT, msg); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                                context.startActivity(Intent.createChooser(i, "WhatsApp पर भेजें"))
                            } else if (uris.size > 1) {
                                val i = Intent(Intent.ACTION_SEND_MULTIPLE).apply { type = "image/*"; putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris)); putExtra(Intent.EXTRA_TEXT, msg); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                                context.startActivity(Intent.createChooser(i, "WhatsApp पर भेजें"))
                            } else {
                                val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/918449312992?text=" + Uri.encode(msg)))
                                context.startActivity(i)
                            }
                        } catch (_: Exception) { }
                    }, modifier = Modifier.fillMaxWidth()) { Text("जानकारी और फोटो WhatsApp पर भेजें / Send") }
                }
                item { Text("नोट: इस सूची के उत्पाद नाम कंपनियों की आधिकारिक वेबसाइटों से लिए गए हैं। कुछ उत्पादों की असली पैक फोटो कंपनियों के आधिकारिक पेजों से दिखाई जाती हैं; बाकी फोटो, कीमत और स्टॉक दुकान के सत्यापित कैटलॉग से जोड़ने होंगे। ग्राहक की जानकारी अभी WhatsApp के जरिए भेजी जाती है; यह क्लाउड एडमिन डेटाबेस नहीं है।", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

private fun fetchWeather(city: String): String {
    if (city.isBlank()) return "कृपया शहर का नाम लिखें। / Enter a city."
    return try {
        val q = URLEncoder.encode(city, "UTF-8")
        val geo = URL("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=1&language=hi&format=json").readText()
        val results = org.json.JSONObject(geo).optJSONArray("results") ?: JSONArray()
        if (results.length() == 0) return "शहर नहीं मिला। नाम जाँचें। / City not found."
        val place = results.getJSONObject(0)
        val lat = place.getDouble("latitude"); val lon = place.getDouble("longitude")
        val forecast = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,wind_speed_10m&timezone=auto").readText()
        val current = org.json.JSONObject(forecast).getJSONObject("current")
        "स्थान: ${place.optString("name")}\nतापमान: ${current.optDouble("temperature_2m")}°C\nनमी: ${current.optInt("relative_humidity_2m")}%\nबारिश: ${current.optDouble("precipitation")} mm\nहवा: ${current.optDouble("wind_speed_10m")} km/h\n(वर्तमान मौसम; इंटरनेट आवश्यक)"
    } catch (_: Exception) { "मौसम उपलब्ध नहीं। इंटरनेट कनेक्शन जाँचें और दोबारा प्रयास करें। / Weather unavailable." }
}
