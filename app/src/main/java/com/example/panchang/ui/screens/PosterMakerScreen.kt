package com.example.panchang.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
fun PosterMakerScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  val gradientPalettes = listOf(
    listOf(Color(0xFFE65100), Color(0xFFFF8F00), Color(0xFFFFB300)),
    listOf(Color(0xFF880E4F), Color(0xFFC2185B), Color(0xFFE91E63)),
    listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF43A047)),
    listOf(Color(0xFF0D47A1), Color(0xFF1976D2), Color(0xFF42A5F5)),
    listOf(Color(0xFF4A148C), Color(0xFF7B1FA2), Color(0xFFAB47BC))
  )

  val selectedGradient = gradientPalettes[uiState.posterGradientIndex % gradientPalettes.size]
  val selectedFest = uiState.posterSelectedFestival

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "તહેવાર શુભેચ્છા પોસ્ટર મેકર",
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
        .verticalScroll(scrollState)
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Real-time Greeting Poster Card Preview
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .height(310.dp)
          .testTag("festival_poster_preview"),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(selectedGradient))
            .padding(20.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Header Top
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "॥ શ્રી ગણેશાય નમઃ ॥",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
              )
              Text(
                text = "ગુજરાતી પંચાંગ PRO",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = GoldAccent
              )
            }

            // Central Festival Title & Blessing
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "!! શુભ ${selectedFest.name} !!",
                style = MaterialTheme.typography.headlineMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 24.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "આ પાવન પર્વે આપ અને આપના પરિવાર પર સુખ, સમૃદ્ધિ અને ઉત્તમ સ્વાસ્થ્યની કૃપા બની રહે તેવી હાર્દિક શુભકામનાઓ.",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
              )
            }

            // Footer with User Name & Business
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color.Black.copy(alpha = 0.25f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .background(Color.White, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = SaffronPrimary,
                    modifier = Modifier.size(22.dp)
                  )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                  Text(
                    text = uiState.posterUserName.ifEmpty { "તમારું નામ" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                  )
                  if (uiState.posterBusinessName.isNotEmpty()) {
                    Text(
                      text = uiState.posterBusinessName,
                      style = MaterialTheme.typography.labelSmall,
                      color = GoldAccent
                    )
                  }
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // WhatsApp Share Button
      Button(
        onClick = {
          val shareText = "!! શુભ ${selectedFest.name} !!\n\nઆ પાવન પર્વે આપ અને આપના પરિવાર પર સુખ, શાંતિ અને સમૃદ્ધિની કૃપા વરસે તેવી હાર્દિક શુભકામનાઓ.\n\n- શુભેચ્છક: ${uiState.posterUserName} (${uiState.posterBusinessName})\n\nસૌજન્ય: ગુજરાતી પંચાંગ PRO"
          val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
          }
          val shareIntent = Intent.createChooser(sendIntent, "શુભેચ્છા શેર કરો")
          context.startActivity(shareIntent)
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("whatsapp_share_button"),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
        shape = RoundedCornerShape(14.dp)
      ) {
        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
        Spacer(modifier = Modifier.width(8.dp))
        Text("વોટ્સએપ અને સોશિયલ મીડિયા પર શેર કરો", fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Customization Inputs
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "પોસ્ટર વિગતો કસ્ટમાઇઝ કરો:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SaffronDark
          )

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = uiState.posterUserName,
            onValueChange = { viewModel.updatePosterUserName(it) },
            label = { Text("તમારું નામ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("poster_name_input")
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = uiState.posterBusinessName,
            onValueChange = { viewModel.updatePosterBusinessName(it) },
            label = { Text("વ્યવસાય અથવા પરિવારનું નામ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("poster_business_input")
          )

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "તહેવાર પસંદ કરો:",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
          )

          Spacer(modifier = Modifier.height(6.dp))

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            items(PanchangRepository.FESTIVALS) { fest ->
              val isSelected = fest.id == selectedFest.id
              FilterChip(
                selected = isSelected,
                onClick = { viewModel.updatePosterFestival(fest) },
                label = { Text(fest.name.split(" (")[0]) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = SaffronPrimary,
                  selectedLabelColor = Color.White
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "રંગ થીમ પસંદ કરો:",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            gradientPalettes.forEachIndexed { idx, pal ->
              val isSelected = idx == uiState.posterGradientIndex
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(Brush.verticalGradient(pal))
                  .border(
                    width = if (isSelected) 3.dp else 0.dp,
                    color = if (isSelected) Color.Black else Color.Transparent,
                    shape = CircleShape
                  )
                  .clickable { viewModel.updatePosterGradientIndex(idx) }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}
