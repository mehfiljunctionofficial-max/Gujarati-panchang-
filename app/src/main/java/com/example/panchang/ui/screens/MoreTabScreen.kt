package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.ui.components.CityPickerDialog
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel

data class MoreFeatureItem(
  val id: String,
  val title: String,
  val description: String,
  val icon: ImageVector,
  val color: Color
)

@Composable
fun MoreTabScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onNavigateTo: (String) -> Unit
) {
  var showCityPicker by remember { mutableStateOf(false) }

  val features = listOf(
    MoreFeatureItem("festivals", "ગુજરાતી તહેવારો", "દિવાળી, નૂતન વર્ષ, વ્રત અને ઉત્સવો", Icons.Default.Festival, Color(0xFFE65100)),
    MoreFeatureItem("muhurat", "શુભ મુહૂર્ત", "લગ્ન, ગૃહપ્રવેશ, વાહન અને મિલકત", Icons.Default.Flare, Color(0xFFFF8F00)),
    MoreFeatureItem("horoscope", "દૈનિક રાશિફળ", "૧૨ રાશિઓનું સચોટ માર્ગદર્શન", Icons.Default.AutoAwesome, Color(0xFF6A1B9A)),
    MoreFeatureItem("ai_assistant", "AI જ્યોતિષી", "ગુજરાતીમાં પંચાંગ સલાહકાર", Icons.Default.Psychology, Color(0xFFD84315)),
    MoreFeatureItem("kundali", "જન્મ કુંડળી", "ઉત્તર ભારતીય હીરા કુંડળી ચાર્ટ", Icons.Default.Window, Color(0xFF1565C0)),
    MoreFeatureItem("devotional", "આરતી અને મંત્ર", "ગણેશ, હનુમાન ચાલીસા, અંબાજી આરતી", Icons.Default.MusicNote, Color(0xFF00695C)),
    MoreFeatureItem("poster", "પોસ્ટર મેકર", "તહેવાર શુભેચ્છા કાર્ડ & વોટ્સએપ શેર", Icons.Default.Image, Color(0xFFC2185B)),
    MoreFeatureItem("settings", "સેટિંગ્સ & એડમિન", "સ્થાન, રીમાઇન્ડર્સ અને સિસ્ટમ ચકાસણી", Icons.Default.Settings, Color(0xFF455A64))
  )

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
        title = "વધુ સેવાઓ અને સુવિધાઓ",
        selectedCity = uiState.selectedCity,
        onCityClick = { showCityPicker = true }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(16.dp)
    ) {
      Text(
        text = "તમામ ધાર્મિક અને જ્યોતિષીય સેવાઓ",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 12.dp)
      )

      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        items(features) { feature ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .height(140.dp)
              .clickable { onNavigateTo(feature.id) }
              .testTag("more_feature_${feature.id}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .background(feature.color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = feature.icon,
                  contentDescription = feature.title,
                  tint = feature.color,
                  modifier = Modifier.size(24.dp)
                )
              }

              Column {
                Text(
                  text = feature.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = feature.description,
                  style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2
                )
              }
            }
          }
        }
      }
    }
  }
}
