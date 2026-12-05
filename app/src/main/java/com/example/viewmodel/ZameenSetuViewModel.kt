package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.BiharDistrict
import com.example.data.BiharLandData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow

enum class LandUnit(val labelHi: String, val labelEn: String) {
    KATTHA("कट्ठा", "Kattha"),
    DISMIL("डिसमिल", "Dismil"),
    BIGHA("बीघा", "Bigha"),
    DHUR("धुर", "Dhur"),
    SQ_FEET("वर्ग फुट", "Sq. Feet"),
    ACRE("एकड़", "Acre"),
    SQ_METER("वर्ग मीटर", "Sq. Meter"),
    SQ_GAJ("वर्ग गज", "Sq. Gaj"),
    HECTARE("हेक्टेयर", "Hectare")
}

enum class BuyerGender(val labelHi: String, val labelEn: String) {
    FEMALE("महिला क्रेता", "Female Buyer"),
    MALE("पुरुष क्रेता", "Male Buyer"),
    JOINT("संयुक्त (महिला+पुरुष)", "Joint Buyer")
}

enum class AreaZone(val labelHi: String, val labelEn: String) {
    URBAN("शहरी / नगर निकाय", "Urban / Municipal"),
    RURAL("ग्रामीण क्षेत्र", "Rural / Panchayat")
}

enum class DealIntent(val labelHi: String, val labelEn: String) {
    SELL("बेचना है (For Sale)", "For Sale"),
    BUY("खरीदना है (Wanted)", "Wanted to Buy")
}

enum class PropertyCategory(val labelHi: String, val labelEn: String) {
    RESIDENTIAL_PLOT("आवासीय प्लॉट", "Residential Plot"),
    HOUSE("मकान / घर", "House / Home"),
    AGRICULTURAL("कृषि भूमि / खेत", "Agricultural Land"),
    COMMERCIAL("व्यावसायिक प्लॉट", "Commercial Plot")
}

data class LandConversionResult(
    val sqFeet: Double,
    val dhur: Double,
    val kattha: Double,
    val bigha: Double,
    val dismil: Double,
    val acre: Double,
    val hectare: Double,
    val sqMeter: Double,
    val sqGaj: Double
)

data class StampDutyResult(
    val propertyValue: Double,
    val stampDutyRatePercent: Double,
    val stampDutyAmount: Double,
    val municipalSurchargePercent: Double,
    val municipalSurchargeAmount: Double,
    val registrationFeePercent: Double,
    val registrationFeeAmount: Double,
    val totalRegistryCost: Double,
    val grandTotalWithLand: Double
)

data class EmiResult(
    val loanAmount: Double,
    val monthlyEmi: Double,
    val totalInterest: Double,
    val totalPayable: Double
)

data class DealCardDraft(
    val intent: DealIntent = DealIntent.SELL,
    val category: PropertyCategory = PropertyCategory.RESIDENTIAL_PLOT,
    val locality: String = "",
    val areaText: String = "",
    val areaUnit: LandUnit = LandUnit.KATTHA,
    val priceText: String = "",
    val roadWidthFeet: String = "20",
    val facing: String = "पूर्व / East",
    val contactName: String = "",
    val contactPhone: String = "",
    val note: String = ""
)

