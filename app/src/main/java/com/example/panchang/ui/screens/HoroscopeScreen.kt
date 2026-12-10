package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.panchang.data.PanchangRepository
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary

@Composable
fun HoroscopeScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  var selectedZodiacIndex by remember { mutableIntStateOf(0) }
  val activeZodiac = PanchangRepository.ZODIAC_SIGNS[selectedZodiacIndex]
  val scrollState = rememberScrollState()

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "દૈનિક રાશિફળ (૧૨ રાશિ)",
        selectedCity = uiState.selectedCity,
        onCityClick = {},
        navigationIcon = if (onBack != null) {
          {
            IconButton(onClick = onBack) {
              Icon(Icons.Default.ArrowBack, contentDescription = "પાછળ જાઓ", tint = Color.White)
            }
          }
        } else null
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      // 12 Zodiac selector chip row
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        itemsIndexed(PanchangRepository.ZODIAC_SIGNS) { index, sign ->
          val isSelected = index == selectedZodiacIndex
          FilterChip(
            selected = isSelected,
            onClick = { selectedZodiacIndex = index },
            label = {
              Text(
                text = "${sign.symbol} ${sign.nameGujarati}",
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = SaffronPrimary,
              selectedLabelColor = Color.White
            )
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .verticalScroll(scrollState)
          .padding(16.dp)
      ) {
        // Main Zodiac Card
        Card(
          modifier = Modifier.fillMaxWidth().testTag("zodiac_main_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = activeZodiac.symbol,
                  fontSize = 32.sp,
                  modifier = Modifier.padding(end = 8.dp)
                )
                Column {
                  Text(
                    text = "${activeZodiac.nameGujarati} (${activeZodiac.nameEnglish})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = SaffronDark
                  )
                  Text(
                    text = "સ્વામી: ${activeZodiac.lord} • તત્વ: ${activeZodiac.element}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "આજનું સામાન્ય ભવિષ્યફળ:",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = activeZodiac.dailyGuidance,
              style = MaterialTheme.typography.bodyMedium,
              lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lucky Color and Number
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF3E5F5),
                modifier = Modifier.weight(1f).padding(end = 6.dp)
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Text("શુભ રંગ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF7B1FA2))
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(activeZodiac.luckyColor, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
                }
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFE0F2F1),
                modifier = Modifier.weight(1f).padding(start = 6.dp)
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Text("શુભ અંક", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00796B))
                  Spacer(modifier = Modifier.height(2.dp))
                  Text("${activeZodiac.luckyNumber}", fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Love / Career / Health Cards
        HoroscopeAspectCard(
          icon = Icons.Default.Favorite,
          title = "પ્રેમ અને દાંપત્ય જીવન",
          content = activeZodiac.loveGuidance,
          iconColor = Color(0xFFE91E63)
        )

        Spacer(modifier = Modifier.height(10.dp))

        HoroscopeAspectCard(
          icon = Icons.Default.Work,
          title = "કારકિર્દી અને વ્યવસાય",
          content = activeZodiac.careerGuidance,
          iconColor = Color(0xFF1976D2)
        )

        Spacer(modifier = Modifier.height(10.dp))

        HoroscopeAspectCard(
          icon = Icons.Default.HealthAndSafety,
          title = "આરોગ્ય અને સુખાકારી",
          content = activeZodiac.healthGuidance,
          iconColor = Color(0xFF388E3C)
        )

        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun HoroscopeAspectCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  content: String,
  iconColor: Color
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.Top
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .background(iconColor.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
      }
    }
  }
}
