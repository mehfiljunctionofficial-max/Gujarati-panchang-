package com.example.panchang.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.model.ChoghadiyaSlot
import com.example.panchang.ui.components.ActiveChoghadiyaBanner
import com.example.panchang.ui.components.CityPickerDialog
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SaffronPrimary

@Composable
fun ChoghadiyaScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState
) {
  var showCityPicker by remember { mutableStateOf(false) }
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = દિવસ, 1 = રાત્રિ, 2 = ૨૪ કલાક (૧૬ સ્લોટ)

  val ahoratra = uiState.ahoratraChoghadiya
  val daySlots = ahoratra.daySlots
  val nightSlots = ahoratra.nightSlots
  val allSlots = ahoratra.all16Slots
  val currentMillis = System.currentTimeMillis()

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
        title = "આજના ૧૬ ચોઘડિયાં",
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
    ) {
      // 1. Live Active Choghadiya Top Banner
      Box(modifier = Modifier.padding(16.dp)) {
        ActiveChoghadiyaBanner(
          activeSlot = ahoratra.activeSlot,
          remainingMinutes = ahoratra.remainingMinutes,
          progress = ahoratra.progress,
          onViewAllClick = {}
        )
      }

      // 2. Tabs: દિવસ (૮ સ્લોટ) | રાત્રિ (૮ સ્લોટ) | ૨૪ કલાક (૧૬ સ્લોટ)
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
            color = SaffronPrimary
          )
        }
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("દિવસના (૮)", fontWeight = FontWeight.Bold)
            }
          },
          selectedContentColor = SaffronPrimary,
          unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.NightlightRound, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("રાત્રિના (૮)", fontWeight = FontWeight.Bold)
            }
          },
          selectedContentColor = SaffronPrimary,
          unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Tab(
          selected = selectedTab == 2,
          onClick = { selectedTab = 2 },
          text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Timelapse, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("અહોરાત્ર (૧૬)", fontWeight = FontWeight.Bold)
            }
          },
          selectedContentColor = SaffronPrimary,
          unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      // 3. Choghadiya List
      val displayedSlots = when (selectedTab) {
        0 -> daySlots
        1 -> nightSlots
        else -> allSlots
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(displayedSlots) { slot ->
          val isCurrent = slot.isActiveAt(currentMillis)
          ChoghadiyaSlotCard(slot = slot, isCurrent = isCurrent, currentMillis = currentMillis)
        }
      }
    }
  }
}

@Composable
fun ChoghadiyaSlotCard(
  slot: ChoghadiyaSlot,
  isCurrent: Boolean,
  currentMillis: Long
) {
  val type = slot.type

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("choghadiya_slot_${slot.slotIndex}"),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isCurrent) type.color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
    ),
    border = if (isCurrent) borderForActive(type.color) else BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Slot Number and Icon
      Box(
        modifier = Modifier
          .size(40.dp)
          .background(type.color, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "${slot.slotIndex}",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Main Details
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = type.gujaratiName,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(4.dp),
            color = type.color
          ) {
            Text(
              text = type.nature.split(" ")[0],
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }

          if (isCurrent) {
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              shape = RoundedCornerShape(4.dp),
              color = Color(0xFFEF6C00)
            ) {
              Text(
                text = "● ચાલુ",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
          text = "${slot.startTimeFormatted} થી ${slot.endTimeFormatted} • સ્વામી: ${type.ruler}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      // Auspicious Status Indicator
      val statusIcon = when (type.isAuspicious) {
        true -> Icons.Default.CheckCircle
        false -> Icons.Default.Cancel
        null -> Icons.Default.ChangeCircle
      }
      Icon(
        imageVector = statusIcon,
        contentDescription = null,
        tint = type.color,
        modifier = Modifier.size(22.dp)
      )
    }
  }
}

private fun borderForActive(color: Color): BorderStroke {
  return BorderStroke(2.dp, color)
}
