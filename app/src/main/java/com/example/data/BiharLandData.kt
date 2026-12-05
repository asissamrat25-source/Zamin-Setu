package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.KhataGreen
import com.example.ui.theme.MutationTeal
import com.example.ui.theme.PanjiBlue
import com.example.ui.theme.PropertyAmber
import com.example.ui.theme.RegistryCrimson

enum class ServiceKind {
    PANJI_II,
    APNA_KHATA,
    DAKHIL_KHARIJ,
    REGISTRY_ONLINE,
    PLOT_BUY_SELL,
    BHU_LAGAN,
    BHU_NAKSHA,
    PARIMARJAN,
    LPC_ONLINE,
    RERA_BIHAR
}

data class PortalService(
    val id: String,
    val kind: ServiceKind,
    val titleHi: String,
    val titleEn: String,
    val subtitleHi: String,
    val subtitleEn: String,
    val url: String,
    val accentColor: Color,
    val isPrimaryFive: Boolean = false,
    val stepsHi: List<String>,
    val stepsEn: List<String>,
    val requiredInfoHi: List<String>,
    val requiredInfoEn: List<String>
)

data class BiharDistrict(
    val id: String,
    val nameHi: String,
    val nameEn: String,
    val divisionHi: String,
    val divisionEn: String,
    val commonLaggiHaath: Double
)

data class GlossaryItem(
    val termHi: String,
    val termEn: String,
    val meaningHi: String,
    val meaningEn: String
)

data class ChecklistItem(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val detailHi: String,
    val detailEn: String,
    val linkedPortalId: String? = null
)

object BiharLandData {