data class ZameenSetuUiState(
    val isHindi: Boolean = true,
    val selectedDistrict: BiharDistrict = BiharLandData.biharDistricts.first(),
    val showDisclaimerDialog: Boolean = false,
    // Land unit converter
    val unitInputText: String = "1",
    val selectedSourceUnit: LandUnit = LandUnit.KATTHA,
    val laggiHaath: Double = 5.5,
    // Stamp duty calculator
    val propertyValueText: String = "1500000",
    val buyerGender: BuyerGender = BuyerGender.FEMALE,
    val areaZone: AreaZone = AreaZone.URBAN,
    // EMI calculator
    val emiPropertyPriceText: String = "2000000",
    val emiDownPaymentText: String = "400000",
    val emiInterestRate: Float = 8.75f,
    val emiTenureYears: Int = 15,
    // Checklists
    val checkedItems: Set<String> = emptySet(),
    // Deal card builder
    val dealDraft: DealCardDraft = DealCardDraft()
) {
    val landConversion: LandConversionResult
        get() {
            val inputVal = unitInputText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val laggiFeet = laggiHaath * 1.5
            val sqFtPerDhur = laggiFeet * laggiFeet
            val sqFtPerKattha = sqFtPerDhur * 20.0
            val sqFtPerBigha = sqFtPerKattha * 20.0
            val sqFtPerDismil = 435.6
            val sqFtPerAcre = 43560.0
            val sqFtPerHectare = 107639.104
            val sqFtPerSqMeter = 10.7639104
            val sqFtPerSqGaj = 9.0

            val totalSqFt = when (selectedSourceUnit) {
                LandUnit.SQ_FEET -> inputVal
                LandUnit.DHUR -> inputVal * sqFtPerDhur
                LandUnit.KATTHA -> inputVal * sqFtPerKattha
                LandUnit.BIGHA -> inputVal * sqFtPerBigha
                LandUnit.DISMIL -> inputVal * sqFtPerDismil
                LandUnit.ACRE -> inputVal * sqFtPerAcre
                LandUnit.HECTARE -> inputVal * sqFtPerHectare
                LandUnit.SQ_METER -> inputVal * sqFtPerSqMeter
                LandUnit.SQ_GAJ -> inputVal * sqFtPerSqGaj
            }

            return LandConversionResult(
                sqFeet = totalSqFt,
                dhur = if (sqFtPerDhur > 0) totalSqFt / sqFtPerDhur else 0.0,
                kattha = if (sqFtPerKattha > 0) totalSqFt / sqFtPerKattha else 0.0,
                bigha = if (sqFtPerBigha > 0) totalSqFt / sqFtPerBigha else 0.0,
                dismil = totalSqFt / sqFtPerDismil,
                acre = totalSqFt / sqFtPerAcre,
                hectare = totalSqFt / sqFtPerHectare,
                sqMeter = totalSqFt / sqFtPerSqMeter,
                sqGaj = totalSqFt / sqFtPerSqGaj
            )
        }

    val stampDutyResult: StampDutyResult
        get() {
            val value = propertyValueText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val baseStampPercent = when (buyerGender) {
                BuyerGender.FEMALE -> 5.7
                BuyerGender.MALE -> 6.0
                BuyerGender.JOINT -> 6.0
            }
            val municipalPercent = if (areaZone == AreaZone.URBAN) 2.0 else 0.0
            val regPercent = 2.0

            val baseStamp = value * (baseStampPercent / 100.0)
            val municipal = value * (municipalPercent / 100.0)
            val regFee = value * (regPercent / 100.0)
            val totalCost = baseStamp + municipal + regFee

            return StampDutyResult(
                propertyValue = value,
                stampDutyRatePercent = baseStampPercent,
                stampDutyAmount = baseStamp,
                municipalSurchargePercent = municipalPercent,
                municipalSurchargeAmount = municipal,
                registrationFeePercent = regPercent,
                registrationFeeAmount = regFee,
                totalRegistryCost = totalCost,
                grandTotalWithLand = value + totalCost
            )
        }

    val emiResult: EmiResult
        get() {
            val price = emiPropertyPriceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val down = emiDownPaymentText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val principal = (price - down).coerceAtLeast(0.0)
            val months = (emiTenureYears.coerceAtLeast(1)) * 12
            val monthlyRate = (emiInterestRate.toDouble() / 12.0) / 100.0

            val emi = if (principal <= 0.0) {
                0.0
            } else if (monthlyRate <= 0.0) {
                principal / months
            } else {
                val factor = (1.0 + monthlyRate).pow(months)
                principal * monthlyRate * factor / (factor - 1.0)
            }
            val totalPayable = emi * months
            val totalInterest = (totalPayable - principal).coerceAtLeast(0.0)

            return EmiResult(
                loanAmount = principal,
                monthlyEmi = emi,
                totalInterest = totalInterest,
                totalPayable = totalPayable
            )
        }
}

class ZameenSetuViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(ZameenSetuUiState())
    val uiState: StateFlow<ZameenSetuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.isHindiFlow.collect { isHindi ->
                _uiState.update { it.copy(isHindi = isHindi) }
            }
        }
        viewModelScope.launch {
            prefs.selectedDistrictIdFlow.collect { districtId ->
                val district = BiharLandData.biharDistricts.firstOrNull { it.id == districtId }
                    ?: BiharLandData.biharDistricts.first()
                _uiState.update { it.copy(selectedDistrict = district) }
            }
        }
        viewModelScope.launch {
            prefs.laggiHaathFlow.collect { laggi ->
                _uiState.update { it.copy(laggiHaath = laggi) }
            }
        }
    }

    fun toggleLanguage() {
        val next = !_uiState.value.isHindi
        _uiState.update { it.copy(isHindi = next) }
        viewModelScope.launch { prefs.setHindi(next) }
    }

    fun selectDistrict(district: BiharDistrict) {
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                laggiHaath = district.commonLaggiHaath
            )
        }
        viewModelScope.launch {
            prefs.setSelectedDistrict(district.id, district.commonLaggiHaath)
        }
    }

    fun setShowDisclaimer(show: Boolean) {
        _uiState.update { it.copy(showDisclaimerDialog = show) }
    }

    fun updateUnitInput(text: String) {
        val cleaned = text.filter { it.isDigit() || it == '.' }
        if (cleaned.count { it == '.' } <= 1 && cleaned.length <= 12) {
            _uiState.update { it.copy(unitInputText = cleaned) }
        }
    }

    fun selectSourceUnit(unit: LandUnit) {
        _uiState.update { it.copy(selectedSourceUnit = unit) }
    }

    fun selectLaggiHaath(haath: Double) {
        _uiState.update { it.copy(laggiHaath = haath) }
        viewModelScope.launch { prefs.setLaggiHaath(haath) }
    }

    fun updatePropertyValue(text: String) {
        val cleaned = text.filter { it.isDigit() }
        if (cleaned.length <= 11) {
            _uiState.update { it.copy(propertyValueText = cleaned) }
        }
    }

    fun selectBuyerGender(gender: BuyerGender) {
        _uiState.update { it.copy(buyerGender = gender) }
    }

    fun selectAreaZone(zone: AreaZone) {
        _uiState.update { it.copy(areaZone = zone) }
    }

    fun updateEmiPrice(text: String) {
        val cleaned = text.filter { it.isDigit() }
        if (cleaned.length <= 11) {
            _uiState.update { it.copy(emiPropertyPriceText = cleaned) }
        }
    }

    fun updateEmiDownPayment(text: String) {
        val cleaned = text.filter { it.isDigit() }
        if (cleaned.length <= 11) {
            _uiState.update { it.copy(emiDownPaymentText = cleaned) }
        }
    }

    fun updateEmiInterestRate(rate: Float) {
        _uiState.update { it.copy(emiInterestRate = rate) }
    }

    fun updateEmiTenureYears(years: Int) {
        _uiState.update { it.copy(emiTenureYears = years.coerceIn(1, 30)) }
    }

    fun toggleChecklistItem(itemId: String) {
        _uiState.update { state ->
            val updated = if (itemId in state.checkedItems) {
                state.checkedItems - itemId
            } else {
                state.checkedItems + itemId
            }
            state.copy(checkedItems = updated)
        }
    }

    fun updateDealDraft(transform: (DealCardDraft) -> DealCardDraft) {
        _uiState.update { it.copy(dealDraft = transform(it.dealDraft)) }
    }

    fun buildShareableDealText(): String {
        val state = _uiState.value
        val draft = state.dealDraft
        val dist = state.selectedDistrict
        val hi = state.isHindi
        val districtLabel = if (hi) dist.nameHi else dist.nameEn
        val intentLabel = if (hi) draft.intent.labelHi else draft.intent.labelEn
        val catLabel = if (hi) draft.category.labelHi else draft.category.labelEn
        val unitLabel = if (hi) draft.areaUnit.labelHi else draft.areaUnit.labelEn
        val locality = draft.locality.ifBlank { if (hi) "मुख्य क्षेत्र" else "Prime Area" }
        val area = draft.areaText.ifBlank { "--" }
        val price = draft.priceText.ifBlank { if (hi) "कॉल पर चर्चा" else "Price on request" }

        return buildString {
            appendLine(if (hi) "🏡 बिहार जमीन सेतु — प्रॉपर्टी विवरण" else "🏡 Bihar Zameen Setu — Property Card")
            appendLine("━━━━━━━━━━━━━━━━━━")
            appendLine(if (hi) "📌 श्रेणी: $intentLabel • $catLabel" else "📌 Type: $intentLabel • $catLabel")
            appendLine(if (hi) "📍 जिला / स्थान: $districtLabel, $locality" else "📍 District / Locality: $districtLabel, $locality")
            appendLine(if (hi) "📐 क्षेत्रफल: $area $unitLabel (लग्गी: ${state.laggiHaath} हाथ)" else "📐 Area: $area $unitLabel (Laggi: ${state.laggiHaath} Haath)")
            appendLine(if (hi) "💰 अनुमानित कीमत: ₹$price" else "💰 Asking Price: ₹$price")
            if (draft.roadWidthFeet.isNotBlank()) {
                appendLine(if (hi) "🛣️ रास्ता: ${draft.roadWidthFeet} फीट | मुख: ${draft.facing}" else "🛣️ Road: ${draft.roadWidthFeet} ft | Facing: ${draft.facing}")
            }
            if (draft.note.isNotBlank()) {
                appendLine(if (hi) "📝 विशेष विवरण: ${draft.note}" else "📝 Notes: ${draft.note}")
            }
            if (draft.contactName.isNotBlank() || draft.contactPhone.isNotBlank()) {
                appendLine(if (hi) "📞 संपर्क: ${draft.contactName} ${draft.contactPhone}".trim() else "📞 Contact: ${draft.contactName} ${draft.contactPhone}".trim())
            }
            appendLine("━━━━━━━━━━━━━━━━━━")
            append(if (hi) "बिहार जमीन सेतु ऐप से तैयार • सुरक्षित भूमि • समृद्ध बिहार" else "Created via Bihar Zameen Setu • Safe Land • Prosperous Bihar")
        }
    }
}
