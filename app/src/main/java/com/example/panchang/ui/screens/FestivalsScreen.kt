package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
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
import com.example.panchang.model.Festival
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FestivalsScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("બધા") }
  var selectedFestivalForDetail by remember { mutableStateOf<Festival?>(null) }

  val categories = listOf("બધા", "મુખ્ય તહેવાર", "વ્રત / ઉપવાસ", "જયંતી")

  val filteredFestivals = PanchangRepository.FESTIVALS.filter { festival ->
    val matchesSearch = festival.name.contains(searchQuery, ignoreCase = true) ||
        festival.gujaratiDate.contains(searchQuery, ignoreCase = true) ||
        festival.significance.contains(searchQuery, ignoreCase = true)
    val matchesCategory = selectedCategory == "બધા" || festival.category == selectedCategory
    matchesSearch && matchesCategory
  }

  // Festival Detail BottomSheet
  if (selectedFestivalForDetail != null) {
    val f = selectedFestivalForDetail!!
    ModalBottomSheet(
      onDismissRequest = { selectedFestivalForDetail = null },
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .background(SaffronPrimary.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Celebration, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(28.dp))
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(text = f.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = SaffronDark)
            Text(text = "${f.gujaratiDate} • ${f.gregorianDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "ધાર્મિક મહત્વ અને પૌરાણિક કથા:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = f.significance, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

        Spacer(modifier = Modifier.height(14.dp))
        Text(text = "પૂજાવિધિ અને પારંપરિક ઉત્સવ:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = f.rituals, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)

        Spacer(modifier = Modifier.height(14.dp))
        Text(text = "પાવન મંત્ર:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = SaffronPrimary))
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = SaffronPrimary.copy(alpha = 0.08f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = f.mantra,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = SaffronDark,
            modifier = Modifier.padding(12.dp)
          )
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "ગુજરાતી તહેવારો અને વ્રત",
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
      // Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("તહેવાર અથવા તિથિ શોધો (દા.ત. દિવાળી)...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SaffronPrimary) },
        trailingIcon = if (searchQuery.isNotEmpty()) {
          {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Clear, contentDescription = "સાફ કરો")
            }
          }
        } else null,
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .testTag("festival_search_bar")
      )

      // Category Chips
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(categories) { cat ->
          val isSelected = cat == selectedCategory
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = cat },
            label = { Text(cat) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = SaffronPrimary.copy(alpha = 0.2f),
              selectedLabelColor = SaffronDark
            )
          )
        }
      }

      // Festival Items List
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filteredFestivals) { festival ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedFestivalForDetail = festival }
              .testTag("festival_item_${festival.id}"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .background(
                    when (festival.category) {
                      "મુખ્ય તહેવાર" -> Color(0xFFFFE0B2)
                      "જયંતી" -> Color(0xFFE1BEE7)
                      else -> Color(0xFFC8E6C9)
                    },
                    CircleShape
                  ),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = when (festival.category) {
                    "મુખ્ય તહેવાર" -> Icons.Default.Celebration
                    "જયંતી" -> Icons.Default.Flare
                    else -> Icons.Default.Spa
                  },
                  contentDescription = null,
                  tint = when (festival.category) {
                    "મુખ્ય તહેવાર" -> SaffronDark
                    "જયંતી" -> Color(0xFF6A1B9A)
                    else -> Color(0xFF2E7D32)
                  },
                  modifier = Modifier.size(24.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = festival.name,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SaffronPrimary.copy(alpha = 0.12f)
                  ) {
                    Text(
                      text = festival.gujaratiDate,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                      color = SaffronPrimary,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = festival.gregorianDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }
    }
  }
}
