package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.data.PanchangRepository
import com.example.panchang.ui.components.*
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HomeScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onNavigateToCalendar: () -> Unit,
  onNavigateToPanchang: () -> Unit,
  onNavigateToChoghadiya: () -> Unit,
  onNavigateToFestivals: () -> Unit,
  onNavigateToMuhurat: () -> Unit,
  onNavigateToHoroscope: () -> Unit,
  onNavigateToKundali: () -> Unit,
  onNavigateToDevotional: () -> Unit,
  onNavigateToPoster: () -> Unit,
  onNavigateToAI: () -> Unit
) {
  var showCityPicker by remember { mutableStateOf(false) }
  val p = uiState.panchangDay
  val activeChoghadiya = uiState.ahoratraChoghadiya.activeSlot
  val scrollState = rememberScrollState()
  val gregorianDateStr = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("gu")).format(uiState.selectedDate.time)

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
        title = "ગુજરાતી પંચાંગ PRO",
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
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      // 1. Main Header Card with Gujarati Date & Astronomical Info
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onNavigateToPanchang() }
          .testTag("main_panchang_header_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                colors = listOf(SaffronDark, SaffronPrimary, GoldDeep)
              )
            )
            .padding(18.dp)
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
          ) {
            // Date Switcher Row
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(
                onClick = { viewModel.previousDay() },
                modifier = Modifier.size(36.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.ChevronLeft,
                  contentDescription = "પાછલો દિવસ",
                  tint = Color.White
                )
              }

              Text(
                text = gregorianDateStr,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
              )

              IconButton(
                onClick = { viewModel.nextDay() },
                modifier = Modifier.size(36.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.ChevronRight,
                  contentDescription = "આગામી દિવસ",
                  tint = Color.White
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Full Gujarati date
            Text(
              text = p.fullGujaratiDate,
              style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
              ),
              color = Color.White,
              textAlign = TextAlign.Center
            )

            Text(
              text = "અમંત પરંપરા • ${p.dayOfWeekGujarati}",
              style = MaterialTheme.typography.labelMedium,
              color = GoldAccent
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.25f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // 4 Key Badges: Tithi, Nakshatra, Yoga, Karana
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly
            ) {
              QuickPanchangBadge(
                title = "તિથિ",
                value = "${p.paksha} ${p.tithiName.split(" ")[0]}",
                modifier = Modifier.weight(1f)
              )
              QuickPanchangBadge(
                title = "નક્ષત્ર",
                value = p.nakshatraName,
                modifier = Modifier.weight(1f)
              )
              QuickPanchangBadge(
                title = "યોગ",
                value = p.yogaName,
                modifier = Modifier.weight(1f)
              )
              QuickPanchangBadge(
                title = "કરણ",
                value = p.karanaName.split(" ")[0],
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 2. Active Choghadiya Banner with real-time countdown
      ActiveChoghadiyaBanner(
        activeSlot = activeChoghadiya,
        remainingMinutes = uiState.ahoratraChoghadiya.remainingMinutes,
        progress = uiState.ahoratraChoghadiya.progress,
        onViewAllClick = onNavigateToChoghadiya
      )

      Spacer(modifier = Modifier.height(14.dp))

      // 3. Sunrise, Sunset, Moonrise, Moonset Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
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

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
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
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 4. Rahu Kaal & Abhijit Muhurat Highlights
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Card(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = null,
                tint = Color(0xFFC62828),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "રાહુ કાળ (અશુભ)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFC62828)
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = p.rahuKaal,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFFB71C1C)
            )
          }
        }

        Card(
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Stars,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "અભિજિત મુહૂર્ત",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF2E7D32)
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = p.abhijitMuhurat,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFF1B5E20)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 5. Upcoming Festival Banner
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onNavigateToFestivals() }
          .testTag("upcoming_festival_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .background(Color(0xFFFFA000), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Celebration,
              contentDescription = null,
              tint = Color.White
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "આગામી તહેવાર: દિવાળી અને નૂતન વર્ષ",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFF5D4037)
            )
            Text(
              text = "આસો વદ અમાસ • શ્રી મહાલક્ષ્મી પૂજન અને દીપોત્સવ",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF795548)
            )
          }
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = Color(0xFFFFA000),
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 6. Quick Features Services Grid
      Text(
        text = "પંચાંગ સેવાઓ અને વિશેષતાઓ",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(vertical = 4.dp)
      )

      val services = listOf(
        QuickService("ચોઘડિયાં", "૧૬ સ્લોટ", Icons.Default.AccessTime, Color(0xFF2E7D32), onNavigateToChoghadiya),
        QuickService("કેલેન્ડર", "માસિક ગ્રીડ", Icons.Default.CalendarMonth, Color(0xFFD84315), onNavigateToCalendar),
        QuickService("તહેવારો", "વ્રત યાદી", Icons.Default.Festival, Color(0xFFE65100), onNavigateToFestivals),
        QuickService("શુભ મુહૂર્ત", "લગ્ન/વાહન", Icons.Default.Flare, Color(0xFFFF8F00), onNavigateToMuhurat),
        QuickService("રાશિફળ", "૧૨ રાશિઓ", Icons.Default.AutoAwesome, Color(0xFF6A1B9A), onNavigateToHoroscope),
        QuickService("જન્મ કુંડળી", "હીરા આકાર", Icons.Default.Window, Color(0xFF1565C0), onNavigateToKundali),
        QuickService("આરતી સંગ્રહ", "ચાલીસા/મંત્ર", Icons.Default.MusicNote, Color(0xFF00695C), onNavigateToDevotional),
        QuickService("પોસ્ટર મેકર", "વોટ્સએપ શેર", Icons.Default.Image, Color(0xFFC2185B), onNavigateToPoster),
        QuickService("AI જ્યોતિષી", "ગુજરાતી ચેટ", Icons.Default.Psychology, Color(0xFFD84315), onNavigateToAI)
      )

      Column(modifier = Modifier.fillMaxWidth()) {
        for (rowItems in services.chunked(3)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            for (service in rowItems) {
              QuickServiceCard(
                service = service,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

private data class QuickService(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val color: Color,
  val onClick: () -> Unit
)

@Composable
private fun QuickServiceCard(
  service: QuickService,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .clickable { service.onClick() }
      .testTag("service_card_${service.title}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(42.dp)
          .background(service.color.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = service.icon,
          contentDescription = service.title,
          tint = service.color,
          modifier = Modifier.size(24.dp)
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = service.title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Text(
        text = service.subtitle,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
    }
  }
}
