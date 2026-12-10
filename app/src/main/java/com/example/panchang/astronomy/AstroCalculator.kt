package com.example.panchang.astronomy

import com.example.panchang.model.AhoratraChoghadiya
import com.example.panchang.model.ChoghadiyaSlot
import com.example.panchang.model.ChoghadiyaType
import com.example.panchang.model.CityLocation
import com.example.panchang.model.PanchangDay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

object AstroCalculator {
  private const val DEG2RAD = Math.PI / 180.0
  private const val RAD2DEG = 180.0 / Math.PI

  val TITHI_NAMES = listOf(
    "એકમ (પ્રતિપદા)", "બીજ (દ્વિતીયા)", "ત્રીજ (તૃતીયા)", "ચોથ (ચતુર્થી)", "પાંચમ (પંચમી)",
    "છઠ્ઠ (ષષ્ઠી)", "સાતમ (સપ્તમી)", "આઠમ (અષ્ટમી)", "નોમ (નવમી)", "દસમ (દશમી)",
    "અગિયારસ (એકાદશી)", "બારસ (દ્વાદશી)", "તેરસ (ત્રયોદશી)", "ચૌદશ (ચતુર્દશી)", "પૂનમ (પૂર્ણિમા)",
    "એકમ (પ્રતિપદા)", "બીજ (દ્વિતીયા)", "ત્રીજ (તૃતીયા)", "ચોથ (ચતુર્થી)", "પાંચમ (પંચમી)",
    "છઠ્ઠ (ષષ્ઠી)", "સાતમ (સપ્તમી)", "આઠમ (અષ્ટમી)", "નોમ (નવમી)", "દસમ (દશમી)",
    "અગિયારસ (એકાદશી)", "બારસ (દ્વાદશી)", "તેરસ (ત્રયોદશી)", "ચૌદશ (ચતુર્દશી)", "અમાસ (અમાવાસ્યા)"
  )

  val NAKSHATRA_NAMES = listOf(
    "અશ્વિની", "ભરણી", "કૃતિકા", "રોહિણી", "મૃગશીર્ષ", "આર્દ્રા", "પુનર્વસુ",
    "પુષ્ય", "આશ્લેષા", "મઘા", "પૂર્વા ફાલ્ગુની", "ઉત્તરા ફાલ્ગુની", "હસ્ત",
    "ચિત્રા", "સ્વાતિ", "વિશાખા", "અનુરાધા", "જ્યેષ્ઠા", "મૂળ",
    "પૂર્વાષાઢા", "ઉત્તરાષાઢા", "શ્રવણ", "ધનિષ્ઠા", "શતભિષા", "પૂર્વા ભાદ્રપદ",
    "ઉત્તરા ભાદ્રપદ", "રેવતી"
  )

  val YOGA_NAMES = listOf(
    "વિષ્કંભ", "પ્રીતિ", "આયુષ્માન", "સૌભાગ્ય", "શોભન", "અતિગંડ", "સુકર્મા",
    "ધૃતિ", "શૂળ", "ગંડ", "વૃદ્ધિ", "ધ્રુવ", "વ્યાઘાત", "હર્ષણ",
    "વજ્ર", "સિદ્ધિ", "વ્યતીપાત", "વરીયાન", "પરિઘ", "શિવ", "સિદ્ધ",
    "સાધ્ય", "શુભ", "શુક્લ", "બ્રહ્મ", "ઐન્દ્ર", "વૈધૃતિ"
  )

  val KARANA_NAMES = listOf(
    "બવ", "બાલવ", "કૌલવ", "તૈતિલ", "ગર", "વણિજ", "વિષ્ટિ (ભદ્રા)",
    "શકુનિ", "ચતુષ્પાદ", "નાગ", "કિંસ્તુઘ્ન"
  )