    val portalServices: List<PortalService> = listOf(
        PortalService(
            id = "panji_2",
            kind = ServiceKind.PANJI_II,
            titleHi = "पंजी-II देखें",
            titleEn = "View Register-II",
            subtitleHi = "जमाबंदी पंजी व रैयत विवरण",
            subtitleEn = "Jamabandi Register & Raiyat details",
            url = "https://biharbhumi.bihar.gov.in/Biharbhumi/ViewJamabandi",
            accentColor = PanjiBlue,
            isPrimaryFive = true,
            stepsHi = listOf(
                "पोर्टल खुलने पर अपना जिला (District) और अंचल (Anchal) चुनें।",
                "हल्का और मौजा का नाम चुनकर 'Proceed' पर क्लिक करें।",
                "भाग वर्तमान / पृष्ठ संख्या, रैयत का नाम, खाता या प्लॉट (खेसरा) नंबर से खोजें।",
                "सुरक्षा कोड (Captcha) भरें और 'Search' दबाकर अपनी पंजी-II कॉपी देखें।"
            ),
            stepsEn = listOf(
                "Select your District and Anchal (Circle) on the official Bihar Bhumi portal.",
                "Choose Halka and Mauza name and tap 'Proceed'.",
                "Search using Bhag Vartaman / Prishth Sankhya, Raiyat Name, Khata, or Khesra number.",
                "Enter the captcha code and click 'Search' to inspect your Jamabandi Register-II."
            ),
            requiredInfoHi = listOf("जिला व अंचल", "हल्का व मौजा", "जमाबंदी संख्या / खाता या खेसरा नंबर"),
            requiredInfoEn = listOf("District & Anchal", "Halka & Mauza", "Jamabandi No. / Khata or Khesra No.")
        ),
        PortalService(
            id = "apna_khata",
            kind = ServiceKind.APNA_KHATA,
            titleHi = "अपना खाता देखें",
            titleEn = "View Apna Khata",
            subtitleHi = "अधिकार अभिलेख (खतियान) की नकल",
            subtitleEn = "Record of Rights (Khatiyan) lookup",
            url = "https://biharbhumi.bihar.gov.in/Biharbhumi/",
            accentColor = KhataGreen,
            isPrimaryFive = true,
            stepsHi = listOf(
                "होम पेज पर 'अपना खाता देखें' विकल्प चुनें और बिहार मानचित्र पर अपने जिले पर क्लिक करें।",
                "नक्शे में अपना अंचल चुनें और मौजा की सूची से अपना गांव/मौजा खोजें।",
                "मौजा के समस्त खाते, खाता संख्या, खेसरा संख्या या रैयत के नाम से खतियान देखें।"
            ),
            stepsEn = listOf(
                "Tap 'Apna Khata Dekhein' on Bihar Bhumi and select your district on the map.",
                "Pick your Anchal (Circle) and search your Mauza (village) from the list.",
                "View Khatiyan details by Khata number, Khesra number, or landowner name."
            ),
            requiredInfoHi = listOf("जिला, अंचल व मौजा", "खाता संख्या या खेसरा संख्या", "रैयत का नाम (वैकल्पिक)"),
            requiredInfoEn = listOf("District, Anchal & Mauza", "Khata or Khesra Number", "Raiyat Name (Optional)")
        ),
        PortalService(
            id = "dakhil_kharij",
            kind = ServiceKind.DAKHIL_KHARIJ,
            titleHi = "दाखिल-खारिज करें",
            titleEn = "Dakhil-Kharij",
            subtitleHi = "ऑनलाइन नामांतरण आवेदन व स्थिति",
            subtitleEn = "Online Mutation apply & status track",
            url = "https://biharbhumi.bihar.gov.in/Biharbhumi/UserLogin",
            accentColor = MutationTeal,
            isPrimaryFive = true,
            stepsHi = listOf(
                "नागरिक लॉगिन (Citizen Login) से मोबाइल नंबर व OTP द्वारा साइन-इन करें।",
                "'ऑनलाइन दाखिल-खारिज आवेदन करें' चुनें और जिला-अंचल भरें।",
                "क्रेता, विक्रेता, केवाला (रजिस्ट्री डीड) विवरण और प्लॉट विवरण दर्ज करें।",
                "सभी दस्तावेजों की एकल PDF अपलोड करें और रसीद (Case Number) सुरक्षित रखें।"
            ),
            stepsEn = listOf(
                "Sign in on Bihar Bhumi Citizen Login using your mobile number and OTP.",
                "Choose 'Apply Online Mutation' and enter your District and Anchal.",
                "Fill Buyer, Seller, Sale Deed (Kewala) details, and Plot/Khesra information.",
                "Upload the combined PDF of supporting documents and save the Case Number receipt."
            ),
            requiredInfoHi = listOf("रजिस्टर्ड केवाला (Sale Deed PDF)", "विक्रेता की जमाबंदी प्रति", "क्रेता-विक्रेता का आधार / पहचान पत्र", "हल्का रसीद (अद्यतन लगान)"),
            requiredInfoEn = listOf("Registered Sale Deed (PDF)", "Seller's Jamabandi Copy", "Buyer & Seller ID Proof", "Updated Land Revenue Receipt")
        ),
        PortalService(
            id = "registry_online",
            kind = ServiceKind.REGISTRY_ONLINE,
            titleHi = "रजिस्ट्री ऑनलाइन",
            titleEn = "Registry Online",
            subtitleHi = "भूमि जानकारी, MVR व ई-निबंधन",
            subtitleEn = "Bhumi Jankari, MVR & e-Nibandhan",
            url = "https://bhumijankari.bihar.gov.in/",
            accentColor = RegistryCrimson,
            isPrimaryFive = true,
            stepsHi = listOf(
                "भूमि जानकारी (e-Nibandhan) पोर्टल पर 'View MVR' से अपने क्षेत्र का सरकारी सर्किल रेट जानें।",
                "मॉडल डीड (Model Deed) डाउनलोड करें और ई-चालान द्वारा स्टाम्प व निबंधन शुल्क जमा करें।",
                "निबंधन कार्यालय (SRO) में अपॉइंटमेंट स्लॉट बुक करें और मूल दस्तावेज साथ ले जाएं।"
            ),
            stepsEn = listOf(
                "Check the official Minimum Value Register (MVR / Circle Rate) on Bhumi Jankari.",
                "Download the Model Deed and verify applicable Stamp Duty & Registration Fees.",
                "Book an e-Nibandhan appointment slot at your Sub-Registrar Office (SRO)."
            ),
            requiredInfoHi = listOf("निबंधन कार्यालय (SRO) व अंचल", "जमीन की श्रेणी (आवासीय/व्यावसायिक/कृषि)", "पैन कार्ड व आधार कार्ड", "2 गवाहों के पहचान पत्र"),
            requiredInfoEn = listOf("Sub-Registrar Office (SRO)", "Land Category (Residential/Commercial/Agri)", "PAN & Aadhaar Card", "2 Witnesses with ID Proof")
        ),
        PortalService(
            id = "plot_buy_sell",
            kind = ServiceKind.PLOT_BUY_SELL,
            titleHi = "प्लॉट / घर खरीदें-बेचें",
            titleEn = "Buy & Sell Plot",
            subtitleHi = "जांच सूची, बजट व डील कार्ड बनाएं",
            subtitleEn = "Buyer checklist, budget & deal card",
            url = "https://rera.bihar.gov.in/",
            accentColor = PropertyAmber,
            isPrimaryFive = true,
            stepsHi = listOf(
                "खरीदने से पहले पंजी-II और अपना खाता में विक्रेता का नाम व जमाबंदी अवश्य सत्यापित करें।",
                "RERA Bihar पर प्रोजेक्ट या प्लॉटिंग एजेंसी की वैधता जांचें।",
                "स्टाम्प ड्यूटी और EMI कैलकुलेटर से कुल खर्च का सटीक अनुमान लगाएं।"
            ),
            stepsEn = listOf(
                "Always verify the seller's Jamabandi in Register-II and Khatiyan before paying token money.",
                "Verify builder or plotting project registration on RERA Bihar.",
                "Estimate total cost including stamp duty, registration, and EMI before finalizing."
            ),
            requiredInfoHi = listOf("सत्यापित जमाबंदी व खतियान", "RERA पंजीकरण संख्या (यदि प्रोजेक्ट हो)", "रास्ता व सीमांकन की भौतिक जांच"),
            requiredInfoEn = listOf("Verified Jamabandi & Khatiyan", "RERA Reg. No. (for projects)", "Physical Road & Boundary Check")
        ),
        PortalService(
            id = "bhu_lagan",
            kind = ServiceKind.BHU_LAGAN,
            titleHi = "भू-लगान भुगतान",
            titleEn = "Pay Bhu-Lagan",
            subtitleHi = "ऑनलाइन जमीन की रसीद काटें",
            subtitleEn = "Online land revenue tax receipt",
            url = "https://www.bhulagan.bihar.gov.in/",
            accentColor = BiharEmeraldHex,
            stepsHi = listOf(
                "'ऑनलाइन भुगतान करें' चुनें और जिला, अंचल, हल्का व मौजा भरें।",
                "भाग वर्तमान व पृष्ठ संख्या से अपनी जमाबंदी खोजें और बकाया लगान देखें।",
                "ऑनलाइन भुगतान कर डिजिटल रसीद PDF डाउनलोड करें।"
            ),
            stepsEn = listOf(
                "Choose 'Online Payment' and select District, Anchal, Halka, and Mauza.",
                "Find your Jamabandi using Bhag Vartaman & Prishth Sankhya to view dues.",
                "Complete online payment and download your digital revenue receipt."
            ),
            requiredInfoHi = listOf("जमाबंदी संख्या / भाग-पृष्ठ संख्या", "मोबाइल नंबर"),
            requiredInfoEn = listOf("Jamabandi / Bhag-Prishth No.", "Mobile Number")
        ),
        PortalService(
            id = "bhu_naksha",
            kind = ServiceKind.BHU_NAKSHA,
            titleHi = "भू-नक्शा बिहार",
            titleEn = "Bhu-Naksha Map",
            subtitleHi = "खेसरा का डिजिटल मानचित्र देखें",
            subtitleEn = "Digital cadastral plot map",
            url = "https://bhunaksha.bihar.gov.in/",
            accentColor = PanjiBlue,
            stepsHi = listOf(
                "बाईं ओर के पैनल में जिला, अनुमंडल, अंचल व मौजा चुनें।",
                "मानचित्र पर अपना खेसरा (प्लॉट) नंबर खोजें और उस पर टैप करें।",
                "प्लॉट की सीमा और आस-पास के खेसरा का विवरण देखें।"
            ),
            stepsEn = listOf(
                "Select District, Sub-Division, Circle, and Mauza from the left panel.",
                "Search or tap your Khesra (Plot) number directly on the cadastral map.",
                "Inspect plot boundaries, dimensions, and neighbouring plots."
            ),
            requiredInfoHi = listOf("जिला, अंचल, मौजा", "खेसरा (प्लॉट) संख्या"),
            requiredInfoEn = listOf("District, Circle & Mauza", "Khesra (Plot) Number")
        ),
        PortalService(
            id = "parimarjan",
            kind = ServiceKind.PARIMARJAN,
            titleHi = "परिमार्जन प्लस",
            titleEn = "Parimarjan Plus",
            subtitleHi = "जमाबंदी में नाम/खाता त्रुटि सुधार",
            subtitleEn = "Fix errors in Jamabandi records",
            url = "https://parimarjan.bihar.gov.in/",
            accentColor = MutationTeal,
            stepsHi = listOf(
                "बिहार भूमि लॉगिन के बाद परिमार्जन प्लस विकल्प चुनें।",
                "डिजिटाइज्ड जमाबंदी में सुधार या छूटी हुई जमाबंदी को ऑनलाइन करने का आवेदन चुनें।",
                "स्व-अभिप्रमाणित दस्तावेज PDF अपलोड करें और आवेदन संख्या नोट करें।"
            ),
            stepsEn = listOf(
                "Open Parimarjan Plus after signing in via Bihar Bhumi Citizen Login.",
                "Select rectification of digitized Jamabandi or entry of omitted Jamabandi.",
                "Upload self-attested supporting PDF documents and track your application ID."
            ),
            requiredInfoHi = listOf("ऑनलाइन जमाबंदी प्रति", "खतियान / केवाला व पुरानी रसीद", "स्व-घोषणा पत्र"),
            requiredInfoEn = listOf("Digitized Jamabandi Copy", "Khatiyan / Sale Deed & Old Receipt", "Self-Declaration Form")
        ),
        PortalService(
            id = "lpc_online",
            kind = ServiceKind.LPC_ONLINE,
            titleHi = "ऑनलाइन एल.पी.सी.",
            titleEn = "Online LPC",
            subtitleHi = "भू-स्वामित्व प्रमाण पत्र आवेदन",
            subtitleEn = "Land Possession Certificate",
            url = "https://biharbhumi.bihar.gov.in/Biharbhumi/UserLogin",
            accentColor = PropertyAmber,
            stepsHi = listOf(
                "पहले सुनिश्चित करें कि आपकी जमीन का अद्यतन लगान रसीद कटा हुआ है।",
                "नागरिक लॉगिन कर 'ऑनलाइन एल.पी.सी. आवेदन करें' पर क्लिक करें।",
                "जमाबंदी चुनें, स्व-घोषणा पत्र व रसीद अपलोड कर सबमिट करें।"
            ),
            stepsEn = listOf(
                "Ensure your latest land revenue (Lagan) receipt has been paid.",
                "Sign in on Bihar Bhumi and choose 'Apply Online LPC'.",
                "Select your Jamabandi, upload affidavit & receipt, and submit."
            ),
            requiredInfoHi = listOf("अद्यतन लगान रसीद", "स्व-घोषणा शपथ पत्र"),
            requiredInfoEn = listOf("Latest Lagan Receipt", "Self-Declaration Affidavit")
        ),
        PortalService(
            id = "rera_bihar",
            kind = ServiceKind.RERA_BIHAR,
            titleHi = "रेरा बिहार जांच",
            titleEn = "RERA Bihar",
            subtitleHi = "रजिस्टर्ड बिल्डर व प्रोजेक्ट सत्यापन",
            subtitleEn = "Verify registered real-estate projects",
            url = "https://rera.bihar.gov.in/",
            accentColor = RegistryCrimson,
            stepsHi = listOf(
                "RERA Bihar पोर्टल पर 'Registered Projects' सेक्शन खोलें।",
                "बिल्डर का नाम, प्रोजेक्ट नाम या RERA रजिस्ट्रेशन नंबर से खोजें।",
                "प्रोजेक्ट की वैधता तिथि, स्वीकृत नक्शा और कानूनी स्थिति की पुष्टि करें।"
            ),
            stepsEn = listOf(
                "Open 'Registered Projects' on the official RERA Bihar website.",
                "Search by promoter name, project name, or RERA registration ID.",
                "Verify approval validity, sanctioned plan, and compliance history."
            ),
            requiredInfoHi = listOf("प्रोजेक्ट / बिल्डर का नाम", "RERA पंजीकरण संख्या"),
            requiredInfoEn = listOf("Project / Promoter Name", "RERA Registration Number")
        )
    )

