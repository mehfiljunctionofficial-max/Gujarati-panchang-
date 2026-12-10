package com.example

import com.example.panchang.astronomy.AstroCalculator
import com.example.panchang.data.PanchangRepository
import com.example.panchang.model.ChoghadiyaType
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

  @Test
  fun testAhoratraChoghadiya16Slots() {
    val cal = Calendar.getInstance().apply {
      set(2026, Calendar.OCTOBER, 30, 10, 0, 0)
    }
    val loc = PanchangRepository.CITIES.first() // Ahmedabad
    val (sunrise, sunset) = AstroCalculator.calculateSunTimes(cal, loc.latitude, loc.longitude)
    val nextCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val (nextSunrise, _) = AstroCalculator.calculateSunTimes(nextCal, loc.latitude, loc.longitude)

    val ahoratra = AstroCalculator.calculateAhoratraChoghadiya(cal, sunrise, sunset, nextSunrise)

    // Verify 8 day slots, 8 night slots, totaling 16 slots over 24-hour cycle
    assertEquals(8, ahoratra.daySlots.size)
    assertEquals(8, ahoratra.nightSlots.size)
    assertEquals(16, ahoratra.all16Slots.size)

    // Verify continuous sequence without gaps
    for (i in 0 until 15) {
      assertEquals(
        "Slot $i end must match slot ${i+1} start",
        ahoratra.all16Slots[i].endMillis,
        ahoratra.all16Slots[i + 1].startMillis
      )
    }

    // Verify day slots start with sunrise and end with sunset
    assertEquals(sunrise.timeInMillis, ahoratra.daySlots.first().startMillis)
    assertEquals(sunset.timeInMillis, ahoratra.daySlots.last().endMillis)

    // Verify night slots start with sunset and end with next sunrise
    assertEquals(sunset.timeInMillis, ahoratra.nightSlots.first().startMillis)
    assertEquals(nextSunrise.timeInMillis, ahoratra.nightSlots.last().endMillis)
  }

  @Test
  fun testPanchangCalculations() {
    val cal = Calendar.getInstance().apply {
      set(2026, Calendar.OCTOBER, 30, 6, 0, 0)
    }
    val loc = PanchangRepository.CITIES.first()
    val panchang = AstroCalculator.calculatePanchang(cal, loc)

    assertNotNull(panchang.tithiName)
    assertNotNull(panchang.nakshatraName)
    assertNotNull(panchang.yogaName)
    assertNotNull(panchang.karanaName)
    assertTrue(panchang.vikramSamvat >= 2082)
    assertTrue(panchang.sunrise.isNotEmpty())
    assertTrue(panchang.sunset.isNotEmpty())
    assertTrue(panchang.rahuKaal.isNotEmpty())
    assertTrue(panchang.abhijitMuhurat.isNotEmpty())
  }

  @Test
  fun testRepositoryDataIntegrity() {
    // Verify 12 zodiac signs
    assertEquals(12, PanchangRepository.ZODIAC_SIGNS.size)

    // Verify festivals
    assertTrue(PanchangRepository.FESTIVALS.size >= 10)
    assertTrue(PanchangRepository.FESTIVALS.any { it.name.contains("દિવાળી") })
    assertTrue(PanchangRepository.FESTIVALS.any { it.name.contains("બેસતું વર્ષ") })

    // Verify cities
    assertTrue(PanchangRepository.CITIES.any { it.id == "ahmedabad" })
    assertTrue(PanchangRepository.CITIES.any { it.id == "surat" })

    // Verify devotionals
    assertTrue(PanchangRepository.DEVOTIONALS.size >= 5)
    assertTrue(PanchangRepository.DEVOTIONALS.any { it.id == "hanuman_chalisa" })
    assertTrue(PanchangRepository.DEVOTIONALS.any { it.id == "ambe_aarti" })
  }
}
