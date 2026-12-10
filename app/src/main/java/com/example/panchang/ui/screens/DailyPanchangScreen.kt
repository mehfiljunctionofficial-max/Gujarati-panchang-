package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.ui.components.CityPickerDialog
import com.example.panchang.ui.components.InfoTimingItem
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DailyPanchangScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState
) {
  var showCityPicker by remember { mutableStateOf(false) }
  val p = uiState.panchangDay
  val scrollState = rememberScrollState()
  val dateTitle = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("gu")).format(uiState.selectedDate.time)

  if (showCityPicker) {
    CityPickerDialog(
      currentCity = uiState.selectedCity,
      onCitySelected = { viewModel.setCity(it) },
      onDismiss = { showCityPicker = false }
    )
  }

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "સંપૂર્ણ દૈનિક પંચાંગ",
        selectedCity = uiState.selectedCity,
        onCityClick = { showCityPicker = true },
        onResetToday = { viewModel.resetToToday() }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(scrollState)
        .padding(16.dp)
    ) {
      // Date Navigator
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = { viewModel.previousDay() }) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "પાછલો દિવસ", tint = SaffronPrimary)
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = p.fullGujaratiDate,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SaffronDark
            )
            Text(
              text = "$dateTitle • ${uiState.selectedCity.nameGujarati}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          IconButton(onClick = { viewModel.nextDay() }) {
            Icon(Icons.Default.ChevronRight, contentDescription = "આગામી દિવસ", tint = SaffronPrimary)
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Section 1: Panchang 5 Principal Angas (પાંચ મુખ્ય અંગ)
      PanchangSectionCard(title = "મુખ્ય પંચાંગ અંગ (૫ અંગો)") {
        PanchangRow(label = "તિથિ", value = "${p.paksha} ${p.tithiName}", detail = "સમાપ્તિ સમય: ${p.tithiEndTime}", isHighlight = true)
        PanchangRow(label = "નક્ષત્ર", value = p.nakshatraName, detail = "સમાપ્તિ સમય: ${p.nakshatraEndTime}")
        PanchangRow(label = "યોગ", value = p.yogaName, detail = "૨૭ યોગો પૈકી")
        PanchangRow(label = "કરણ", value = p.karanaName, detail = "તિથિનો અર્ધભાગ")
        PanchangRow(label = "વાર", value = p.dayOfWeekGujarati, detail = "સૂર્યોદયથી સૂર્યોદય ગણતરી")
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Section 2: Vedic Calendar Information (વૈદિક કાલગણના)
      PanchangSectionCard(title = "વૈદિક સંવત્સર અને માસ") {
        PanchangRow(label = "વિક્રમ સંવત", value = "${p.vikramSamvat}", detail = "કારતક-આદિ સંવત (ગુજરાતી પરંપરા)")
        PanchangRow(label = "ચંદ્ર માસ", value = p.monthName, detail = "અમંત માસ પદ્ધતિ (અમાસે માસ પૂર્ણ)")
        PanchangRow(label = "પક્ષ", value = if (p.paksha == "સુદ") "સુદ (શુક્લ પક્ષ)" else "વદ (કૃષ્ણ પક્ષ)", detail = "ચંદ્ર કળા વૃદ્ધિ/ક્ષય")
        PanchangRow(label = "ઋતુ", value = "શરદ / હેમંત ઋતુ", detail = "ભારતીય ઋતુ ચક્ર")
        PanchangRow(label = "અયન", value = "દક્ષિણાયન", detail = "સૂર્યની ગતિ દિશા")
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Section 3: Solar & Lunar Astronomical Timings (સૂર્ય-ચંદ્ર ખગોળીય સમય)
      PanchangSectionCard(title = "સૂર્ય અને ચંદ્ર સમય") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          InfoTimingItem(
            icon = Icons.Default.WbSunny,
            title = "સૂર્યોદય",
            time = p.sunrise,
            iconColor = Color(0xFFEF6C00),
            modifier = Modifier.weight(1f)
          )
          InfoTimingItem(
            icon = Icons.Default.WbTwilight,
            title = "સૂર્યાસ્ત",
            time = p.sunset,
            iconColor = Color(0xFFD84315),
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          InfoTimingItem(
            icon = Icons.Default.Brightness3,
            title = "ચંદ્રોદય",
            time = p.moonrise,
            iconColor = Color(0xFF3F51B5),
            modifier = Modifier.weight(1f)
          )
          InfoTimingItem(
            icon = Icons.Default.NightlightRound,
            title = "ચંદ્રાસ્ત",
            time = p.moonset,
            iconColor = Color(0xFF5C6BC0),
            modifier = Modifier.weight(1f)
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Section 4: Auspicious & Inauspicious Periods (શુભ અને અશુભ સમય)
      PanchangSectionCard(title = "શુભ અને અશુભ મુહૂર્ત કાળ") {
        PanchangRow(
          label = "અભિજિત મુહૂર્ત (શ્રેષ્ઠ)",
          value = p.abhijitMuhurat,
          detail = "મધ્યાહ્ને ૨૪ મિ. પૂર્વે અને પશ્ચાત્",
          isHighlight = true
        )
        PanchangRow(
          label = "બ્રહ્મ મુહૂર્ત (સાધના કાળ)",
          value = p.brahmaMuhurat,
          detail = "સૂર્યોદયથી ૯૬ મિ. થી ૪૮ મિ. પૂર્વે"
        )
        PanchangRow(
          label = "રાહુ કાળ (અશુભ - વર્જ્ય)",
          value = p.rahuKaal,
          detail = "દિનમાનનો ૮મો ભાગ (ત્યાજ્ય)",
          isAlert = true
        )
        PanchangRow(
          label = "યમગંડ કાળ (અશુભ)",
          value = p.yamaganda,
          detail = "દિનમાન અષ્ટમ ભાગ",
          isAlert = true
        )
        PanchangRow(
          label = "ગુલિક કાળ (સામાન્ય)",
          value = p.gulikaKaal,
          detail = "શનિપુત્ર ગુલિક સમયખંડ"
        )
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun PanchangSectionCard(
  title: String,
  content: @Composable ColumnScope.() -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SaffronDark,
        modifier = Modifier.padding(bottom = 12.dp)
      )
      content()
    }
  }
}

@Composable
private fun PanchangRow(
  label: String,
  value: String,
  detail: String? = null,
  isHighlight: Boolean = false,
  isAlert: Boolean = false
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        color = when {
          isAlert -> Color(0xFFC62828)
          isHighlight -> Color(0xFF2E7D32)
          else -> MaterialTheme.colorScheme.onSurface
        }
      )
    }
    if (detail != null) {
      Text(
        text = detail,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
    HorizontalDivider(
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      thickness = 0.5.dp,
      modifier = Modifier.padding(top = 6.dp)
    )
  }
}
