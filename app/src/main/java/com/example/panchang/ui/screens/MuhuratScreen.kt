package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.panchang.data.PanchangRepository
import com.example.panchang.model.MuhuratCategory
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary

@Composable
fun MuhuratScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  var selectedCategory by remember { mutableStateOf(MuhuratCategory.MARRIAGE) }
  val categories = MuhuratCategory.values().toList()

  val items = PanchangRepository.MUHURATS.filter { it.category == selectedCategory }

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "શુભ મુહૂર્ત સંગ્રહ",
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
      // Scrollable Tabs
      ScrollableTabRow(
        selectedTabIndex = categories.indexOf(selectedCategory),
        containerColor = MaterialTheme.colorScheme.surface,
        indicator = { tabPositions ->
          TabRowDefaults.SecondaryIndicator(
            Modifier.tabIndicatorOffset(tabPositions[categories.indexOf(selectedCategory)]),
            color = SaffronPrimary
          )
        },
        edgePadding = 16.dp
      ) {
        categories.forEach { cat ->
          val isSelected = cat == selectedCategory
          Tab(
            selected = isSelected,
            onClick = { selectedCategory = cat },
            text = {
              Text(
                text = cat.gujaratiName,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 14.sp
              )
            },
            selectedContentColor = SaffronPrimary,
            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Muhurat list
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(items) { item ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("muhurat_card_${item.dateTitle}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = item.dateTitle,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = SaffronDark
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = Color(0xFFE8F5E9)
                ) {
                  Text(
                    text = "શુભ મુહૂર્ત",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.AccessTime,
                  contentDescription = null,
                  tint = SaffronPrimary,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = item.auspiciousTime,
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface
                )
              }

              Spacer(modifier = Modifier.height(6.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
              ) {
                Text(
                  text = "તિથિ: ${item.tithi}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "નક્ષત્ર: ${item.nakshatra}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Spacer(modifier = Modifier.height(8.dp))
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
              Spacer(modifier = Modifier.height(8.dp))

              Text(
                text = "વિશેષતા: ${item.significance}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }
    }
  }
}
