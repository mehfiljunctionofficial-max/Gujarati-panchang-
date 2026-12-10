package com.example.panchang.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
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
fun DevotionalScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  val selectedIndex = uiState.selectedAartiIndex
  val currentItem = PanchangRepository.DEVOTIONALS[selectedIndex]
  val scrollState = rememberScrollState()

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "આરતી, ચાલીસા અને મંત્ર",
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
      // Horizontal Aartis List Selector
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        itemsIndexed(PanchangRepository.DEVOTIONALS) { index, item ->
          val isSelected = index == selectedIndex
          FilterChip(
            selected = isSelected,
            onClick = { viewModel.selectAarti(index) },
            label = {
              Text(
                text = item.title.split(" (")[0],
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

      // Font size & Audio tools bar
      Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "અક્ષર કદ:",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
              onClick = { viewModel.decreaseFontSize() },
              modifier = Modifier.size(32.dp)
            ) {
              Icon(Icons.Default.TextDecrease, contentDescription = "ફોન્ટ નાના કરો")
            }
            Text(
              text = "${uiState.devotionalFontSize.toInt()}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            IconButton(
              onClick = { viewModel.increaseFontSize() },
              modifier = Modifier.size(32.dp)
            ) {
              Icon(Icons.Default.TextIncrease, contentDescription = "ફોન્ટ મોટા કરો")
            }
          }

          // Devotional Audio / Temple Chime Simulator
          Button(
            onClick = { viewModel.toggleAudio() },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (uiState.isAudioPlaying) Color(0xFFC62828) else SaffronPrimary
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            modifier = Modifier.testTag("audio_toggle_button")
          ) {
            Icon(
              imageVector = if (uiState.isAudioPlaying) Icons.Default.Pause else Icons.Default.MusicNote,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (uiState.isAudioPlaying) "બંધ કરો" else "ધૂન શરૂ",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      // Main Devotional Text Reader
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .verticalScroll(scrollState)
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = currentItem.title,
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            color = SaffronDark
          ),
          textAlign = TextAlign.Center
        )

        Text(
          text = "ઈષ્ટદેવ: ${currentItem.deity} • પ્રકાર: ${currentItem.category}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        HorizontalDivider(modifier = Modifier.width(120.dp), color = GoldAccent, thickness = 2.dp)
        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = currentItem.lyrics,
          style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = uiState.devotionalFontSize.sp,
            lineHeight = (uiState.devotionalFontSize * 1.6f).sp,
            fontWeight = FontWeight.Medium
          ),
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Significance note
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text("ધાર્મિક ફળશ્રુતિ:", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF5D4037))
              Text(currentItem.meaning, style = MaterialTheme.typography.bodySmall, color = Color(0xFF795548))
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}