  val GUJARATI_MONTHS = listOf(
    "કારતક", "માગશર", "પોષ", "મહા", "ફાગણ", "ચૈત્ર",
    "વૈશાખ", "જેઠ", "અષાઢ", "શ્રાવણ", "ભાદરવો", "આસો"
  )

  val GUJARATI_WEEKDAYS = listOf(
    "રવિવાર", "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર"
  )

  // 16-slot Choghadiya daytime sequences (Sunday=1 to Saturday=7 in Calendar.SUNDAY..SATURDAY)
  private val DAY_CHOGHADIYA_MAP = mapOf(
    Calendar.SUNDAY to listOf(
      ChoghadiyaType.UDVEG, ChoghadiyaType.CHAL, ChoghadiyaType.LABH,
      ChoghadiyaType.AMRIT, ChoghadiyaType.KAAL, ChoghadiyaType.SHUBH,
      ChoghadiyaType.ROG, ChoghadiyaType.UDVEG
    ),
    Calendar.MONDAY to listOf(
      ChoghadiyaType.AMRIT, ChoghadiyaType.KAAL, ChoghadiyaType.SHUBH,
      ChoghadiyaType.ROG, ChoghadiyaType.UDVEG, ChoghadiyaType.CHAL,
      ChoghadiyaType.LABH, ChoghadiyaType.AMRIT
    ),
    Calendar.TUESDAY to listOf(
      ChoghadiyaType.ROG, ChoghadiyaType.UDVEG, ChoghadiyaType.CHAL,
      ChoghadiyaType.LABH, ChoghadiyaType.AMRIT, ChoghadiyaType.KAAL,
      ChoghadiyaType.SHUBH, ChoghadiyaType.ROG
    ),
    Calendar.WEDNESDAY to listOf(
      ChoghadiyaType.LABH, ChoghadiyaType.AMRIT, ChoghadiyaType.KAAL,
      ChoghadiyaType.SHUBH, ChoghadiyaType.ROG, ChoghadiyaType.UDVEG,
      ChoghadiyaType.CHAL, ChoghadiyaType.LABH
    ),
    Calendar.THURSDAY to listOf(
      ChoghadiyaType.SHUBH, ChoghadiyaType.ROG, ChoghadiyaType.UDVEG,
      ChoghadiyaType.CHAL, ChoghadiyaType.LABH, ChoghadiyaType.AMRIT,
      ChoghadiyaType.KAAL, ChoghadiyaType.SHUBH
    ),
    Calendar.FRIDAY to listOf(
      ChoghadiyaType.CHAL, ChoghadiyaType.LABH, ChoghadiyaType.AMRIT,
      ChoghadiyaType.KAAL, ChoghadiyaType.SHUBH, ChoghadiyaType.ROG,
      ChoghadiyaType.UDVEG, ChoghadiyaType.CHAL
    ),
    Calendar.SATURDAY to listOf(
      ChoghadiyaType.KAAL, ChoghadiyaType.SHUBH, ChoghadiyaType.ROG,
      ChoghadiyaType.UDVEG, ChoghadiyaType.CHAL, ChoghadiyaType.LABH,
      ChoghadiyaType.AMRIT, ChoghadiyaType.KAAL
    )
  )

