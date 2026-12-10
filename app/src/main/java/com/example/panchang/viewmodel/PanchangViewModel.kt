package com.example.panchang.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.panchang.astronomy.AstroCalculator
import com.example.panchang.data.PanchangRepository
import com.example.panchang.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class ChatMessage(
  val isUser: Boolean,
  val text: String,
  val timestamp: Long = System.currentTimeMillis()
)

data class PanchangUiState(
  val selectedDate: Calendar = Calendar.getInstance(),
  val selectedCity: CityLocation = PanchangRepository.CITIES.first(), // Ahmedabad default
  val panchangDay: PanchangDay = AstroCalculator.calculatePanchang(Calendar.getInstance(), PanchangRepository.CITIES.first()),
  val ahoratraChoghadiya: AhoratraChoghadiya = run {
    val cal = Calendar.getInstance()
    val loc = PanchangRepository.CITIES.first()
    val (sr, ss) = AstroCalculator.calculateSunTimes(cal, loc.latitude, loc.longitude)
    val nextCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val (nextSr, _) = AstroCalculator.calculateSunTimes(nextCal, loc.latitude, loc.longitude)
    AstroCalculator.calculateAhoratraChoghadiya(cal, sr, ss, nextSr)
  },
  // Devotional state
  val selectedAartiIndex: Int = 0,
  val isAudioPlaying: Boolean = false,
  val devotionalFontSize: Float = 17f,
  // Poster Maker state
  val posterUserName: String = "તમારું નામ",
  val posterBusinessName: String = "તમારો વ્યવસાય",
  val posterSelectedFestival: Festival = PanchangRepository.FESTIVALS.first(),
  val posterGradientIndex: Int = 0,
  // AI Chat state
  val chatMessages: List<ChatMessage> = listOf(
    ChatMessage(
      isUser = false,
      text = "નમસ્તે! હું આપનો AI ગુજરાતી જ્યોતિષી સહાયક છું. આજના ચોઘડિયાં, શુભ મુહૂર્ત, તિથિ કે કુંડળી વિશે આપ મને કોઈપણ પ્રશ્ન પૂછી શકો છો."
    )
  ),
  val isAILoading: Boolean = false,
  // Kundali state
  val kundali: KundaliData = PanchangRepository.getKundali("30-10-2026", "10:30 AM", "અમદાવાદ"),
  // Settings & Reminders
  val ekadashiReminder: Boolean = true,
  val poonamReminder: Boolean = true,
  val amasReminder: Boolean = true,
  val choghadiyaNotification: Boolean = true,
  val isDarkTheme: Boolean = false
)

class PanchangViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(PanchangUiState())
  val uiState: StateFlow<PanchangUiState> = _uiState.asStateFlow()

  init {
    // Start auto-refresh timer for active Choghadiya every 30 seconds
    viewModelScope.launch {
      while (true) {
        delay(30000L)
        refreshChoghadiya()
      }
    }
  }

  fun setCity(city: CityLocation) {
    _uiState.update { current ->
      val newPanchang = AstroCalculator.calculatePanchang(current.selectedDate, city)
      val (sr, ss) = AstroCalculator.calculateSunTimes(current.selectedDate, city.latitude, city.longitude)
      val nextCal = (current.selectedDate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
      val (nextSr, _) = AstroCalculator.calculateSunTimes(nextCal, city.latitude, city.longitude)
      val newChoghadiya = AstroCalculator.calculateAhoratraChoghadiya(current.selectedDate, sr, ss, nextSr)

      current.copy(
        selectedCity = city,
        panchangDay = newPanchang,
        ahoratraChoghadiya = newChoghadiya
      )
    }
  }

  fun setDate(cal: Calendar) {
    _uiState.update { current ->
      val newPanchang = AstroCalculator.calculatePanchang(cal, current.selectedCity)
      val (sr, ss) = AstroCalculator.calculateSunTimes(cal, current.selectedCity.latitude, current.selectedCity.longitude)
      val nextCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
      val (nextSr, _) = AstroCalculator.calculateSunTimes(nextCal, current.selectedCity.latitude, current.selectedCity.longitude)
      val newChoghadiya = AstroCalculator.calculateAhoratraChoghadiya(cal, sr, ss, nextSr)

      current.copy(
        selectedDate = cal,
        panchangDay = newPanchang,
        ahoratraChoghadiya = newChoghadiya
      )
    }
  }

  fun nextDay() {
    val nextCal = (_uiState.value.selectedDate.clone() as Calendar).apply {
      add(Calendar.DAY_OF_YEAR, 1)
    }
    setDate(nextCal)
  }

  fun previousDay() {
    val prevCal = (_uiState.value.selectedDate.clone() as Calendar).apply {
      add(Calendar.DAY_OF_YEAR, -1)
    }
    setDate(prevCal)
  }

  fun resetToToday() {
    setDate(Calendar.getInstance())
  }

  private fun refreshChoghadiya() {
    val current = _uiState.value
    val (sr, ss) = AstroCalculator.calculateSunTimes(current.selectedDate, current.selectedCity.latitude, current.selectedCity.longitude)
    val nextCal = (current.selectedDate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val (nextSr, _) = AstroCalculator.calculateSunTimes(nextCal, current.selectedCity.latitude, current.selectedCity.longitude)
    val newChoghadiya = AstroCalculator.calculateAhoratraChoghadiya(current.selectedDate, sr, ss, nextSr)
    _uiState.update { it.copy(ahoratraChoghadiya = newChoghadiya) }
  }

  // Devotional actions
  fun selectAarti(index: Int) {
    _uiState.update { it.copy(selectedAartiIndex = index, isAudioPlaying = false) }
  }

  fun toggleAudio() {
    _uiState.update { it.copy(isAudioPlaying = !it.isAudioPlaying) }
  }

  fun increaseFontSize() {
    _uiState.update { it.copy(devotionalFontSize = (it.devotionalFontSize + 2f).coerceAtMost(28f)) }
  }

  fun decreaseFontSize() {
    _uiState.update { it.copy(devotionalFontSize = (it.devotionalFontSize - 2f).coerceAtLeast(12f)) }
  }

  // Poster actions
  fun updatePosterUserName(name: String) {
    _uiState.update { it.copy(posterUserName = name) }
  }

  fun updatePosterBusinessName(name: String) {
    _uiState.update { it.copy(posterBusinessName = name) }
  }

  fun updatePosterFestival(festival: Festival) {
    _uiState.update { it.copy(posterSelectedFestival = festival) }
  }

  fun updatePosterGradientIndex(index: Int) {
    _uiState.update { it.copy(posterGradientIndex = index) }
  }

  // AI Chat actions
  fun sendAIMessage(userText: String) {
    if (userText.isBlank()) return
    val userMsg = ChatMessage(isUser = true, text = userText)
    _uiState.update {
      it.copy(
        chatMessages = it.chatMessages + userMsg,
        isAILoading = true
      )
    }

    viewModelScope.launch {
      delay(800L) // natural thinking delay
      val answer = PanchangRepository.getAIAstrologerResponse(userText)
      val aiMsg = ChatMessage(isUser = false, text = answer)
      _uiState.update {
        it.copy(
          chatMessages = it.chatMessages + aiMsg,
          isAILoading = false
        )
      }
    }
  }

  // Kundali update
  fun calculateKundali(dob: String, time: String, place: String) {
    val k = PanchangRepository.getKundali(dob, time, place)
    _uiState.update { it.copy(kundali = k) }
  }

  // Reminders
  fun toggleEkadashiReminder(enabled: Boolean) {
    _uiState.update { it.copy(ekadashiReminder = enabled) }
  }

  fun togglePoonamReminder(enabled: Boolean) {
    _uiState.update { it.copy(poonamReminder = enabled) }
  }

  fun toggleAmasReminder(enabled: Boolean) {
    _uiState.update { it.copy(amasReminder = enabled) }
  }

  fun toggleChoghadiyaNotification(enabled: Boolean) {
    _uiState.update { it.copy(choghadiyaNotification = enabled) }
  }

  fun toggleTheme(isDark: Boolean) {
    _uiState.update { it.copy(isDarkTheme = isDark) }
  }
}
