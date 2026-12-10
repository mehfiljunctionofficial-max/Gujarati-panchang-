package com.example.panchang.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.panchang.model.ChoghadiyaSlot
import com.example.panchang.model.CityLocation
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanchangTopBar(
  title: String,
  selectedCity: CityLocation,
  onCityClick: () -> Unit,
  onResetToday: (() -> Unit)? = null,
  navigationIcon: (@Composable () -> Unit)? = null
) {
  TopAppBar(
    title = {
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
          color = Color.White
        )
      }
    },
    navigationIcon = navigationIcon ?: {},
    actions = {
      // City selection button
      Surface(
        onClick = onCityClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.2f),
        modifier = Modifier
          .padding(end = 8.dp)
          .testTag("city_selector_chip")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "શહેર પસંદ કરો",
            tint = GoldAccent,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = selectedCity.nameGujarati,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
        }
      }

      if (onResetToday != null) {
        IconButton(
          onClick = onResetToday,
          modifier = Modifier.testTag("today_button")
        ) {
          Icon(
            imageVector = Icons.Default.Today,
            contentDescription = "આજની તારીખ",
            tint = Color.White
          )
        }
      }
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = SaffronPrimary,
      titleContentColor = Color.White,
      actionIconContentColor = Color.White
    )
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerDialog(
  currentCity: CityLocation,
  onCitySelected: (CityLocation) -> Unit,
  onDismiss: () -> Unit
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
      Text(
        text = "તમારું શહેર પસંદ કરો",
        style = MaterialTheme.typography.titleLarge,
        color = SaffronDark,
        modifier = Modifier.padding(bottom = 4.dp)
      )
      Text(
        text = "સ્થાનિક અક્ષાંશ-રેખાંશ અનુસાર સૂર્યોદય, સૂર્યાસ્ત અને ચોઘડિયાં સમય ગણાશે",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 16.dp)
      )

      PanchangRepository.CITIES.forEach { city ->
        val isSelected = city.id == currentCity.id
        ListItem(
          headlineContent = {
            Text(
              text = "${city.nameGujarati} (${city.nameEnglish})",
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
              color = if (isSelected) SaffronPrimary else MaterialTheme.colorScheme.onSurface
            )
          },
          supportingContent = {
            Text("${city.state} • અક્ષાંશ: ${city.latitude}° ઉત્તર, રેખાંશ: ${city.longitude}° પૂર્વ")
          },
          leadingContent = {
            Icon(
              imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.LocationCity,
              contentDescription = null,
              tint = if (isSelected) SaffronPrimary else MaterialTheme.colorScheme.outline
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              onCitySelected(city)
              onDismiss()
            }
        )
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun QuickPanchangBadge(
  title: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White.copy(alpha = 0.8f)
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = Color.White,
      textAlign = TextAlign.Center
    )
  }
}

@Composable
fun ActiveChoghadiyaBanner(
  activeSlot: ChoghadiyaSlot,
  remainingMinutes: Int,
  progress: Float,
  onViewAllClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .clickable { onViewAllClick() }
      .testTag("active_choghadiya_card"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = activeSlot.type.color)
  ) {
    Column(
      modifier = Modifier.padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (activeSlot.isDay) Icons.Default.WbSunny else Icons.Default.NightlightRound,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (activeSlot.isDay) "દિવસનું ચોઘડિયું (#${activeSlot.slotIndex})" else "રાત્રિનું ચોઘડિયું (#${activeSlot.slotIndex})",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White.copy(alpha = 0.25f)
        ) {
          Text(
            text = "સક્રિય • $remainingMinutes મિ. બાકી",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "${activeSlot.type.gujaratiName} (${activeSlot.type.nature})",
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
        color = Color.White
      )

      Spacer(modifier = Modifier.height(2.dp))

      Text(
        text = "સ્વામી: ${activeSlot.type.ruler} • ${activeSlot.startTimeFormatted} થી ${activeSlot.endTimeFormatted}",
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.9f)
      )

      Spacer(modifier = Modifier.height(10.dp))

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = GoldAccent,
        trackColor = Color.White.copy(alpha = 0.3f),
      )
    }
  }
}

@Composable
fun InfoTimingItem(
  icon: ImageVector,
  title: String,
  time: String,
  iconColor: Color,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .background(iconColor.copy(alpha = 0.12f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconColor,
        modifier = Modifier.size(20.dp)
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = time,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
