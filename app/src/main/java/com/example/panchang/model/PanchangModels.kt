package com.example.panchang.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ChoghadiyaAshubhRed
import com.example.ui.theme.ChoghadiyaChalAmber
import com.example.ui.theme.ChoghadiyaShubhGreen

data class CityLocation(
  val id: String,
  val nameGujarati: String,
  val nameEnglish: String,
  val latitude: Double,
  val longitude: Double,
  val state: String = "ગુજરાત"
)

enum class ChoghadiyaType(
  val gujaratiName: String,
  val nature: String,
  val ruler: String,
  val isAuspicious: Boolean?,
  val color: Color
) {
  AMRIT("અમૃત", "શ્રેષ્ઠ (સર્વસિદ્ધિ)", "ચંદ્ર", true, ChoghadiyaShubhGreen),
  SHUBH("શુભ", "ઉત્તમ (માંગલિક)", "ગુરુ", true, ChoghadiyaShubhGreen),
  LABH("લાભ", "લાભદાયક (વેપાર)", "બુધ", true, ChoghadiyaShubhGreen),
  CHAL("ચલ", "સામાન્ય (પ્રવાસ)", "શુક્ર", null, ChoghadiyaChalAmber),
  UDVEG("ઉદ્વેગ", "ચિંતાજનક (અશુભ)", "સૂર્ય", false, ChoghadiyaAshubhRed),
  KAAL("કાળ", "હાનિકારક (વિલંબ)", "શનિ", false, ChoghadiyaAshubhRed),
  ROG("રોગ", "પીડાકારક (ત્યાજ્ય)", "મંગળ", false, ChoghadiyaAshubhRed)
}

data class ChoghadiyaSlot(
  val slotIndex: Int, // 1 to 16
  val type: ChoghadiyaType,
  val startMillis: Long,
  val endMillis: Long,
  val startTimeFormatted: String,
  val endTimeFormatted: String,
  val isDay: Boolean
) {
  fun isActiveAt(timeMillis: Long): Boolean {
    return timeMillis in startMillis until endMillis
  }

  fun getProgress(currentMillis: Long): Float {
    if (currentMillis <= startMillis) return 0f
    if (currentMillis >= endMillis) return 1f
    val total = (endMillis - startMillis).toFloat()
    return ((currentMillis - startMillis) / total).coerceIn(0f, 1f)
  }
}

data class AhoratraChoghadiya(
  val daySlots: List<ChoghadiyaSlot>,
  val nightSlots: List<ChoghadiyaSlot>,
  val all16Slots: List<ChoghadiyaSlot>,
  val activeSlot: ChoghadiyaSlot,
  val nextSlot: ChoghadiyaSlot?,
  val remainingMinutes: Int,
  val progress: Float
)

data class PanchangDay(
  val year: Int,
  val month: Int,
  val day: Int,
  val dayOfWeekGujarati: String,
  val vikramSamvat: Int,
  val monthName: String,
  val paksha: String, // "સુદ" / "વદ"
  val tithiNumber: Int, // 1 to 30
  val tithiName: String,
  val tithiEndTime: String,
  val nakshatraName: String,
  val nakshatraEndTime: String,
  val yogaName: String,
  val karanaName: String,
  val sunrise: String,
  val sunset: String,
  val moonrise: String,
  val moonset: String,
  val rahuKaal: String,
  val yamaganda: String,
  val gulikaKaal: String,
  val abhijitMuhurat: String,
  val brahmaMuhurat: String,
  val isEkadashi: Boolean,
  val isPoonam: Boolean,
  val isAmas: Boolean,
  val festivalName: String?,
  val fullGujaratiDate: String
)

data class Festival(
  val id: String,
  val name: String,
  val gujaratiDate: String,
  val gregorianDate: String,
  val category: String, // "મુખ્ય તહેવાર", "વ્રત / ઉપવાસ", "જયંતી"
  val significance: String,
  val rituals: String,
  val mantra: String
)

enum class MuhuratCategory(val gujaratiName: String) {
  MARRIAGE("લગ્ન મુહૂર્ત"),
  GRIHA_PRAVESH("ગૃહ પ્રવેશ"),
  VEHICLE("વાહન ખરીદી"),
  PROPERTY("મિલકત ખરીદી"),
  BUSINESS("વેપાર પ્રારંભ")
}

data class MuhuratItem(
  val category: MuhuratCategory,
  val dateTitle: String,
  val auspiciousTime: String,
  val nakshatra: String,
  val tithi: String,
  val significance: String
)

data class ZodiacSign(
  val index: Int,
  val nameGujarati: String,
  val nameEnglish: String,
  val symbol: String,
  val lord: String,
  val element: String,
  val luckyColor: String,
  val luckyNumber: Int,
  val dailyGuidance: String,
  val loveGuidance: String,
  val careerGuidance: String,
  val healthGuidance: String
)

data class KundaliData(
  val birthDate: String,
  val birthTime: String,
  val birthPlace: String,
  val lagnaRashi: String,
  val moonRashi: String,
  val nakshatra: String,
  val charan: Int,
  val sunSign: String,
  val housePlanets: Map<Int, List<String>> // House 1 to 12 -> List of planets
)

data class DevotionalItem(
  val id: String,
  val title: String,
  val deity: String,
  val category: String, // આરતી, ચાલીસા, મંત્ર, સ્તોત્ર
  val lyrics: String,
  val meaning: String
)