    val primaryFiveServices: List<PortalService> = portalServices.filter { it.isPrimaryFive }
    val additionalServices: List<PortalService> = portalServices.filterNot { it.isPrimaryFive }

    fun getPortalById(id: String): PortalService =
        portalServices.firstOrNull { it.id == id } ?: portalServices.first()

    // All 38 official districts of Bihar with Division & commonly used local Laggi (in Haath)
    val biharDistricts: List<BiharDistrict> = listOf(
        // Patna Division
        BiharDistrict("patna", "पटना", "Patna", "पटना प्रमंडल", "Patna Division", 5.5),
        BiharDistrict("nalanda", "नालंदा", "Nalanda", "पटना प्रमंडल", "Patna Division", 5.5),
        BiharDistrict("bhojpur", "भोजपुर", "Bhojpur", "पटना प्रमंडल", "Patna Division", 5.5),
        BiharDistrict("buxar", "बक्सर", "Buxar", "पटना प्रमंडल", "Patna Division", 5.5),
        BiharDistrict("rohtas", "रोहतास", "Rohtas", "पटना प्रमंडल", "Patna Division", 5.5),
        BiharDistrict("kaimur", "कैमूर (भभुआ)", "Kaimur (Bhabua)", "पटना प्रमंडल", "Patna Division", 5.5),
        // Magadh Division
        BiharDistrict("gaya", "गया", "Gaya", "मगध प्रमंडल", "Magadh Division", 5.5),
        BiharDistrict("nawada", "नवादा", "Nawada", "मगध प्रमंडल", "Magadh Division", 5.5),
        BiharDistrict("aurangabad", "औरंगाबाद", "Aurangabad", "मगध प्रमंडल", "Magadh Division", 5.5),
        BiharDistrict("jehanabad", "जहानाबाद", "Jehanabad", "मगध प्रमंडल", "Magadh Division", 5.5),
        BiharDistrict("arwal", "अरवल", "Arwal", "मगध प्रमंडल", "Magadh Division", 5.5),
        // Tirhut Division
        BiharDistrict("muzaffarpur", "मुजफ्फरपुर", "Muzaffarpur", "तिरहुत प्रमंडल", "Tirhut Division", 6.5),
        BiharDistrict("vaishali", "वैशाली", "Vaishali", "तिरहुत प्रमंडल", "Tirhut Division", 6.5),
        BiharDistrict("sitamarhi", "सीतामढ़ी", "Sitamarhi", "तिरहुत प्रमंडल", "Tirhut Division", 6.5),
        BiharDistrict("sheohar", "शिवहर", "Sheohar", "तिरहुत प्रमंडल", "Tirhut Division", 6.5),
        BiharDistrict("east_champaran", "पूर्वी चंपारण", "East Champaran", "तिरहुत प्रमंडल", "Tirhut Division", 6.5),
        BiharDistrict("west_champaran", "पश्चिम चंपारण", "West Champaran", "तिरहुत प्रमंडल", "Tirhut Division", 6.5),
        // Saran Division
        BiharDistrict("saran", "सारण (छपरा)", "Saran (Chhapra)", "सारण प्रमंडल", "Saran Division", 6.0),
        BiharDistrict("siwan", "सीवान", "Siwan", "सारण प्रमंडल", "Saran Division", 6.0),
        BiharDistrict("gopalganj", "गोपालगंज", "Gopalganj", "सारण प्रमंडल", "Saran Division", 6.0),
        // Darbhanga Division
        BiharDistrict("darbhanga", "दरभंगा", "Darbhanga", "दरभंगा प्रमंडल", "Darbhanga Division", 6.5),
        BiharDistrict("madhubani", "मधुबनी", "Madhubani", "दरभंगा प्रमंडल", "Darbhanga Division", 6.5),
        BiharDistrict("samastipur", "समस्तीपुर", "Samastipur", "दरभंगा प्रमंडल", "Darbhanga Division", 6.5),
        // Kosi Division
        BiharDistrict("saharsa", "सहरसा", "Saharsa", "कोसी प्रमंडल", "Kosi Division", 6.5),
        BiharDistrict("madhepura", "मधेपुरा", "Madhepura", "कोसी प्रमंडल", "Kosi Division", 6.5),
        BiharDistrict("supaul", "सुपौल", "Supaul", "कोसी प्रमंडल", "Kosi Division", 6.5),
        // Purnia Division
        BiharDistrict("purnia", "पूर्णिया", "Purnia", "पूर्णिया प्रमंडल", "Purnia Division", 5.5),
        BiharDistrict("katihar", "कटिहार", "Katihar", "पूर्णिया प्रमंडल", "Purnia Division", 5.5),
        BiharDistrict("araria", "अररिया", "Araria", "पूर्णिया प्रमंडल", "Purnia Division", 5.5),
        BiharDistrict("kishanganj", "किशनगंज", "Kishanganj", "पूर्णिया प्रमंडल", "Purnia Division", 5.5),
        // Bhagalpur Division
        BiharDistrict("bhagalpur", "भागलपुर", "Bhagalpur", "भागलपुर प्रमंडल", "Bhagalpur Division", 5.5),
        BiharDistrict("banka", "बांका", "Banka", "भागलपुर प्रमंडल", "Bhagalpur Division", 5.5),
        // Munger Division
        BiharDistrict("munger", "मुंगेर", "Munger", "मुंगेर प्रमंडल", "Munger Division", 5.5),
        BiharDistrict("begusarai", "बेगूसराय", "Begusarai", "मुंगेर प्रमंडल", "Munger Division", 6.0),
        BiharDistrict("khagaria", "खगड़िया", "Khagaria", "मुंगेर प्रमंडल", "Munger Division", 6.0),
        BiharDistrict("jamui", "जमुई", "Jamui", "मुंगेर प्रमंडल", "Munger Division", 5.5),
        BiharDistrict("lakhisarai", "लखीसराय", "Lakhisarai", "मुंगेर प्रमंडल", "Munger Division", 5.5),
        BiharDistrict("sheikhpura", "शेखपुरा", "Sheikhpura", "मुंगेर प्रमंडल", "Munger Division", 5.5)
    )