  // 16-slot Choghadiya nighttime sequences (ruled by 5th day lord)
  private val NIGHT_CHOGHADIYA_MAP = mapOf(
    Calendar.SUNDAY to listOf(
      ChoghadiyaType.SHUBH, ChoghadiyaType.AMRIT, ChoghadiyaType.CHAL,
      ChoghadiyaType.ROG, ChoghadiyaType.KAAL, ChoghadiyaType.LABH,
      ChoghadiyaType.UDVEG, ChoghadiyaType.SHUBH
    ),
    Calendar.MONDAY to listOf(
      ChoghadiyaType.CHAL, ChoghadiyaType.ROG, ChoghadiyaType.KAAL,
      ChoghadiyaType.LABH, ChoghadiyaType.UDVEG, ChoghadiyaType.SHUBH,
      ChoghadiyaType.AMRIT, ChoghadiyaType.CHAL
    ),
    Calendar.TUESDAY to listOf(
      ChoghadiyaType.KAAL, ChoghadiyaType.LABH, ChoghadiyaType.UDVEG,
      ChoghadiyaType.SHUBH, ChoghadiyaType.AMRIT, ChoghadiyaType.CHAL,
      ChoghadiyaType.ROG, ChoghadiyaType.KAAL
    ),
    Calendar.WEDNESDAY to listOf(
      ChoghadiyaType.UDVEG, ChoghadiyaType.SHUBH, ChoghadiyaType.AMRIT,
      ChoghadiyaType.CHAL, ChoghadiyaType.ROG, ChoghadiyaType.KAAL,
      ChoghadiyaType.LABH, ChoghadiyaType.UDVEG
    ),
    Calendar.THURSDAY to listOf(
      ChoghadiyaType.AMRIT, ChoghadiyaType.CHAL, ChoghadiyaType.ROG,
      ChoghadiyaType.KAAL, ChoghadiyaType.LABH, ChoghadiyaType.UDVEG,
      ChoghadiyaType.SHUBH, ChoghadiyaType.AMRIT
    ),
    Calendar.FRIDAY to listOf(
      ChoghadiyaType.ROG, ChoghadiyaType.KAAL, ChoghadiyaType.LABH,
      ChoghadiyaType.UDVEG, ChoghadiyaType.SHUBH, ChoghadiyaType.AMRIT,
      ChoghadiyaType.CHAL, ChoghadiyaType.ROG
    ),
    Calendar.SATURDAY to listOf(
      ChoghadiyaType.LABH, ChoghadiyaType.UDVEG, ChoghadiyaType.SHUBH,
      ChoghadiyaType.AMRIT, ChoghadiyaType.CHAL, ChoghadiyaType.ROG,
      ChoghadiyaType.KAAL, ChoghadiyaType.LABH
    )
  )

  // Rahu Kaal 8th part indices for each weekday (1-based, 1 to 8)
  private val RAHU_KAAL_PARTS = mapOf(
    Calendar.MONDAY to 2,    // 07:30 - 09:00 approx
    Calendar.SATURDAY to 3,  // 09:00 - 10:30
    Calendar.FRIDAY to 4,    // 10:30 - 12:00
    Calendar.WEDNESDAY to 5, // 12:00 - 13:30
    Calendar.THURSDAY to 6,  // 13:30 - 15:00
    Calendar.TUESDAY to 7,   // 15:00 - 16:30
    Calendar.SUNDAY to 8     // 16:30 - 18:00
  )

  // Yamaganda 8th part indices
  private val YAMAGANDA_PARTS = mapOf(
    Calendar.SUNDAY to 5,
    Calendar.MONDAY to 4,
    Calendar.TUESDAY to 3,
    Calendar.WEDNESDAY to 2,
    Calendar.THURSDAY to 1,
    Calendar.FRIDAY to 7,
    Calendar.SATURDAY to 6
  )

  // Gulika Kaal 8th part indices
  private val GULIKA_PARTS = mapOf(
    Calendar.SUNDAY to 7,
    Calendar.MONDAY to 6,
    Calendar.TUESDAY to 5,
    Calendar.WEDNESDAY to 4,
    Calendar.THURSDAY to 3,
    Calendar.FRIDAY to 2,
    Calendar.SATURDAY to 1
  )

  // Julian Day
  fun getJulianDay(cal: Calendar): Double {
    var year = cal.get(Calendar.YEAR)
    var month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH).toDouble() +
        (cal.get(Calendar.HOUR_OF_DAY) + (cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60.0) / 60.0) / 24.0

