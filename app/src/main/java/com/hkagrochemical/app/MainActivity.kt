package com.hkagrochemical.app

import android.content.Intent
import android.content.ContentValues
import android.provider.MediaStore
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import androidx.compose.ui.graphics.asAndroidBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import coil.compose.AsyncImage
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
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
    data class CropDisease(val crop: String, val disease: String, val signs: String)
    val diseaseLibrary = listOf(
        CropDisease("गेहूँ / Wheat", "पीला रतुआ / Yellow rust", "पत्तियों पर पीली धारियाँ और पीले धूल जैसे फफूंद कण।"),
        CropDisease("गेहूँ / Wheat", "भूरा रतुआ / Brown rust", "पत्तियों पर छोटे भूरे-नारंगी फफोले।"),
        CropDisease("गेहूँ / Wheat", "काला रतुआ / Black rust", "तने और पत्तियों पर गहरे भूरे-काले फफोले।"),
        CropDisease("गेहूँ / Wheat", "करनाल बंट / Karnal bunt", "दाने का कुछ भाग काला पड़ना और मछली जैसी गंध।"),
        CropDisease("गेहूँ / Wheat", "ढीला कंडुआ / Loose smut", "बालियों में दानों की जगह काला चूर्ण दिखाई देना।"),
        CropDisease("धान / Rice", "ब्लास्ट / Blast", "पत्तियों पर आंख या नाव जैसे धूसर केंद्र वाले धब्बे।"),
        CropDisease("धान / Rice", "बैक्टीरियल लीफ ब्लाइट", "पत्ती के किनारों से पीलापन और सूखना; पानी जैसी धारियाँ।"),
        CropDisease("धान / Rice", "शीथ ब्लाइट / Sheath blight", "पत्ती के खोल पर अनियमित हरे-भूरे धब्बे।"),
        CropDisease("धान / Rice", "भूरा धब्बा / Brown spot", "पत्तियों पर गोल या अंडाकार भूरे धब्बे।"),
        CropDisease("धान / Rice", "फॉल्स स्मट / False smut", "कुछ दानों पर पीले-हरे बाद में नारंगी-काले गोले।"),
        CropDisease("सरसों / Mustard", "अल्टरनेरिया झुलसा", "पत्तियों और फलियों पर गोल गहरे concentric धब्बे।"),
        CropDisease("सरसों / Mustard", "सफेद रतुआ / White rust", "पत्तियों की निचली सतह पर सफेद उभरे फफोले।"),
        CropDisease("सरसों / Mustard", "डाउनी मिल्ड्यू", "पत्तियों पर पीले धब्बे और नीचे सफेद-धूसर वृद्धि।"),
        CropDisease("सरसों / Mustard", "तना गलन / Sclerotinia stem rot", "तने पर पानी जैसे धब्बे, सफेद रूई जैसी वृद्धि।"),
        CropDisease("कपास / Cotton", "बैक्टीरियल ब्लाइट / कोणीय पत्ती धब्बा", "पत्तियों पर नसों से घिरे कोणीय धब्बे।"),
        CropDisease("कपास / Cotton", "फ्यूजेरियम उकठा", "पत्तियाँ पीली पड़ना, पौधा मुरझाना और संवहनी ऊतक भूरा होना।"),
        CropDisease("कपास / Cotton", "अल्टरनेरिया पत्ती धब्बा", "पत्तियों पर गोल भूरे धब्बे और छल्लेदार निशान।"),
        CropDisease("गन्ना / Sugarcane", "लाल सड़न / Red rot", "गन्ने को काटने पर अंदर लाल रंग और सफेद पट्टियाँ।"),
        CropDisease("गन्ना / Sugarcane", "कंडुआ / Smut", "ऊपर से काले चाबुक जैसी संरचना निकलना।"),
        CropDisease("गन्ना / Sugarcane", "विल्ट / Wilt", "पत्तियाँ पीली-सूखी, गन्ने के अंदर ऊतक का रंग बदलना।"),
        CropDisease("मक्का / Maize", "टर्सिकम लीफ ब्लाइट", "लंबे नाव जैसे धूसर-भूरे पत्ती धब्बे।"),
        CropDisease("मक्का / Maize", "डाउनी मिल्ड्यू", "पत्तियों पर पीली धारियाँ और नीचे सफेद फफूंद।"),
        CropDisease("मक्का / Maize", "कॉमन रस्ट / Common rust", "पत्तियों पर छोटे लाल-भूरे उभरे फफोले।"),
        CropDisease("चना / Chickpea", "उकठा / Fusarium wilt", "पौधे का अचानक मुरझाना; जड़/तने के अंदर भूरापन।"),
        CropDisease("चना / Chickpea", "एस्कोकाइटा झुलसा", "तने, पत्तियों और फलियों पर गोल धब्बे जिनमें छोटे काले बिंदु।"),
        CropDisease("चना / Chickpea", "ड्राई रूट रॉट", "पौधे सूखना, जड़ें भूरी और भुरभुरी होना।"),
        CropDisease("मसूर / Lentil", "जंग / Rust", "पत्तियों और तनों पर नारंगी-भूरे फफोले।"),
        CropDisease("मसूर / Lentil", "उकठा / Wilt", "पौधे पीले होकर मुरझाना और सूखना।"),
        CropDisease("आलू / Potato", "अगेती झुलसा / Early blight", "निचली पत्तियों पर छल्लेदार लक्ष्य जैसे भूरे धब्बे।"),
        CropDisease("आलू / Potato", "पछेती झुलसा / Late blight", "पत्तियों पर तेजी से फैलते पानी जैसे भूरे धब्बे; नमी में नीचे सफेद फफूंद।"),
        CropDisease("आलू / Potato", "काला स्कर्फ / Black scurf", "कंद की सतह पर मिट्टी जैसे काले कठोर धब्बे।"),
        CropDisease("टमाटर / Tomato", "अगेती झुलसा / Early blight", "पुरानी पत्तियों पर concentric छल्लों वाले धब्बे।"),
        CropDisease("टमाटर / Tomato", "पछेती झुलसा / Late blight", "पत्तियों पर पानी जैसे धब्बे, फल पर भूरे सख्त धब्बे।"),
        CropDisease("टमाटर / Tomato", "बैक्टीरियल विल्ट", "पौधा हरा रहते अचानक मुरझाना; तने से दूधिया धारा निकल सकती है।"),
        CropDisease("टमाटर / Tomato", "लीफ कर्ल वायरस", "पत्तियाँ ऊपर की ओर मुड़ना, छोटी रहना और पौधा बौना होना।"),
        CropDisease("प्याज / Onion", "पर्पल ब्लॉच / Purple blotch", "पत्तियों पर बैंगनी केंद्र वाले लंबे धब्बे।"),
        CropDisease("प्याज / Onion", "डाउनी मिल्ड्यू", "पत्तियों पर पीले धब्बे और नम मौसम में धूसर-बैंगनी वृद्धि।"),
        CropDisease("मिर्च / Chilli", "डाइबैक एवं फल सड़न", "टहनियों का सिरा सूखना और फल पर धँसे काले धब्बे।"),
        CropDisease("मिर्च / Chilli", "पाउडरी मिल्ड्यू", "पत्तियों पर सफेद पाउडर जैसी परत।"),
        CropDisease("बैंगन / Brinjal", "फोमोप्सिस झुलसा एवं फल सड़न", "पत्तियों पर गोल धब्बे और फलों पर धँसे सड़े हिस्से।"),
        CropDisease("मूंगफली / Groundnut", "टिक्का रोग / Leaf spot", "पत्तियों पर छोटे भूरे-काले धब्बे, कभी पीला घेरा।"),
        CropDisease("मूंगफली / Groundnut", "रस्ट / Rust", "पत्तियों की निचली सतह पर नारंगी-भूरे फफोले।"),
        CropDisease("मटर / Pea", "पाउडरी मिल्ड्यू", "पत्तियों और फलियों पर सफेद पाउडर जैसी परत।"),
        CropDisease("मटर / Pea", "एस्कोकाइटा झुलसा", "पत्तियों, तनों और फलियों पर भूरे धब्बे।")
    )
    val productPhotos = mapOf(
        "Ulala" to "https://in.upl-ltd.com/product_images/ULALA.png",
        "Saaf" to "https://www.shetakariraja.com/web/image/product.template/411/image_1920?unique=cd7ad49",
        "Sweep Power" to "https://www.shetakariraja.com/web/image/product.template/407/image_1920?unique=006bf42",
        "Confidor" to "https://www.cropscience.bayer.in/wp-content/uploads/2024/04/confidor-slide-2.png",
        "Decis 2.8" to "https://d21wnpygiixlkt.cloudfront.net/assets/Crop%20Protection%20Content/CP%20products/Insecticides%20final%20packshots/Decis-2.8-Packshot.jpg",
        "Folicur" to "https://www.shetakariraja.com/web/image/product.template/552/image_1920?unique=ecd681b",
        "Nativo" to "https://d21wnpygiixlkt.cloudfront.net/assets/Crop%20Protection%20Content/CP%20products/Fungicides%20final%20packshots/Nativo-new%20packshot.jpg",
        "Roundup Speed" to "https://d21wnpygiixlkt.cloudfront.net/assets/Crop%20Protection%20Content/CP%20products/Herbicides%20final%20packshots/Roundup-Speed-Packshot.jpg",
        "Vesnit Complete" to "https://crop-protection.basf.in/sites/basf.in/files/inline-images/Vesnit%20Complete%201.2%20L.png",
        "Acrobat Complete" to "https://dujjhct8zer0r.cloudfront.net/media/prod_image/16630752271766492492.webp",
        "Exponus" to "https://crop-protection.basf.in/sites/basf.in/files/2022-06/17_ml_dlb.png",
        "Mn-Chel" to "https://ariesagro.com/wp-content/uploads/2022/11/mnchel-3.png",
        "ProZinc" to "https://ariesagro.com/wp-content/uploads/2022/11/Group-1000005249.png",
        "Chelamin Gold" to "https://ariesagro.com/wp-content/uploads/2022/11/Chelamin-Gold_New-low-663x1024.png",
        "Calpro" to "https://ariesagro.com/wp-content/uploads/2022/11/calpro.png",
        "Chelacop" to "https://ariesagro.com/wp-content/uploads/2022/11/chelacop-250gm.png",
        "Chelamag" to "https://ariesagro.com/wp-content/uploads/2022/11/chelamag-2.png",
        "Chelacal" to "https://ariesagro.com/wp-content/uploads/2022/11/chelacal-1kg.png",
        "Chelafer" to "https://ariesagro.com/wp-content/uploads/2022/11/chelafer-500gm-2-1-1.png",
        "Agromin Gold" to "https://ariesagro.com/wp-content/uploads/2022/11/Agromin-Gold-2.png",
        "Abacin" to "https://www.crystalcropprotection.com/images/cropProtection/160066896120200921.jpg",
        "Spinoace" to "https://insecticidesindia.com/wp-content/uploads/2026/07/Spinoace-1-1-768x1671.png",
        "Granuvia" to "https://insecticidesindia.com/wp-content/uploads/2026/07/Granuvia-Pack-front-11-768x768.png"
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
        AgroProduct("BASF", "Exponus", "कीटनाशक / Insecticide", "BASF के आधिकारिक भारतीय पोर्टल पर उत्पाद जानकारी उपलब्ध।", "https://crop-protection.basf.in/en"),
        AgroProduct("Aries Agro", "Mn-Chel", "पोषक तत्व / Micronutrient", "मैंगनीज EDTA आधारित पौध पोषण उत्पाद।", "https://ariesagro.com/mn-chel/"),
        AgroProduct("Aries Agro", "Agromin Gold", "पोषक तत्व / Micronutrient", "माइक्रोन्यूट्रिएंट मिश्रण; आधिकारिक उत्पाद विवरण देखें।", "https://ariesagro.com/agromin-gold/"),
        AgroProduct("Aries Agro", "ProZinc", "पोषक तत्व / Micronutrient", "जिंक आधारित पौध पोषण उत्पाद।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Aries Agro", "Chelamin Gold", "पोषक तत्व / Micronutrient", "जिंक EDTA आधारित माइक्रोन्यूट्रिएंट।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Aries Agro", "Calpro", "पोषक तत्व / Micronutrient", "कैल्शियम आधारित पौध पोषण उत्पाद।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Aries Agro", "Chelacop", "पोषक तत्व / Micronutrient", "कॉपर EDTA आधारित माइक्रोन्यूट्रिएंट।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Aries Agro", "Chelamag", "पोषक तत्व / Micronutrient", "मैग्नीशियम EDTA आधारित माइक्रोन्यूट्रिएंट।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Aries Agro", "Chelacal", "पोषक तत्व / Micronutrient", "कैल्शियम EDTA आधारित माइक्रोन्यूट्रिएंट।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Aries Agro", "Chelafer", "पोषक तत्व / Micronutrient", "आयरन EDTA आधारित माइक्रोन्यूट्रिएंट।", "https://ariesagro.com/product-filter/"),
        AgroProduct("Crystal Crop Protection", "Abacin", "कीटनाशक / Insecticide", "Crystal के आधिकारिक उत्पाद पोर्टल पर सूचीबद्ध। फसल/कीट का लेबल जाँचें।", "https://www.crystalcropprotection.com/cropprotection"),
        AgroProduct("Crystal Crop Protection", "Bavistin", "फफूंदनाशक / Fungicide", "Crystal का प्रमुख ब्रांड; सही फसल और रोग के लिए लेबल जाँचें।", "https://www.crystalcropprotection.com/cropprotection"),
        AgroProduct("Crystal Crop Protection", "Dursban", "कीटनाशक / Insecticide", "Crystal के आधिकारिक उत्पाद पोर्टल पर सूचीबद्ध। लेबल निर्देश देखें।", "https://www.crystalcropprotection.com/cropprotection"),
        AgroProduct("Crystal Crop Protection", "Proclaim", "कीटनाशक / Insecticide", "Crystal के आधिकारिक उत्पाद पोर्टल पर सूचीबद्ध। लेबल निर्देश देखें।", "https://www.crystalcropprotection.com/cropprotection"),
        AgroProduct("Tractor Brand (IIL)", "Spinoace", "कीटनाशक / Insecticide", "Insecticides India के आधिकारिक पेज पर उत्पाद विवरण उपलब्ध।", "https://insecticidesindia.com/spinoace/"),
        AgroProduct("Tractor Brand (IIL)", "Granuvia", "कीटनाशक / Insecticide", "धान के लिए आधिकारिक उत्पाद विवरण देखें; लेबल निर्देश मानें।", "https://insecticidesindia.com/granuvia/"),
        AgroProduct("Tractor Brand (IIL)", "Sparcle", "कीटनाशक / Insecticide", "Tractor Brand की आधिकारिक उत्पाद सूची में उपलब्ध।", "https://insecticidesindia.com/insecticide/"),
        AgroProduct("Tractor Brand (IIL)", "Victor Gold", "कीटनाशक / Insecticide", "Tractor Brand की आधिकारिक उत्पाद सूची में उपलब्ध।", "https://insecticidesindia.com/insecticide/"),
        AgroProduct("Tractor Brand (IIL)", "Shinwa", "कीटनाशक / Insecticide", "Tractor Brand की आधिकारिक उत्पाद सूची में उपलब्ध।", "https://insecticidesindia.com/insecticide/")
    )
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var crop by remember { mutableStateOf("") }
    var diseaseSearch by remember { mutableStateOf("") }
    var productSearch by remember { mutableStateOf("") }
    var selectedProductCategory by remember { mutableStateOf("सभी") }
    var selectedTab by remember { mutableStateOf("होम") }
    var symptoms by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    var weatherCity by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf("शहर लिखकर मौसम देखें। / Enter a city to check weather.") }
    var loadingWeather by remember { mutableStateOf(false) }
    var cropStage by remember { mutableStateOf("") }
    var cropAgeDays by remember { mutableStateOf("") }
    var cropCarePlan by remember { mutableStateOf("फसल, अवस्था और बुवाई के दिन भरकर देखभाल योजना बनाएँ।") }
    var cropPhoto by remember { mutableStateOf<Uri?>(null) }
    var cropCameraPhoto by remember { mutableStateOf<ImageBitmap?>(null) }
    var aiConsent by remember { mutableStateOf(false) }
    var customerDataConsent by remember { mutableStateOf(false) }
    var aiTask by remember { mutableStateOf("रोग") }
    var aiLoading by remember { mutableStateOf(false) }
    var aiResult by remember { mutableStateOf("फोटो चुनकर सहमति दें, फिर AI जाँच चलाएँ।") }
    val scope = rememberCoroutineScope()
    var productPhoto by remember { mutableStateOf<Uri?>(null) }
    val cropPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { cropPhoto = it; cropCameraPhoto = null }
    var cameraOutputUri by remember { mutableStateOf<Uri?>(null) }
    val cropCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = cameraOutputUri
        if (success && uri != null) {
            cropPhoto = uri
            cropCameraPhoto = null
            aiResult = "कैमरे की पूरी गुणवत्ता वाली फोटो तैयार है। अब AI जाँच चलाएँ।"
        } else {
            uri?.let { context.contentResolver.delete(it, null, null) }
            aiResult = "फोटो नहीं ली जा सकी। कृपया दोबारा कोशिश करें।"
        }
    }
    val productPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { productPhoto = it }
    val cropPreview = remember(cropPhoto) { cropPhoto?.let { uri -> decodeCropBitmap(context, uri)?.asImageBitmap() } }
    val cropImageBytes = remember(cropPhoto, cropCameraPhoto) { try { val bmp = cropCameraPhoto?.asAndroidBitmap() ?: cropPhoto?.let { uri -> decodeCropBitmap(context, uri) }; bmp?.let { image -> ByteArrayOutputStream().use { out -> image.compress(Bitmap.CompressFormat.JPEG, 90, out); out.toByteArray() } } } catch (_: Exception) { null } }
    val productPreview = remember(productPhoto) { productPhoto?.let { uri -> try { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } } catch (_: Exception) { null } } }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF287A3D))) {
        Scaffold(topBar = { TopAppBar(title = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Image(painter = painterResource(id = R.drawable.hk_agro_logo), contentDescription = "H.K Agro Chemical logo", modifier = Modifier.size(36.dp)); Text("H.K AGRO CHEMICAL", fontWeight = FontWeight.Bold) } }) }, bottomBar = { NavigationBar { listOf("होम", "स्कैन", "रोग", "उत्पाद", "मौसम", "और").forEach { tab -> NavigationBarItem(selected = selectedTab == tab, onClick = { selectedTab = tab }, icon = { Text(when(tab) { "होम" -> "⌂"; "स्कैन" -> "◎"; "रोग" -> "✿"; "उत्पाद" -> "▣"; "मौसम" -> "☀"; else -> "⋯" }) }, label = { Text(tab) }) } } }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Text("किसानों के लिए कृषि सहायता | Farmer Support", style = MaterialTheme.typography.titleMedium) }
                item {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Image(painter = painterResource(id = R.drawable.hk_agro_logo), contentDescription = "H.K Agro Chemical logo", modifier = Modifier.size(76.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("H.K AGRO CHEMICAL", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("किसानों के लिए कृषि सहायता", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Farmer Support • Products • Crop Diseases", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (selectedTab == "होम") {
                    item {
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("नमस्ते किसान भाई! 🌱", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("फसल की फोटो से शुरुआती रोग जाँच, फसल जानकारी और खेती की जरूरी सुविधाएँ एक जगह।")
                                Button(onClick = { selectedTab = "स्कैन" }, modifier = Modifier.fillMaxWidth()) { Text("📷 फसल की बीमारी स्कैन करें") }
                                OutlinedButton(onClick = { selectedTab = "रोग" }, modifier = Modifier.fillMaxWidth()) { Text("🌿 फसल और रोग लाइब्रेरी खोलें") }
                            }
                        }
                    }
                    item {
                        Text("कृषि सुविधाएँ | Farm Tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ElevatedCard(Modifier.weight(1f)) {
                                Column(Modifier.fillMaxWidth().clickable { selectedTab = "उत्पाद" }.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🧴", style = MaterialTheme.typography.headlineMedium)
                                    Text("दवा कैटलॉग", fontWeight = FontWeight.SemiBold)
                                    Text("कंपनी उत्पाद", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            ElevatedCard(Modifier.weight(1f)) {
                                Column(Modifier.fillMaxWidth().clickable { selectedTab = "मौसम" }.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("☀️", style = MaterialTheme.typography.headlineMedium)
                                    Text("मौसम", fontWeight = FontWeight.SemiBold)
                                    Text("तापमान व बारिश", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    item {
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("फसल सुरक्षा के जरूरी कदम", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("• खेत का नियमित निरीक्षण करें और प्रभावित पौधों की साफ फोटो लें।")
                                Text("• रोग या कीट की पुष्टि के बाद ही उत्पाद चुनें।")
                                Text("• हमेशा फसल पर स्वीकृत लेबल, मात्रा और सुरक्षा निर्देश मानें।")
                            }
                        }
                    }
                }
                if (selectedTab == "उत्पाद") {
                item { Text("उत्पाद श्रेणियाँ | Product Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                items(categories) { c -> ElevatedCard(Modifier.fillMaxWidth()) { Text(c, Modifier.padding(16.dp), fontWeight = FontWeight.SemiBold) } }
                item { Text("कंपनी उत्पाद कैटलॉग | Company Products", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(productSearch, { productSearch = it }, label = { Text("दवा / कंपनी / श्रेणी खोजें") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("श्रेणी चुनें", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("सभी", "कीटनाशक", "फफूंदनाशक").forEach { category ->
                                FilterChip(selected = selectedProductCategory == category, onClick = { selectedProductCategory = category }, label = { Text(category) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("खरपतवारनाशक", "पोषक तत्व").forEach { category ->
                                FilterChip(selected = selectedProductCategory == category, onClick = { selectedProductCategory = category }, label = { Text(category) })
                            }
                        }
                    }
                }
                items(products.filter { p ->
                    (productSearch.isBlank() || p.name.contains(productSearch, true) || p.company.contains(productSearch, true) || p.type.contains(productSearch, true) || p.note.contains(productSearch, true)) &&
                    (selectedProductCategory == "सभी" || p.type.contains(selectedProductCategory, true))
                }) { p ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            productPhotos[p.name]?.let { photo ->
                                AsyncImage(model = photo, contentDescription = "${p.name} असली पैक फोटो", modifier = Modifier.fillMaxWidth().height(170.dp))
                            }
                            Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${p.company} • ${p.type}", style = MaterialTheme.typography.labelMedium)
                            Text(p.note, style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(p.url))) }) { Text("कंपनी की आधिकारिक जानकारी / Official details") }
                        }
                    }
                }
                }
                if (selectedTab == "रोग") {
                item { Text("सभी प्रमुख फसलों के रोग | Crop Disease Library", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(diseaseSearch, { diseaseSearch = it }, label = { Text("फसल या बीमारी खोजें / Search crop or disease") }, modifier = Modifier.fillMaxWidth()) }
                items(diseaseLibrary.filter { diseaseSearch.isBlank() || it.crop.contains(diseaseSearch, true) || it.disease.contains(diseaseSearch, true) || it.signs.contains(diseaseSearch, true) }) { d ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(d.crop, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(d.disease, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("पहचान के संकेत: ${d.signs}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("पुष्टि की स्थिति: अभी पुष्टि बाकी है / Status: NOT CONFIRMED", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                            Text("यह 17 प्रमुख फसलों की शुरुआती रोग-संदर्भ सूची है, अंतिम निदान नहीं। केवल फोटो या लक्षण देखकर बीमारी पक्की नहीं मानी जाएगी।")
                            Text("पुष्टि के लिए: (1) पूरी फसल और प्रभावित पत्ते/तने/फल की साफ फोटो लें, (2) खेत में रोग का फैलाव और हाल की सिंचाई/मौसम देखें, (3) जरूरत पर कृषि विज्ञान केंद्र या कृषि विशेषज्ञ से नमूने की जाँच कराएँ।")
                            Text("विशेषज्ञ की जाँच के बाद ही बीमारी को पुष्ट मानें। तब तक कोई दवा या खुराक केवल इस सूची के आधार पर न चुनें।")
                        }
                    }
                }
                }
                if (selectedTab == "मौसम") {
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
                }
                if (selectedTab == "होम") {
                item {
                    Text("🌱 स्मार्ट फसल देखभाल योजना | Smart Crop Care Plan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Plantix जैसे खेती मार्गदर्शन: फसल की अवस्था के अनुसार सामान्य सलाह", style = MaterialTheme.typography.bodyMedium)
                            OutlinedTextField(cropStage, { cropStage = it }, label = { Text("फसल की अवस्था (बुवाई / अंकुरण / बढ़वार / फूल / फल)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(cropAgeDays, { cropAgeDays = it }, label = { Text("बुवाई के बाद कितने दिन हुए? (वैकल्पिक)") }, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { cropCarePlan = getCropCarePlan(crop, cropStage, cropAgeDays, weather) }, modifier = Modifier.fillMaxWidth()) {
                                Text("मेरी फसल की देखभाल योजना बनाएँ")
                            }
                            Text(cropCarePlan, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                }
                if (selectedTab == "स्कैन") {
                item { Text("फसल की बीमारी / Crop Problem", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { OutlinedTextField(crop, { crop = it }, label = { Text("फसल का नाम / Crop") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("जल्दी फसल चुनें | Quick crop selection", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("धान", "टमाटर", "आलू", "मक्का").forEach { c ->
                                FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("सेब", "अंगूर", "संतरा", "सोयाबीन").forEach { c ->
                                FilterChip(selected = crop == c, onClick = { crop = c }, label = { Text(c) })
                            }
                        }
                        Text("AI फोटो जाँच में कुछ चुनी हुई फसलें ही समर्थित हैं; अन्य फसलों के लिए रोग लाइब्रेरी और विशेषज्ञ सलाह देखें।", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item { OutlinedTextField(symptoms, { symptoms = it }, label = { Text("बीमारी या लक्षण / Symptoms") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
                item {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("लक्षणों से शुरुआती सलाह / Symptom-based guidance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("गेहूँ के लक्षण ऊपर लिखें—जैसे पीली धारियाँ, नारंगी फफोले, पौधा मुरझाना या बालियों में काला चूर्ण।", style = MaterialTheme.typography.bodySmall)
                            Button(onClick = {
                                val cropMatches = diseaseLibrary.filter { it.crop.contains(crop.trim(), ignoreCase = true) || (canonicalCropName(it.crop) == canonicalCropName(crop) && canonicalCropName(crop).isNotBlank()) }
                                val symptomWords = symptoms.lowercase(java.util.Locale.ROOT).split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 3 }
                                val symptomMatches = if (symptomWords.isEmpty()) emptyList() else cropMatches.filter { entry ->
                                    val searchable = (entry.disease + " " + entry.signs).lowercase(java.util.Locale.ROOT)
                                    symptomWords.any { word -> searchable.contains(word) }
                                }
                                aiResult = when {
                                    crop.isBlank() -> "पहले फसल का नाम लिखें।"
                                    cropMatches.isEmpty() -> "इस फसल की रोग-संदर्भ सूची अभी उपलब्ध नहीं है। साफ फोटो लेकर KVK/कृषि विशेषज्ञ से पुष्टि करें।"
                                    symptoms.isBlank() -> "इस फसल के लिए उपलब्ध रोग-संदर्भ:\\n" + cropMatches.joinToString("\\n") { "• ${it.disease}: ${it.signs}" } + "\\n\\nलक्षण लिखें तो मिलते-जुलते संदर्भ दिखेंगे। यह पक्की पहचान नहीं है।"
                                    symptomMatches.isNotEmpty() -> "लक्षणों से मिलते-जुलते संदर्भ (पुष्टि नहीं):\\n" + symptomMatches.joinToString("\\n") { "• ${it.disease}: ${it.signs}" } + "\\n\\nकृपया KVK/कृषि विशेषज्ञ से पुष्टि करें; केवल इस आधार पर दवा न चुनें।"
                                    else -> "आपके लिखे लक्षणों से इस फसल की सूची में सीधा मेल नहीं मिला। पूरी फसल और प्रभावित हिस्से की साफ फोटो लेकर KVK/कृषि विशेषज्ञ से पुष्टि करें।"
                                }
                            }, modifier = Modifier.fillMaxWidth()) {
                                Text("फसल के लक्षण और रोग मिलाएँ / Match crop symptoms")
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            val values = ContentValues().apply {
                                put(MediaStore.Images.Media.DISPLAY_NAME, "HKAgroCrop-${System.currentTimeMillis()}.jpg")
                                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                            }
                            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                            if (uri != null) {
                                cameraOutputUri = uri
                                cropCamera.launch(uri)
                            } else {
                                aiResult = "कैमरा फोटो सेव नहीं हो सकी। स्टोरेज उपलब्धता जाँचें।"
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("📷 कैमरा खोलें और पूरी गुणवत्ता वाली फोटो लें / Take full-resolution crop photo") }
                        OutlinedButton(onClick = { cropPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) { Text(if (cropPhoto == null) "गैलरी से फोटो चुनें / Choose from gallery" else "गैलरी फोटो चुनी गई / Gallery photo selected") }
                    }
                }
                item {
                    cropCameraPhoto?.let { preview -> ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { Text("कैमरे से ली गई फोटो / Camera photo", fontWeight = FontWeight.Bold); Image(bitmap = preview, contentDescription = "Camera crop disease photo", modifier = Modifier.fillMaxWidth().height(210.dp)) } } }
                    if (cropCameraPhoto == null) cropPreview?.let { preview -> ElevatedCard(Modifier.fillMaxWidth()) { Image(bitmap = preview, contentDescription = "Crop disease photo", modifier = Modifier.fillMaxWidth().height(190.dp)) } }
                    Text("फसल की समस्या पहचानें / Crop health scan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = aiTask == "रोग", onClick = { aiTask = "रोग" }, label = { Text("🌿 रोग पहचानें") })
                        FilterChip(selected = aiTask == "कीट", onClick = { aiTask = "कीट" }, label = { Text("🐛 कीट पहचानें") })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = aiConsent, onCheckedChange = { aiConsent = it })
                        Text("मैं सहमत हूँ: यह फसल की फोटो बाहरी मुफ्त AI सर्वर पर जाँच के लिए भेजी जाएगी।", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            val bytes = cropImageBytes
                            if (bytes == null) { aiResult = "पहले कैमरे या गैलरी से साफ पत्ती की फोटो चुनें।" }
                            else if (crop.isBlank()) { aiResult = "पहले फसल का नाम लिखें, जैसे धान, टमाटर या आलू।" }
                            else if (!aiConsent) { aiResult = "AI जाँच से पहले फोटो भेजने की सहमति जरूरी है।" }
                            else {
                                aiLoading = true
                                aiResult = "AI जाँच चल रही है… सर्वर उपलब्ध न होने पर दोबारा कोशिश करें।"
                                scope.launch {
                                    aiResult = try { classifyCropPhoto(bytes, crop, aiTask) } catch (e: Exception) { "AI सेवा अभी उपलब्ध नहीं है: ${e.message ?: "कृपया बाद में कोशिश करें"}" }
                                    aiLoading = false
                                }
                            }
                        },
                        enabled = !aiLoading && cropImageBytes != null && aiConsent,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (aiLoading) "जाँच जारी है…" else "🌿 AI से बीमारी जाँचें / Check with AI") }
                    ElevatedCard(Modifier.fillMaxWidth()) { Text(aiResult, Modifier.padding(12.dp)) }
                    Text("ध्यान दें: यह केवल संभावित पहचान है, पक्की बीमारी या दवा की सलाह नहीं। मॉडल सीमित फसलों/रोगों पर प्रशिक्षित है; कम भरोसे या गलत परिणाम की स्थिति में कृषि विशेषज्ञ/KVK से पुष्टि करें। दवा और मात्रा केवल स्वीकृत लेबल देखकर तय करें।", style = MaterialTheme.typography.bodySmall)
                    Text("फोटो अभी ऐप में दिखाई जाएगी। बीमारी की AI पहचान अगला अलग फीचर है; फोटो देखकर अभी अपने-आप दवा तय नहीं होती।", style = MaterialTheme.typography.bodySmall)
                }
                }
                if (selectedTab == "और") {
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
                    Text("आपकी दी गई जानकारी और चुनी गई फोटो केवल आपके द्वारा भेजने पर WhatsApp के जरिए दुकान तक जाएगी। ऐप छिपकर लोकेशन या निजी जानकारी एकत्र नहीं करता। फोटो से बीमारी की पक्की पहचान या दवा की खुराक तय नहीं होती।", style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = customerDataConsent, onCheckedChange = { customerDataConsent = it })
                        Text("मैं सहमति देता/देती हूँ कि मेरे द्वारा भरी जानकारी WhatsApp पर दुकान को भेजी जाए।")
                    }
                    Button(enabled = customerDataConsent && name.isNotBlank() && mobile.filter { it.isDigit() }.length == 10 && city.isNotBlank() && state.isNotBlank(), onClick = {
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
                }
                item { Text("नोट: इस सूची के उत्पाद नाम कंपनियों की आधिकारिक वेबसाइटों से लिए गए हैं। कुछ उत्पादों की असली पैक फोटो कंपनियों के आधिकारिक पेजों से दिखाई जाती हैं; बाकी फोटो, कीमत और स्टॉक दुकान के सत्यापित कैटलॉग से जोड़ने होंगे। ग्राहक की जानकारी अभी WhatsApp के जरिए भेजी जाती है; यह क्लाउड एडमिन डेटाबेस नहीं है।", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

private fun getCropCarePlan(crop: String, stage: String, ageDays: String, weather: String): String {
    if (crop.isBlank()) return "पहले फसल का नाम लिखें।"
    if (stage.isBlank()) return "फसल की अवस्था लिखें, जैसे अंकुरण, बढ़वार, फूल या फल बनना।"
    val stageAdvice = when {
        stage.contains("बुवाई") || stage.contains("sowing", true) ->
            "बुवाई से पहले मिट्टी की जाँच कराएँ, स्थानीय कृषि विश्वविद्यालय/KVK की सिफारिश वाली किस्म और प्रमाणित बीज चुनें। बीज दर, गहराई और कतार दूरी फसल व किस्म के अनुसार रखें।"
        stage.contains("अंकुर") || stage.contains("germ", true) ->
            "अंकुरण समान है या नहीं खेत में देखें। खाली जगहों पर समय रहते सुधार करें, जलभराव न होने दें और खरपतवार की शुरुआती निगरानी करें।"
        stage.contains("बढ़") || stage.contains("vegetative", true) ->
            "पौधों की बढ़वार, पत्तियों का रंग और खेत में पौधों की समानता देखें। सिंचाई मिट्टी की नमी के अनुसार करें; उर्वरक की मात्रा मिट्टी परीक्षण और स्थानीय अनुशंसा से तय करें।"
        stage.contains("फूल") || stage.contains("flower", true) ->
            "फूल आने पर पानी की कमी और जलभराव दोनों से बचाएँ। परागण करने वाले कीटों की रक्षा करें और कीट/रोग की नियमित निगरानी करें।"
        stage.contains("फल") || stage.contains("दाना") || stage.contains("grain", true) || stage.contains("fruit", true) ->
            "फल/दाना बनने के समय खेत की नमी स्थिर रखें। रोग, कीट और पोषक तत्वों के लक्षण देखें; कटाई का समय फसल की परिपक्वता के अनुसार तय करें।"
        else -> "पौधों की नियमित निगरानी करें, खेत से खरपतवार हटाएँ, जलनिकास ठीक रखें और सिंचाई/पोषण स्थानीय फसल अनुशंसा के अनुसार करें।"
    }
    val ageLine = ageDays.toIntOrNull()?.let { "बुवाई के बाद दर्ज अवधि: $it दिन। सही कार्य-समय फसल, किस्म, मौसम और क्षेत्र पर निर्भर करता है।" }
        ?: "बुवाई के बाद के दिन दर्ज नहीं हैं; चाहें तो दिन लिखकर योजना को बेहतर संदर्भ दें।"
    val weatherLine = if (weather.contains("तापमान") || weather.contains("Temperature", true))
        "मौसम संदर्भ: मौसम कार्ड में दिख रही स्थिति देखें; बारिश/तेज हवा के समय छिड़काव न करें।"
        else "मौसम देखकर सिंचाई और खेत के काम तय करें; बारिश की संभावना में जलनिकास खुला रखें।"
    return "फसल: $crop\\nअवस्था: $stage\\n$ageLine\\n\\nअभी के काम:\\n1. $stageAdvice\\n2. खेत का निरीक्षण सप्ताह में कम-से-कम 2 बार करें और प्रभावित पौधों की फोटो रखें।\\n3. पानी व पोषण का निर्णय मिट्टी परीक्षण और स्थानीय कृषि सलाह से करें।\\n4. किसी भी कीटनाशक/फफूंदनाशक का चयन तभी करें जब समस्या की पुष्टि हो; फसल पर स्वीकृत लेबल और विशेषज्ञ की सलाह के बिना दवा/खुराक न अपनाएँ।\\n$weatherLine\\n\\nयह सामान्य मार्गदर्शन है, क्षेत्र-विशिष्ट कृषि सलाह का विकल्प नहीं।"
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



private fun getWheatSymptomAdvice(crop: String, symptoms: String): String {
    val cropKey = crop.lowercase(java.util.Locale.ROOT)
    val text = symptoms.lowercase(java.util.Locale.ROOT)
    if (!(cropKey.contains("गेह") || cropKey.contains("wheat"))) {
        return "यह शुरुआती सलाह अभी गेहूँ के लिए है। फसल का नाम गेहूँ लिखें।"
    }
    if (text.isBlank()) return "लक्षण लिखें—पीली धारियाँ, नारंगी फफोले, मुरझाना या बालियों में काला चूर्ण।"
    val rust = listOf("पीली धार", "पीली लाइन", "नारंगी", "फफोले", "जंग", "rust", "yellow stripe").any { text.contains(it) }
    val smut = listOf("काला चूर्ण", "काली बाली", "बालियों में काला", "loose smut").any { text.contains(it) }
    val bunt = listOf("दाना काला", "दाने काले", "मछली जैसी", "karnal bunt").any { text.contains(it) }
    val wilt = listOf("मुरझा", "सूख", "जड़ सड़", "wilt", "root rot").any { text.contains(it) }
    val out = StringBuilder("गेहूँ के लक्षणों पर शुरुआती رہنمائی — पक्की पहचान नहीं\n")
    if (rust) out.append("• पीली धारियों के साथ पीले/नारंगी उभरे फफोले हों तो पीला/भूरा रतुआ संभव है। पत्ती की दोनों सतहों की फोटो लें।\n")
    if (smut) out.append("• बालियों में दानों की जगह काला चूर्ण हो तो ढीला कंडुआ/कंडुआ रोग की जाँच कराएँ।\n")
    if (bunt) out.append("• दानों पर काला चूर्ण या मछली जैसी गंध हो तो करनाल बंट सहित दाना रोगों की जाँच जरूरी है।\n")
    if (wilt) out.append("• पौधा मुरझाए/सूखे तो जड़, तने का आधार, जल निकास और पोषण भी जाँचें; कारण केवल रोग नहीं हो सकता।\n")
    if (!rust && !smut && !bunt && !wilt) out.append("• लिखे लक्षण किसी एक रोग की पुष्टि नहीं करते। प्रभावित पत्ती के दोनों तरफ, तने के आधार और पूरे खेत की फोटो लें।\n")
    out.append("\nअगला कदम: प्रभावित पौधे का नमूना नजदीकी KVK/कृषि विशेषज्ञ को दिखाएँ और रोग का खेत में फैलाव नोट करें।\n")
    out.append("दवाई: बिना पुष्टि और गेहूँ के लिए भारत में स्वीकृत लेबल जाँचे कोई स्प्रे या मात्रा तय न करें। यह शुरुआती मार्गदर्शन है, AI निदान नहीं।")
    return out.toString()
}

private fun canonicalCropName(value: String): String {
    val v = value.lowercase(java.util.Locale.ROOT).replace("_", " ").replace("-", " ").trim()
    return when {
        v.contains("धान") || v.contains("rice") || v.contains("paddy") -> "rice"
        v.contains("टमाटर") || v.contains("tomato") -> "tomato"
        v.contains("आलू") || v.contains("potato") -> "potato"
        v.contains("मक्का") || v.contains("corn") || v.contains("maize") -> "corn"
        v.contains("सेब") || v.contains("apple") -> "apple"
        v.contains("अंगूर") || v.contains("grape") -> "grape"
        v.contains("संतरा") || v.contains("orange") || v.contains("citrus") -> "orange"
        v.contains("आड़ू") || v.contains("peach") -> "peach"
        v.contains("शिमला मिर्च") || v.contains("bell pepper") || v.contains("capsicum") || v.contains("pepper") -> "pepper"
        v.contains("सोयाबीन") || v.contains("soybean") || v.contains("soya") -> "soybean"
        v.contains("स्ट्रॉबेरी") || v.contains("strawberry") -> "strawberry"
        v.contains("ब्लूबेरी") || v.contains("blueberry") -> "blueberry"
        v.contains("चेरी") || v.contains("cherry") -> "cherry"
        v.contains("रास्पबेरी") || v.contains("raspberry") -> "raspberry"
        v.contains("स्क्वैश") || v.contains("squash") -> "squash"
        else -> ""
    }
}


private fun decodeCropBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth / sample, bounds.outHeight / sample) > 1800) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val orientation = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) } ?: ExifInterface.ORIENTATION_NORMAL
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.preScale(-1f, 1f); matrix.postRotate(270f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.preScale(-1f, 1f); matrix.postRotate(90f) }
        }
        if (matrix.isIdentity) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true).also { if (it !== bitmap) bitmap.recycle() }
    } catch (_: Exception) { null }
}

private suspend fun classifyCropPhoto(photoBytes: ByteArray, selectedCrop: String, task: String): String = withContext(Dispatchers.IO) {
    val isPest = task == "कीट"
    val cropKey = canonicalCropName(selectedCrop)
    if (!isPest && cropKey.isBlank()) return@withContext "इस AI मॉडल में अभी '$selectedCrop' फसल समर्थित नहीं है। गलत बीमारी बताने के बजाय जाँच रोक दी गई है। इस फसल के लिए कृषि विशेषज्ञ/KVK से पुष्टि करें।"
    val endpoint = when { isPest -> "pest"; cropKey == "rice" -> "paddy-disease"; else -> "plant-disease" }
    val boundary = "----HKAgroBoundary" + System.currentTimeMillis()
    val connection = (URL("https://premo625-agrivisor-api.hf.space/predict/$endpoint").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 20000
        readTimeout = 90000
        doOutput = true
        setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        setRequestProperty("Accept", "application/json")
    }
    try {
        DataOutputStream(connection.outputStream).use { out ->
            out.writeBytes("--$boundary\r\n")
            out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"crop.jpg\"\r\n")
            out.writeBytes("Content-Type: image/jpeg\r\n\r\n")
            out.write(photoBytes)
            out.writeBytes("\r\n--$boundary--\r\n")
            out.flush()
        }
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() } ?: "खाली जवाब"
        if (status !in 200..299) "AI सर्वर ने जवाब नहीं दिया (HTTP $status)। थोड़ी देर बाद कोशिश करें।"
        else {
            val json = try { JSONObject(body) } catch (_: Exception) { JSONObject().put("response", body) }
            if (isPest) formatPestAiResult(json, body) else formatCropAiResult(json, body, cropKey)
        }
    } finally { connection.disconnect() }
}


private fun formatPestAiResult(json: JSONObject, rawBody: String): String {
    val nested = json.optJSONObject("prediction")
        ?: json.optJSONObject("result")
        ?: json.optJSONObject("data")
        ?: json
    fun pick(vararg keys: String): String? {
        for (key in keys) {
            val value = nested.opt(key)
            if (value != null && value != JSONObject.NULL && value !is JSONObject && value !is JSONArray) {
                val text = value.toString().trim()
                if (text.isNotEmpty() && text != "null") return text
            }
        }
        return null
    }
    val label = pick("class_name", "pest", "pest_name", "label", "prediction", "class")
    val confidence = pick("confidence_percent", "confidence", "score")
    if (label.isNullOrBlank()) {
        return "कीट पहचान का जवाब मिला, लेकिन नाम साफ़ नहीं मिला।\nतकनीकी जवाब: $rawBody\n\nकृपया साफ़ फोटो लें और कृषि विशेषज्ञ/KVK से पुष्टि करें।"
    }
    val score = confidence?.toDoubleOrNull()?.let { if (it <= 1.0) it * 100.0 else it }
    return buildString {
        append("संभावित कीट: ").append(label.replace("_", " ")).append("\n")
        if (score != null) append("मॉडल confidence: ").append(String.format(java.util.Locale.US, "%.1f%%", score)).append("\n")
        append("\nयह AI की शुरुआती स्क्रीनिंग है, पक्की पहचान नहीं। इस परिणाम के आधार पर कीटनाशक या खुराक अपने-आप तय नहीं की गई है। फसल, कीट और भारत में वर्तमान स्वीकृत लेबल की पुष्टि कृषि विशेषज्ञ/KVK से करें।")
    }
}

private fun formatCropAiResult(json: JSONObject, rawBody: String, expectedCrop: String): String {
    fun firstText(obj: JSONObject, keys: List<String>): String? {
        for (key in keys) {
            val value = obj.opt(key)
            if (value != null && value != JSONObject.NULL && value !is JSONObject && value !is JSONArray) {
                val text = value.toString().trim()
                if (text.isNotEmpty() && text != "null") return text
            }
        }
        return null
    }

    // AgroVisor returns { prediction: { class_name, confidence, is_healthy } }.
    val nested = json.optJSONObject("prediction")
        ?: json.optJSONObject("result")
        ?: json.optJSONObject("data")
        ?: json
    val status = (firstText(json, listOf("prediction_status", "status", "state"))
        ?: firstText(nested, listOf("prediction_status", "status", "state")) ?: "").lowercase()
    val rawLabel = firstText(nested, listOf("class_name", "disease", "predicted_disease", "label", "prediction", "class"))
        ?: firstText(json, listOf("class_name", "disease", "predicted_disease", "label", "prediction", "class"))
    val confidenceRaw = firstText(nested, listOf("confidence_percent", "confidence", "score"))
        ?: firstText(json, listOf("confidence_percent", "confidence", "score"))
    val confidence = confidenceRaw?.toDoubleOrNull()?.let { if (it <= 1.0) it * 100.0 else it }
    val healthyValue = nested.opt("is_healthy")
    val isHealthy = healthyValue == true || rawLabel?.contains("healthy", ignoreCase = true) == true
    val labelParts = rawLabel?.split("___", limit = 2)
    val crop = firstText(nested, listOf("crop", "crop_name", "plant"))
        ?: labelParts?.getOrNull(0)?.replace("_", " ")
    val disease = if (isHealthy) null else (labelParts?.getOrNull(1)?.replace("_", " ")
        ?: rawLabel?.replace("_", " "))

    // Never show a disease result from a model class belonging to a different crop.
    if (expectedCrop != "rice") {
        val predictedCropKey = crop?.let { canonicalCropName(it) } ?: ""
        if (predictedCropKey.isBlank()) {
            return "फसल की पुष्टि नहीं हो सकी। मॉडल ने फसल का नाम साफ़ नहीं बताया, इसलिए बीमारी का परिणाम नहीं दिखाया गया। कृपया साफ फोटो लें और KVK/कृषि विशेषज्ञ से पुष्टि करें।"
        }
        if (predictedCropKey != expectedCrop) {
            return "फसल मेल नहीं खाती। आपने '$expectedCrop' चुनी है, लेकिन AI ने '${crop}' बताया। इसलिए इस बीमारी के परिणाम को गलत होने से बचाने के लिए रोक दिया गया है। सही फसल चुनकर दोबारा फोटो जाँचें।"
        }
    }

    if (status.contains("reject") || status.contains("uncertain") || status.contains("not_crop") ||
        status.contains("not_ready") || status.contains("unavailable") || rawLabel.isNullOrBlank()) {
        val reason = firstText(nested, listOf("message", "reason", "validation_message"))
            ?: firstText(json, listOf("message", "reason", "validation_message"))
            ?: "फोटो से बीमारी की भरोसेमंद पहचान नहीं हो सकी।"
        return "पहचान की स्थिति: पुष्टि नहीं हुई\n$reason\n\nकृपया प्रभावित पत्ती/तने/फल की साफ, नज़दीक से फोटो लें। अभी कोई दवाई न चुनें; कृषि विशेषज्ञ/KVK से पुष्टि करें।"
    }

    if (confidence != null && confidence < 60.0) {
        return "कम भरोसे वाला परिणाम\nसंभावित पहचान: ${rawLabel.replace("_", " ")}\nमॉडल confidence: ${String.format(java.util.Locale.US, "%.1f%%", confidence)}\n\nइस स्तर पर बीमारी की पहचान स्वीकार न करें और कोई दवाई न चुनें। बेहतर रोशनी में प्रभावित हिस्से की नज़दीकी फोटो लेकर दोबारा जाँचें तथा KVK/कृषि विशेषज्ञ से पुष्टि करें।"
    }

    val out = StringBuilder()
    if (isHealthy) {
        out.append("मॉडल के अनुसार पत्ती स्वस्थ जैसी दिखती है।\n")
    } else {
        out.append("संभावित बीमारी: ").append(disease ?: rawLabel).append("\n")
    }
    if (!crop.isNullOrBlank()) out.append("फसल: ").append(crop).append("\n")
    if (confidence != null) out.append("मॉडल confidence: ").append(String.format(java.util.Locale.US, "%.1f%%", confidence)).append("\n")
    out.append("\nयह AI की शुरुआती स्क्रीनिंग है, पक्की पुष्टि नहीं। मॉडल का confidence वास्तविक सटीकता की गारंटी नहीं है।\n")
    out.append("दवाई: इस परिणाम से अपने-आप कोई दवाई या खुराक तय नहीं की गई है। फसल और रोग के लिए भारत में वर्तमान में अनुमोदित/पंजीकृत उत्पाद का लेबल जाँचकर ही चयन करें।\n")
    out.append("अगला कदम: पूरी फसल और प्रभावित पत्ती/तना/फल की अलग-अलग साफ फोटो लेकर कृषि विशेषज्ञ या KVK से पुष्टि करें।")
    return out.toString()
}