    val safeBuyChecklist: List<ChecklistItem> = listOf(
        ChecklistItem(
            id = "buy_1",
            titleHi = "पंजी-II (जमाबंदी) में विक्रेता का नाम जांचें",
            titleEn = "Verify Seller's Name in Register-II (Jamabandi)",
            detailHi = "सुनिश्चित करें कि जमीन विक्रेता के अपने नाम से जमाबंदी कायम है और रकबा सही है।",
            detailEn = "Confirm active Jamabandi stands in the seller's own name with matching area.",
            linkedPortalId = "panji_2"
        ),
        ChecklistItem(
            id = "buy_2",
            titleHi = "अपना खाता (खतियान) व खाता-खेसरा मिलान करें",
            titleEn = "Match Khatiyan, Khata & Khesra Numbers",
            detailHi = "पुराने खतियान व चेन डीड (पिछले 12-30 वर्षों के केवाला) से स्वामित्व की कड़ी जांचें।",
            detailEn = "Trace ownership chain via Khatiyan and previous registered sale deeds.",
            linkedPortalId = "apna_khata"
        ),
        ChecklistItem(
            id = "buy_3",
            titleHi = "अद्यतन भू-लगान रसीद और नॉन-एन्कम्ब्रेंस (EC) जांचें",
            titleEn = "Check Updated Lagan Receipt & Encumbrance (EC)",
            detailHi = "जांचें कि जमीन पर कोई बैंक लोन, कोर्ट केस या सरकारी बकाया तो नहीं है।",
            detailEn = "Ensure zero bank mortgage, legal dispute, or unpaid revenue dues.",
            linkedPortalId = "bhu_lagan"
        ),
        ChecklistItem(
            id = "buy_4",
            titleHi = "भू-नक्शा और मौके पर रास्ता/सीमांकन सत्यापित करें",
            titleEn = "Verify Bhu-Naksha, Road Width & Boundaries",
            detailHi = "डिजिटल नक्शे से प्लॉट की चौहद्दी (उत्तर-दक्षिण-पूर्व-पश्चिम) व पहुंच मार्ग मिलाएं।",
            detailEn = "Cross-check all four boundaries (Chauhaddi) and legal approach road on-site.",
            linkedPortalId = "bhu_naksha"
        ),
        ChecklistItem(
            id = "buy_5",
            titleHi = "सर्किल रेट (MVR) और RERA पंजीकरण जांचें",
            titleEn = "Verify Circle Rate (MVR) & RERA Approval",
            detailHi = "भूमि जानकारी पर सरकारी MVR दर देखें और प्लॉटिंग/फ्लैट प्रोजेक्ट हेतु RERA नंबर जांचें।",
            detailEn = "Check official MVR rate on Bhumi Jankari and verify RERA ID for projects.",
            linkedPortalId = "rera_bihar"
        ),
        ChecklistItem(
            id = "buy_6",
            titleHi = "रजिस्ट्री के तुरंत बाद ऑनलाइन दाखिल-खारिज कराएं",
            titleEn = "Apply for Online Dakhil-Kharij Immediately",
            detailHi = "केवाला निबंधन के बाद बिहार भूमि पोर्टल पर नामांतरण आवेदन कर नई जमाबंदी बनवाएं।",
            detailEn = "Submit mutation right after registration to transfer Jamabandi to your name.",
            linkedPortalId = "dakhil_kharij"
        )
    )