    if (month <= 2) {
      year -= 1
      month += 12
    }
    val a = floor(year / 100.0)
    val b = 2.0 - a + floor(a / 4.0)
    return floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + day + b - 1524.5
  }

  // Sun Ecliptic Longitude
  fun getSunLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
    val m = 357.52911 + 35999.05029 * t - 0.0001537 * t * t
    val c = (1.914602 - 0.004817 * t) * sin(m * DEG2RAD) +
        (0.019993 - 0.000101 * t) * sin(2 * m * DEG2RAD)
    val sunTrueLong = l0 + c
    return ((sunTrueLong % 360.0) + 360.0) % 360.0
  }

  // Moon Ecliptic Longitude
  fun getMoonLongitude(jd: Double): Double {
    val t = (jd - 2451545.0) / 36525.0
    val lp = 218.3164477 + 481267.88123421 * t
    val d = 297.8501921 + 445267.1114034 * t
    val m = 357.5291092 + 35999.0502909 * t
    val mp = 134.9633964 + 477198.8675055 * t

    val moonLong = lp +
        6.288774 * sin(mp * DEG2RAD) +
        1.274027 * sin((2 * d - mp) * DEG2RAD) +
        0.658314 * sin(2 * d * DEG2RAD) +
        0.213618 * sin(2 * mp * DEG2RAD) -
        0.185116 * sin(m * DEG2RAD)
    return ((moonLong % 360.0) + 360.0) % 360.0
  }

  // NOAA Sunrise & Sunset calculation with 90°50' atmospheric refraction
  fun calculateSunTimes(cal: Calendar, lat: Double, lon: Double): Pair<Calendar, Calendar> {
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val zenith = 90.833 // 90°50'

    val noonCal = Calendar.getInstance(cal.timeZone).apply {
      set(year, month - 1, day, 12, 0, 0)
    }
    val n = round(getJulianDay(noonCal) - 2451545.0 + 0.0008)
    val jStar = n - lon / 360.0
    val m = (357.5291 + 0.98560028 * jStar) % 360.0
    val c = 1.9148 * sin(m * DEG2RAD) + 0.0200 * sin(2 * m * DEG2RAD)
    val lambda = (m + c + 180.0 + 102.9372) % 360.0
    val jTransit = 2451545.0 + jStar + 0.0053 * sin(m * DEG2RAD) - 0.0069 * sin(2 * lambda * DEG2RAD)
    val delta = asin(sin(lambda * DEG2RAD) * sin(23.44 * DEG2RAD))

    var cosOmega0 = (cos(zenith * DEG2RAD) - sin(lat * DEG2RAD) * sin(delta)) /
        (cos(lat * DEG2RAD) * cos(delta))
    cosOmega0 = cosOmega0.coerceIn(-1.0, 1.0)
    val omega0 = acos(cosOmega0) * RAD2DEG

    val jSet = jTransit + omega0 / 360.0
    val jRise = jTransit - omega0 / 360.0

    val sunrise = julianDayToCalendar(jRise, cal.timeZone)
    val sunset = julianDayToCalendar(jSet, cal.timeZone)
    return Pair(sunrise, sunset)
  }

  private fun julianDayToCalendar(jd: Double, tz: TimeZone): Calendar {
    val z = floor(jd + 0.5)
    val f = (jd + 0.5) - z
    var a = z
    if (z >= 2299161) {
      val alpha = floor((z - 1867216.25) / 36524.25)
      a = z + 1 + alpha - floor(alpha / 4.0)
    }
    val b = a + 1524
    val c = floor((b - 122.1) / 365.25)
    val d = floor(365.25 * c)
    val e = floor((b - d) / 30.6001)
    val dayFraction = b - d - floor(30.6001 * e) + f
    val day = floor(dayFraction).toInt()
    val month = if (e < 14) (e - 1).toInt() else (e - 13).toInt()
    val year = if (month > 2) (c - 4716).toInt() else (c - 4715).toInt()
    val hoursTotal = (dayFraction - day) * 24.0
    val hours = floor(hoursTotal).toInt()
    val minutes = floor((hoursTotal - hours) * 60.0).toInt()
    val seconds = floor((((hoursTotal - hours) * 60.0) - minutes) * 60.0).toInt()

    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      set(year, month - 1, day, hours, minutes, seconds)
      timeZone = tz
    }
  }

  // Tithi calculation (1 to 30)
  fun calculateTithi(moonLong: Double, sunLong: Double): Int {
    val diff = ((moonLong - sunLong) % 360.0 + 360.0) % 360.0
    return floor(diff / 12.0).toInt() + 1
  }

  // Nakshatra calculation (1 to 27)
  fun calculateNakshatra(moonLong: Double): Int {
    return floor(moonLong / (360.0 / 27.0)).toInt() + 1
  }

  // Yoga calculation (1 to 27)
  fun calculateYoga(sunLong: Double, moonLong: Double): Int {
    val sum = (sunLong + moonLong) % 360.0
    return floor(sum / (360.0 / 27.0)).toInt() + 1
  }

  // Karana calculation (1 to 60)
  fun calculateKarana(moonLong: Double, sunLong: Double): Int {
    val diff = ((moonLong - sunLong) % 360.0 + 360.0) % 360.0
    return floor(diff / 6.0).toInt() + 1
  }

  // Calculate Complete 16-slot Ahoratra Choghadiya
  fun calculateAhoratraChoghadiya(
    cal: Calendar,
    sunrise: Calendar,
    sunset: Calendar,
    nextSunrise: Calendar,
    currentMillis: Long = System.currentTimeMillis()
  ): AhoratraChoghadiya {
    val weekday = cal.get(Calendar.DAY_OF_WEEK)
    val dayDurationMs = sunset.timeInMillis - sunrise.timeInMillis
    val nightDurationMs = nextSunrise.timeInMillis - sunset.timeInMillis

    val daySlotMs = dayDurationMs / 8L
    val nightSlotMs = nightDurationMs / 8L

    val timeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    val daySequence = DAY_CHOGHADIYA_MAP[weekday] ?: DAY_CHOGHADIYA_MAP[Calendar.SUNDAY]!!
    val nightSequence = NIGHT_CHOGHADIYA_MAP[weekday] ?: NIGHT_CHOGHADIYA_MAP[Calendar.SUNDAY]!!

    val daySlots = mutableListOf<ChoghadiyaSlot>()
    for (i in 0 until 8) {
      val startMs = sunrise.timeInMillis + (daySlotMs * i)
      val endMs = if (i == 7) sunset.timeInMillis else sunrise.timeInMillis + (daySlotMs * (i + 1))
      daySlots.add(
        ChoghadiyaSlot(
          slotIndex = i + 1,
          type = daySequence[i],
          startMillis = startMs,
          endMillis = endMs,
          startTimeFormatted = timeFormat.format(startMs),
          endTimeFormatted = timeFormat.format(endMs),
          isDay = true
        )
      )
    }

    val nightSlots = mutableListOf<ChoghadiyaSlot>()
    for (i in 0 until 8) {
      val startMs = sunset.timeInMillis + (nightSlotMs * i)
      val endMs = if (i == 7) nextSunrise.timeInMillis else sunset.timeInMillis + (nightSlotMs * (i + 1))
      nightSlots.add(
        ChoghadiyaSlot(
          slotIndex = i + 9,
          type = nightSequence[i],
          startMillis = startMs,
          endMillis = endMs,
          startTimeFormatted = timeFormat.format(startMs),
          endTimeFormatted = timeFormat.format(endMs),
          isDay = false
        )
      )
    }

    val all16Slots = daySlots + nightSlots
    val activeSlot = all16Slots.firstOrNull { it.isActiveAt(currentMillis) } ?: all16Slots.first()
    val activeIdx = all16Slots.indexOf(activeSlot)
    val nextSlot = if (activeIdx in 0 until 15) all16Slots[activeIdx + 1] else null
    val remainingMinutes = ((activeSlot.endMillis - currentMillis) / 60000L).coerceAtLeast(0L).toInt()
    val progress = activeSlot.getProgress(currentMillis)

    return AhoratraChoghadiya(
      daySlots = daySlots,
      nightSlots = nightSlots,
      all16Slots = all16Slots,
      activeSlot = activeSlot,
      nextSlot = nextSlot,
      remainingMinutes = remainingMinutes,
      progress = progress
    )
  }

  // Full Panchang Calculation
  fun calculatePanchang(
    date: Calendar,
    location: CityLocation
  ): PanchangDay {
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    val jd = getJulianDay(date)
    val sunLong = getSunLongitude(jd)
    val moonLong = getMoonLongitude(jd)

    val (sunrise, sunset) = calculateSunTimes(date, location.latitude, location.longitude)
    val nextDayCal = (date.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val (nextSunrise, _) = calculateSunTimes(nextDayCal, location.latitude, location.longitude)

    val tithiNum = calculateTithi(moonLong, sunLong)
    val nakshatraNum = calculateNakshatra(moonLong)
    val yogaNum = calculateYoga(sunLong, moonLong)
    val karanaNum = calculateKarana(moonLong, sunLong)

    // Paksha: 1-15 is Sud (Shukla), 16-30 is Vad (Krishna)
    val isShukla = tithiNum <= 15
    val paksha = if (isShukla) "સુદ" else "વદ"
    val tithiName = TITHI_NAMES[(tithiNum - 1) % TITHI_NAMES.size]
    val nakshatraName = NAKSHATRA_NAMES[(nakshatraNum - 1) % NAKSHATRA_NAMES.size]
    val yogaName = YOGA_NAMES[(yogaNum - 1) % YOGA_NAMES.size]
    val karanaName = KARANA_NAMES[(karanaNum - 1) % KARANA_NAMES.size]

    // Gujarati Month calculation (Amanta tradition - month ends on Amavasya)
    // Starting with Kartak (solar ingress into Scorpio/Libra transition)
    val monthIndex = ((floor(sunLong / 30.0).toInt() + 7) % 12)
    val monthName = GUJARATI_MONTHS[monthIndex]

    // Vikram Samvat calculation (Kartakadi tradition: starts on Kartak Sud 1 immediately post-Diwali)
    val year = date.get(Calendar.YEAR)
    val month = date.get(Calendar.MONTH) + 1
    val day = date.get(Calendar.DAY_OF_MONTH)
    val vsYear = if (month > 10 || (month == 10 && day >= 25)) year + 57 else year + 56

    val dayOfWeek = GUJARATI_WEEKDAYS[date.get(Calendar.DAY_OF_WEEK) - 1]

    // Rahu Kaal, Yamaganda, Gulika calculations (based on 8 parts of day)
    val dayDurationMs = sunset.timeInMillis - sunrise.timeInMillis
    val eighthPartMs = dayDurationMs / 8L
    val weekday = date.get(Calendar.DAY_OF_WEEK)

    val rahuPart = (RAHU_KAAL_PARTS[weekday] ?: 8) - 1
    val rahuStart = sunrise.timeInMillis + (eighthPartMs * rahuPart)
    val rahuEnd = rahuStart + eighthPartMs
    val rahuStr = "${timeFormat.format(rahuStart)} થી ${timeFormat.format(rahuEnd)}"

    val yamaPart = (YAMAGANDA_PARTS[weekday] ?: 1) - 1
    val yamaStart = sunrise.timeInMillis + (eighthPartMs * yamaPart)
    val yamaEnd = yamaStart + eighthPartMs
    val yamaStr = "${timeFormat.format(yamaStart)} થી ${timeFormat.format(yamaEnd)}"

    val gulikaPart = (GULIKA_PARTS[weekday] ?: 1) - 1
    val gulikaStart = sunrise.timeInMillis + (eighthPartMs * gulikaPart)
    val gulikaEnd = gulikaStart + eighthPartMs
    val gulikaStr = "${timeFormat.format(gulikaStart)} થી ${timeFormat.format(gulikaEnd)}"

    // Abhijit Muhurat: Solar noon +/- 24 min
    val midDayMs = sunrise.timeInMillis + (dayDurationMs / 2)
    val abhijitStart = midDayMs - (24 * 60 * 1000L)
    val abhijitEnd = midDayMs + (24 * 60 * 1000L)
    val abhijitStr = "${timeFormat.format(abhijitStart)} થી ${timeFormat.format(abhijitEnd)}"

    // Brahma Muhurat: 96 min before sunrise to 48 min before sunrise
    val brahmaStart = sunrise.timeInMillis - (96 * 60 * 1000L)
    val brahmaEnd = sunrise.timeInMillis - (48 * 60 * 1000L)
    val brahmaStr = "${timeFormat.format(brahmaStart)} થી ${timeFormat.format(brahmaEnd)}"

    // Moonrise & Moonset approximations
    // Approximate moon delay: ~50 mins each day
    val moonriseCal = (sunset.clone() as Calendar).apply {
      add(Calendar.MINUTE, ((tithiNum * 48) % 720) - 240)
    }
    val moonsetCal = (sunrise.clone() as Calendar).apply {
      add(Calendar.MINUTE, ((tithiNum * 48) % 720) - 300)
    }

    val isEkadashi = tithiNum == 11 || tithiNum == 26
    val isPoonam = tithiNum == 15
    val isAmas = tithiNum == 30

    // Ending times for Tithi and Nakshatra
    // Calculation: portion of current 12 deg / 13.33 deg elapsed
    val tithiDiff = ((moonLong - sunLong) % 360.0 + 360.0) % 360.0
    val tithiElapsedFraction = (tithiDiff % 12.0) / 12.0
    val tithiRemainingHours = (1.0 - tithiElapsedFraction) * 24.0
    val tithiEndCal = (date.clone() as Calendar).apply {
      add(Calendar.MINUTE, (tithiRemainingHours * 60).toInt())
    }
    val tithiEndTimeStr = timeFormat.format(tithiEndCal.time)

    val nakElapsedFraction = (moonLong % (360.0 / 27.0)) / (360.0 / 27.0)
    val nakRemainingHours = (1.0 - nakElapsedFraction) * 24.0
    val nakEndCal = (date.clone() as Calendar).apply {
      add(Calendar.MINUTE, (nakRemainingHours * 60).toInt())
    }
    val nakEndTimeStr = timeFormat.format(nakEndCal.time)

    val fullGujaratiDate = "સંવત $vsYear $monthName $paksha $tithiName"

    return PanchangDay(
      year = year,
      month = month,
      day = day,
      dayOfWeekGujarati = dayOfWeek,
      vikramSamvat = vsYear,
      monthName = monthName,
      paksha = paksha,
      tithiNumber = tithiNum,
      tithiName = tithiName,
      tithiEndTime = tithiEndTimeStr,
      nakshatraName = nakshatraName,
      nakshatraEndTime = nakEndTimeStr,
      yogaName = yogaName,
      karanaName = karanaName,
      sunrise = timeFormat.format(sunrise.time),
      sunset = timeFormat.format(sunset.time),
      moonrise = timeFormat.format(moonriseCal.time),
      moonset = timeFormat.format(moonsetCal.time),
      rahuKaal = rahuStr,
      yamaganda = yamaStr,
      gulikaKaal = gulikaStr,
      abhijitMuhurat = abhijitStr,
      brahmaMuhurat = brahmaStr,
      isEkadashi = isEkadashi,
      isPoonam = isPoonam,
      isAmas = isAmas,
      festivalName = null,
      fullGujaratiDate = fullGujaratiDate
    )
  }
}
