package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.astronomy.AstroCalculator
import com.example.panchang.model.PanchangDay
import com.example.panchang.ui.components.CityPickerDialog
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onNavigateToPanchang: () -> Unit
) {
  var showCityPicker by remember { mutableStateOf(false) }
  var currentMonthCalendar by remember { mutableStateOf((uiState.selectedDate.clone() as Calendar)) }
  var selectedDayDetails by remember { mutableStateOf<PanchangDay?>(null) }

  val daysInMonth = currentMonthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
  val firstDayOfWeek = (currentMonthCalendar.clone() as Calendar).apply {
    set(Calendar.DAY_OF_MONTH, 1)
  }.get(Calendar.DAY_OF_WEEK) // 1 = Sunday, 2 = Monday, ...

  val monthHeaderFormat = SimpleDateFormat("MMMM yyyy", Locale("gu"))
  val currentMonthTitle = monthHeaderFormat.format(currentMonthCalendar.time)

  // Current selected day's Gujarati Panchang month & samvat
  val p = uiState.panchangDay

  if (showCityPicker) {
    CityPickerDialog(
      currentCity = uiState.selectedCity,
      onCitySelected = { viewModel.setCity(it) },
      onDismiss = { showCityPicker = false }
    )
  }

  // Selected date details bottom sheet
  if (selectedDayDetails != null) {
    val dayInfo = selectedDayDetails!!
    ModalBottomSheet(
      onDismissRequest = { selectedDayDetails = null },
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = dayInfo.fullGujaratiDate,
            style = MaterialTheme.typography.titleLarge.copy(color = SaffronDark, fontWeight = FontWeight.Bold)
          )
        }
        Text(
          text = "${dayInfo.day}/${dayInfo.month}/${dayInfo.year} • ${dayInfo.dayOfWeekGujarati}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("તિથિ:", fontWeight = FontWeight.SemiBold)
          Text("${dayInfo.paksha} ${dayInfo.tithiName} (સમાપ્તિ: ${dayInfo.tithiEndTime})", color = SaffronPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("નક્ષત્ર:", fontWeight = FontWeight.SemiBold)
          Text("${dayInfo.nakshatraName} (સુધી: ${dayInfo.nakshatraEndTime})")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("યોગ અને કરણ:", fontWeight = FontWeight.SemiBold)
          Text("${dayInfo.yogaName} • ${dayInfo.karanaName}")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("સૂર્યોદય - સૂર્યાસ્ત:", fontWeight = FontWeight.SemiBold)
          Text("${dayInfo.sunrise} - ${dayInfo.sunset}")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("રાહુ કાળ:", fontWeight = FontWeight.SemiBold)
          Text(dayInfo.rahuKaal, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("અભિજિત મુહૂર્ત:", fontWeight = FontWeight.SemiBold)
          Text(dayInfo.abhijitMuhurat, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
          onClick = {
            val targetCal = Calendar.getInstance().apply {
              set(dayInfo.year, dayInfo.month - 1, dayInfo.day)
            }
            viewModel.setDate(targetCal)
            selectedDayDetails = null
            onNavigateToPanchang()
          },
          modifier = Modifier.fillMaxWidth(),
          colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
        ) {
          Text("સંપૂર્ણ દૈનિક પંચાંગ જુઓ", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "ગુજરાતી કેલેન્ડર",
        selectedCity = uiState.selectedCity,
        onCityClick = { showCityPicker = true },
        onResetToday = {
          currentMonthCalendar = Calendar.getInstance()
          viewModel.resetToToday()
        }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      // Month & Year Controller Bar
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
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
          IconButton(
            onClick = {
              currentMonthCalendar = (currentMonthCalendar.clone() as Calendar).apply {
                add(Calendar.MONTH, -1)
              }
            }
          ) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "પાછલો મહિનો", tint = SaffronPrimary)
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = currentMonthTitle,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SaffronDark
            )
            Text(
              text = "${p.monthName} માસ • વિક્રમ સંવત ${p.vikramSamvat}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          IconButton(
            onClick = {
              currentMonthCalendar = (currentMonthCalendar.clone() as Calendar).apply {
                add(Calendar.MONTH, 1)
              }
            }
          ) {
            Icon(Icons.Default.ChevronRight, contentDescription = "આગામી મહિનો", tint = SaffronPrimary)
          }
        }
      }

      // Gujarati Weekday Header: રવિ, સોમ, મંગળ, બુધ, ગુરુ, શુક્ર, શનિ
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(SaffronPrimary.copy(alpha = 0.08f))
          .padding(vertical = 8.dp)
      ) {
        val days = listOf("રવિ", "સોમ", "મંગળ", "બુધ", "ગુરુ", "શુક્ર", "શનિ")
        days.forEachIndexed { idx, day ->
          Text(
            text = day,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (idx == 0) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
          )
        }
      }

      // Calendar Grid
      LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(horizontal = 8.dp, vertical = 6.dp)
      ) {
        // Empty cells before the 1st of month
        val leadingBlanks = firstDayOfWeek - 1
        items(leadingBlanks) {
          Box(modifier = Modifier.aspectRatio(0.85f))
        }

        // Days of current month
        items(daysInMonth) { dayIndex ->
          val dayNum = dayIndex + 1
          val cellCal = (currentMonthCalendar.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, dayNum)
          }
          val todayCal = Calendar.getInstance()
          val isToday = cellCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
              cellCal.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH) &&
              cellCal.get(Calendar.DAY_OF_MONTH) == todayCal.get(Calendar.DAY_OF_MONTH)

          val isSelectedDate = cellCal.get(Calendar.YEAR) == uiState.selectedDate.get(Calendar.YEAR) &&
              cellCal.get(Calendar.MONTH) == uiState.selectedDate.get(Calendar.MONTH) &&
              cellCal.get(Calendar.DAY_OF_MONTH) == uiState.selectedDate.get(Calendar.DAY_OF_MONTH)

          val dayPanchang = AstroCalculator.calculatePanchang(cellCal, uiState.selectedCity)
          val tithiShort = dayPanchang.tithiName.split(" ")[0]

          val isPoonam = dayPanchang.isPoonam
          val isAmas = dayPanchang.isAmas
          val isEkadashi = dayPanchang.isEkadashi

          Card(
            modifier = Modifier
              .aspectRatio(0.85f)
              .padding(2.dp)
              .clickable {
                viewModel.setDate(cellCal)
                selectedDayDetails = dayPanchang
              }
              .testTag("calendar_day_$dayNum"),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
              containerColor = when {
                isSelectedDate -> SaffronLight.copy(alpha = 0.5f)
                isToday -> SaffronPrimary.copy(alpha = 0.15f)
                isPoonam -> Color(0xFFFFF9C4)
                isAmas -> Color(0xFFECEFF1)
                else -> MaterialTheme.colorScheme.surface
              }
            ),
            border = if (isToday) borderHighlight() else null
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "$dayNum",
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = if (isToday || isSelectedDate) FontWeight.Bold else FontWeight.Medium,
                  fontSize = 15.sp
                ),
                color = if (cellCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
              )

              // Tithi and Paksha indicator
              Text(
                text = "${dayPanchang.paksha} $tithiShort",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = SaffronDark,
                maxLines = 1
              )

              // Special Badges (Poonam, Amas, Ekadashi)
              when {
                isPoonam -> {
                  Surface(
                    shape = RoundedCornerShape(3.dp),
                    color = Color(0xFFFFB300),
                    modifier = Modifier.padding(bottom = 1.dp)
                  ) {
                    Text(
                      text = "પૂનમ",
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                    )
                  }
                }
                isAmas -> {
                  Surface(
                    shape = RoundedCornerShape(3.dp),
                    color = Color(0xFF546E7A),
                    modifier = Modifier.padding(bottom = 1.dp)
                  ) {
                    Text(
                      text = "અમાસ",
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                    )
                  }
                }
                isEkadashi -> {
                  Surface(
                    shape = RoundedCornerShape(3.dp),
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(bottom = 1.dp)
                  ) {
                    Text(
                      text = "એકાદશી",
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                    )
                  }
                }
                else -> Spacer(modifier = Modifier.height(8.dp))
              }
            }
          }
        }
      }

      // Legend Bar
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          LegendBadge(color = Color(0xFFFFB300), label = "પૂનમ")
          LegendBadge(color = Color(0xFF546E7A), label = "અમાસ")
          LegendBadge(color = Color(0xFF2E7D32), label = "એકાદશી")
          LegendBadge(color = SaffronPrimary, label = "આજનો દિવસ")
        }
      }
    }
  }
}

@Composable
private fun borderHighlight(): androidx.compose.foundation.BorderStroke {
  return androidx.compose.foundation.BorderStroke(1.5.dp, SaffronPrimary)
}

@Composable
private fun LegendBadge(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(10.dp)
        .background(color, CircleShape)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(text = label, style = MaterialTheme.typography.labelSmall)
  }
}