    val mutationDocsChecklist: List<ChecklistItem> = listOf(
        ChecklistItem(
            id = "mut_1",
            titleHi = "निबंधित केवाला (Registered Sale Deed)",
            titleEn = "Registered Sale Deed (Kewala)",
            detailHi = "संपूर्ण पृष्ठों की स्पष्ट स्कैन की हुई PDF प्रति।",
            detailEn = "Clear scanned PDF of all pages of the registered deed."
        ),
        ChecklistItem(
            id = "mut_2",
            titleHi = "विक्रेता की जमाबंदी प्रति व अद्यतन लगान रसीद",
            titleEn = "Seller's Jamabandi & Latest Revenue Receipt",
            detailHi = "जिस जमाबंदी से जमीन खरीदी गई है, उसकी अद्यतन प्रति आवश्यक है।",
            detailEn = "Updated Jamabandi extract and latest paid Lagan receipt of the seller."
        ),
        ChecklistItem(
            id = "mut_3",
            titleHi = "क्रेता एवं विक्रेता का पहचान पत्र (आधार / पैन)",
            titleEn = "Buyer & Seller Identity Proof (Aadhaar / PAN)",
            detailHi = "दोनों पक्षों के स्व-अभिप्रमाणित पहचान पत्र।",
            detailEn = "Self-attested identity proofs of both buyer and seller."
        ),
        ChecklistItem(
            id = "mut_4",
            titleHi = "शपथ पत्र / स्व-घोषणा पत्र एवं वंशावली (यदि लागू हो)",
            titleEn = "Affidavit / Self-Declaration & Genealogy (if applicable)",
            detailHi = "पैतृक या बंटवारा दाखिल-खारिज के मामले में सरपंच/अंचल से प्रमाणित वंशावली।",
            detailEn = "Certified Vanshavali required for ancestral or partition mutation cases."
        )
    )

