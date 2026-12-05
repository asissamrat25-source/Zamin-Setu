package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRoleType(val labelHi: String, val labelEn: String) {
    BUYER("खरीदार (Buyer)", "Buyer"),
    SELLER("विक्रेता / ज़मीन मालिक", "Seller / Landowner"),
    DEALER("प्रॉपर्टी डीलर", "Property Dealer"),
    BOTH("खरीदार व विक्रेता दोनों", "Both Buyer & Seller");

    companion object {
        fun fromRaw(raw: String): UserRoleType =
            entries.firstOrNull { it.name == raw } ?: BOTH
    }
}

enum class ListingStatus(val labelHi: String, val labelEn: String) {
    PENDING("जाँच जारी", "Pending Review"),
    VERIFIED("सत्यापित", "Verified"),
    REJECTED("अस्वीकृत", "Rejected"),
    SOLD("बिक चुकी", "Sold");

    companion object {
        fun fromRaw(raw: String): ListingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class LeadStatus(val labelHi: String, val labelEn: String) {
    NEW("नई पूछताछ", "New"),
    CONTACTED("संपर्क किया गया", "Contacted"),
    CLOSED("पूर्ण", "Closed");

    companion object {
        fun fromRaw(raw: String): LeadStatus =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val district: String = "पटना",
    val userRole: String = UserRoleType.BOTH.name,
    val address: String = "",
    val about: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedProperty(
    val propertyId: String = "",
    val propertyTitle: String = "",
    val district: String = "",
    val priceText: String = "",
    val areaText: String = "",
    @ServerTimestamp val savedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PropertyListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val title: String = "",
    val propertyType: String = "आवासीय प्लॉट",
    val facing: String = "",
    val district: String = "पटना",
    val subdivision: String = "",
    val block: String = "",
    val mauja: String = "",
    val khata: String = "",
    val khesra: String = "",
    val areaText: String = "",
    val priceText: String = "",
    val priceNumeric: Long = 0L,
    val negotiable: Boolean = false,
    val roadDistance: String = "",
    val roadType: String = "",
    val roadWidth: String = "",
    val pathAccess: String = "",
    val landmark: String = "",
    val amenities: List<String> = emptyList(),
    val boundaryNorth: String = "",
    val boundarySouth: String = "",
    val boundaryEast: String = "",
    val boundaryWest: String = "",
    val notes: String = "",
    val mapLink: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val status: String = ListingStatus.PENDING.name,
    val rejectReason: String = "",
    val verifiedChecksCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BuyerLead(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val sellerId: String = "",
    val propertyId: String = "",
    val propertyTitle: String = "",
    val buyerName: String = "",
    val buyerPhone: String = "",
    val message: String = "",
    val status: String = LeadStatus.NEW.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object MarketplaceConstants {
    const val BOOTSTRAPPED_ADMIN_EMAIL = "asissamrat25@gmail.com"

    val propertyTypes = listOf(
        "आवासीय प्लॉट",
        "कृषि भूमि",
        "व्यावसायिक प्लॉट",
        "औद्योगिक भूमि",
        "मकान / फ्लैट"
    )

    val facingOptions = listOf(
        "पूरब मुखी",
        "पश्चिम मुखी",
        "उत्तर मुखी",
        "दक्षिण मुखी"
    )

    val roadTypes = listOf(
        "पक्की सड़क (कंक्रीट/पीच)",
        "मोरम / खड़ंजा",
        "कच्चा रास्ता",
        "सड़क नहीं है"
    )

    val pathAccessOptions = listOf(
        "पक्का रास्ता है (सरकारी/अपना)",
        "कच्चा रास्ता है",
        "पड़ोसी की ज़मीन से (सहमति है)",
        "रास्ता अभी नहीं है"
    )

    val amenityOptions = listOf(
        "बिजली कनेक्शन",
        "पानी / बोरिंग",
        "नाली / ड्रेनेज",
        "चारदीवारी",
        "बाढ़ का असर नहीं",
        "स्कूल/बाज़ार पास",
        "कॉर्नर प्लॉट"
    )

    val verificationStepsHi = listOf(
        "जमाबंदी / पंजी-II सरकारी पोर्टल से मिलाई",
        "ताज़ा लगान रसीद सही है",
        "रिकॉर्ड में नाम = विक्रेता का नाम",
        "विक्रेता का ID प्रमाण सही है",
        "लोकेशन / नक्शा मेल खाता है",
        "विक्रेता से फोन पर पुष्टि हुई"
    )

    val verificationStepsEn = listOf(
        "Matched Jamabandi / Panji-II on Bihar Bhumi",
        "Latest Lagan revenue receipt verified",
        "Seller name matches land record",
        "Seller ID proof verified",
        "Location / Google Map matches plot",
        "Phone verification completed with seller"
    )

    val districtBlocksMap: Map<String, Map<String, List<String>>> = mapOf(
        "पटना" to mapOf(
            "पटना सदर" to listOf("पटना सदर", "फुलवारी शरीफ", "सम्पतचक", "धनरुआ", "मसौढ़ी", "पुनपुन"),
            "दानापुर" to listOf("दानापुर (सगुना/खगौल)", "मनेर", "बिहटा", "नौबतपुर", "बिक्रम", "दुल्हिन बाजार"),
            "बाढ़" to listOf("बाढ़", "बख्तियारपुर", "मोकामा", "पंडारक", "अथमलगोला"),
            "पटना सिटी" to listOf("पटना सिटी", "फतुहा", "खुसरूपुर", "दनियावां")
        ),
        "नालंदा" to mapOf(
            "राजगीर" to listOf("राजगीर", "सिलाव", "बेन", "गिरियक"),
            "बिहारशरीफ" to listOf("बिहारशरीफ", "रहुई", "नूरसराय", "हरनौत", "चंडी"),
            "हिलसा" to listOf("हिलसा", "इस्लामपुर", "एकंगरसराय", "परबलपुर")
        ),
        "भोजपुर" to mapOf(
            "आरा सदर" to listOf("आरा सदर", "संदेश", "कोईलवर", "बड़हरा", "उदवंतनगर"),
            "जगदीशपुर" to listOf("जगदीशपुर", "बिहिया", "शाहपुर"),
            "पीरो" to listOf("पीरो", "चरपोखरी", "तरारी", "सहार")
        ),
        "गया" to mapOf(
            "गया सदर" to listOf("गया टाउन", "बोधगया", "मानपुर", "वजीरगंज", "बेलागंज", "टिकारी"),
            "शेरघाटी" to listOf("शेरघाटी", "डोभी", "बाराचट्टी", "मोहनपुर", "आमस")
        ),
        "मुजफ्फरपुर" to mapOf(
            "मुजफ्फरपुर पूर्वी" to listOf("मुशहरी", "बोचहां", "मीनापुर", "गायघाट", "सकरा"),
            "मुजफ्फरपुर पश्चिमी" to listOf("कांटी", "मड़वन", "मोतीपुर", "कुढ़नी", "सरैया")
        ),
        "दरभंगा" to mapOf(
            "दरभंगा सदर" to listOf("दरभंगा सदर", "बहादुरपुर", "हायाघाट", "केवटी", "सिंहवाड़ा"),
            "बेनीपुर" to listOf("बेनीपुर", "अलीनगर", "बहेड़ी"),
            "बिरौल" to listOf("बिरौल", "घनश्यामपुर", "कुशेश्वरस्थान")
        ),
        "वैशाली" to mapOf(
            "हाजीपुर" to listOf("हाजीपुर", "लालगंज", "भगवानपुर", "बिदुपुर", "राघोपुर"),
            "महनार" to listOf("महनार", "सहदेई बुजुर्ग", "देसरी"),
            "महुआ" to listOf("महुआ", "जंदाहा", "गोरौल", "राजापाकर")
        ),
        "भागलपुर" to mapOf(
            "भागलपुर सदर" to listOf("जगदीशपुर", "नाथनगर", "सबौर", "सुल्तानगंज"),
            "कहलगांव" to listOf("कहलगांव", "पीरपैंती", "सन्हौला"),
            "नवगछिया" to listOf("नवगछिया", "बिहपुर", "गोपालपुर", "खरीक")
        ),
        "पूर्णिया" to mapOf(
            "पूर्णिया सदर" to listOf("पूर्णिया पूर्व", "कसबा", "जलालगढ़", "के. नगर"),
            "बनमनखी" to listOf("बनमनखी"),
            "धमदाहा" to listOf("धमदाहा", "भवानीपुर", "रुपौली")
        ),
        "बेगूसराय" to mapOf(
            "बेगूसराय सदर" to listOf("बेगूसराय", "बरौनी", "मटिहानी", "वीरपुर"),
            "तेघड़ा" to listOf("तेघड़ा", "बछवाड़ा", "भगवानपुर"),
            "बलिया" to listOf("बलिया", "साहेबपुर कमाल", "डंडारी")
        )
    )

    fun subdivisionsFor(districtHi: String): List<String> {
        val map = districtBlocksMap[districtHi]
        return if (map != null) map.keys.toList() else listOf("$districtHi सदर")
    }

    fun blocksFor(districtHi: String, subdivision: String): List<String> {
        val map = districtBlocksMap[districtHi]
        return map?.get(subdivision) ?: listOf("$districtHi सदर", "$districtHi प्रखंड")
    }
}