    val glossaryItems: List<GlossaryItem> = listOf(
        GlossaryItem(
            termHi = "पंजी-II (जमाबंदी)",
            termEn = "Panji-II (Jamabandi)",
            meaningHi = "अंचल कार्यालय का मुख्य रजिस्टर जिसमें वर्तमान भू-स्वामी (रैयत), रकबा, खाता-खेसरा और लगान का विवरण दर्ज होता है।",
            meaningEn = "The primary circle-office register recording the current landowner (Raiyat), land area, Khata-Khesra, and revenue."
        ),
        GlossaryItem(
            termHi = "खतियान (अपना खाता)",
            termEn = "Khatiyan (Apna Khata)",
            meaningHi = "भूमि सर्वेक्षण के समय तैयार किया गया अधिकार अभिलेख (Record of Rights), जिसमें मूल रैयत और प्लॉट का पूरा इतिहास रहता है।",
            meaningEn = "The Record of Rights prepared during land survey detailing the original tenant and plot lineage."
        ),
        GlossaryItem(
            termHi = "दाखिल-खारिज (नामांतरण)",
            termEn = "Dakhil-Kharij (Mutation)",
            meaningHi = "जमीन खरीदने, दान या उत्तराधिकार के बाद सरकारी राजस्व रिकॉर्ड (जमाबंदी) में पुराने मालिक का नाम हटाकर नए मालिक का नाम दर्ज करने की प्रक्रिया।",
            meaningEn = "Process of updating land revenue records to remove the previous owner's name and enter the new owner."
        ),
        GlossaryItem(
            termHi = "खेसरा संख्या (प्लॉट नंबर)",
            termEn = "Khesra Number (Plot No.)",
            meaningHi = "किसी मौजा (गांव) के नक्शे में प्रत्येक भूमि के टुकड़े को दिया गया विशिष्ट पहचान नंबर।",
            meaningEn = "Unique parcel identification number assigned to each piece of land on a village cadastral map."
        ),
        GlossaryItem(
            termHi = "खाता संख्या",
            termEn = "Khata Number",
            meaningHi = "एक ही रैयत या परिवार के पास किसी मौजा में मौजूद सभी खेसरों का समूह नंबर।",
            meaningEn = "Account number grouping all Khesra parcels owned by a landowner/family within a Mauza."
        ),
        GlossaryItem(
            termHi = "लग्गी (Laggi)",
            termEn = "Laggi (Measurement Pole)",
            meaningHi = "बिहार में धुर, कट्ठा और बीघा मापने का पारंपरिक मानक (हाथ में)। जैसे पटना में 5.5 हाथ तथा मुजफ्फरपुर-दरभंगा में 6.5 हाथ की लग्गी प्रचलित है।",
            meaningEn = "Traditional pole length (in Haath; 1 Haath = 1.5 ft) used across Bihar to determine Dhur, Kattha, and Bigha sizes."
        ),
        GlossaryItem(
            termHi = "केवाला (Sale Deed)",
            termEn = "Kewala (Sale Deed)",
            meaningHi = "निबंधन कार्यालय में स्टाम्प ड्यूटी चुकाकर पंजीकृत किया गया जमीन खरीद-बिक्री का कानूनी दस्तावेज।",
            meaningEn = "Legally registered sale deed executed at the Sub-Registrar Office upon paying stamp duty."
        ),
        GlossaryItem(
            termHi = "परिमार्जन (Parimarjan)",
            termEn = "Parimarjan",
            meaningHi = "ऑनलाइन जमाबंदी में नाम, खाता, खेसरा या रकबा की त्रुटियों को सुधारने हेतु बिहार सरकार का डिजिटल पोर्टल।",
            meaningEn = "Bihar's online facility for rectifying mistakes in digitized Jamabandi names, Khata, Khesra, or area."
        ),
        GlossaryItem(
            termHi = "एम.वी.आर. (MVR / सर्किल रेट)",
            termEn = "MVR (Minimum Value Register)",
            meaningHi = "सरकार द्वारा तय किसी क्षेत्र की जमीन का न्यूनतम सरकारी मूल्यांकन दर, जिसके आधार पर स्टाम्प ड्यूटी तय होती है।",
            meaningEn = "Government-notified minimum land valuation rate per locality used to compute stamp duty."
        ),
        GlossaryItem(
            termHi = "एल.पी.सी. (LPC)",
            termEn = "LPC (Land Possession Certificate)",
            meaningHi = "अंचलाधिकारी द्वारा जारी भू-स्वामित्व प्रमाण पत्र, जो किसान क्रेडिट कार्ड (KCC) या बैंक ऋण के लिए उपयोगी होता है।",
            meaningEn = "Land Possession Certificate issued by the Circle Officer, commonly needed for agri-loans and KCC."
        )
    )

    val laggiOptionsHaath: List<Double> = listOf(4.0, 4.5, 5.0, 5.5, 6.0, 6.5, 7.0, 7.5, 8.0, 8.5)
}

private val BiharEmeraldHex = Color(0xFF137A2A)
