package com.example.panchang.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary

@Composable
fun KundaliScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  var birthDate by remember { mutableStateOf("30/10/2026") }
  var birthTime by remember { mutableStateOf("10:30 AM") }
  var birthPlace by remember { mutableStateOf(uiState.selectedCity.nameGujarati) }
  val k = uiState.kundali
  val scrollState = rememberScrollState()

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "વૈદિક જન્મ કુંડળી",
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
      Text(
        text = "પરંપરાગત ઉત્તર ભારતીય હીરા (ડાયમંડ) કુંડળી",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SaffronDark
      )

      Spacer(modifier = Modifier.height(14.dp))

      // North Indian Kundali Canvas Diamond Layout
      Card(
        modifier = Modifier
          .size(310.dp)
          .testTag("north_indian_kundali_canvas"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeWidth = 2.5f
            val kundaliColor = Color(0xFFBF360C)

            // Outer Square
            drawRect(
              color = kundaliColor,
              size = size,
              style = Stroke(width = strokeWidth)
            )

            // Diagonals (Corner to Corner)
            drawLine(
              color = kundaliColor,
              start = Offset(0f, 0f),
              end = Offset(w, h),
              strokeWidth = strokeWidth
            )
            drawLine(
              color = kundaliColor,
              start = Offset(w, 0f),
              end = Offset(0f, h),
              strokeWidth = strokeWidth
            )

            // Central Diamond
            val diamondPath = Path().apply {
              moveTo(w / 2f, 0f)
              lineTo(w, h / 2f)
              lineTo(w / 2f, h)
              lineTo(0f, h / 2f)
              close()
            }
            drawPath(
              path = diamondPath,
              color = kundaliColor,
              style = Stroke(width = strokeWidth)
            )
          }

          // Labels for Houses and Planets
          // House 1 (Lagna at top center)
          Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("૧ (લગ્ન)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SaffronDark)
              Text("ચંદ્ર, ગુરુ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
            }
          }

          // House 4 (Right Diamond)
          Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("૪ (ચોથું)", fontSize = 10.sp, color = SaffronDark)
              Text("શુક્ર", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
            }
          }

          // House 7 (Bottom Diamond)
          Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("૭ (સાતમું)", fontSize = 10.sp, color = SaffronDark)
              Text("કેતુ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
            }
          }

          // House 10 (Left Diamond)
          Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("૧૦ (દશમું)", fontSize = 10.sp, color = SaffronDark)
              Text("શનિ, મંગળ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBF360C))
            }
          }

          // Center House 5 (Sun, Mercury)
          Box(modifier = Modifier.align(Alignment.Center)) {
            Text("૫: સૂર્ય, બુધ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Planetary Summary Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "જન્મ વિગતો અને ગ્રહ સ્થિતિ:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SaffronDark
          )
          Spacer(modifier = Modifier.height(8.dp))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("લગ્ન રાશિ: ${k.lagnaRashi}", fontWeight = FontWeight.SemiBold)
            Text("ચંદ્ર રાશિ: ${k.moonRashi}", fontWeight = FontWeight.SemiBold)
          }
          Spacer(modifier = Modifier.height(4.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("નક્ષત્ર: ${k.nakshatra} (ચરણ ${k.charan})")
            Text("સૂર્ય રાશિ: ${k.sunSign}")
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("જન્મ સ્થળ: ${k.birthPlace} • જન્મ સમય: ${k.birthTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Recalculate Form
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "નવી કુંડળી બનાવો:",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
          )
          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = birthDate,
            onValueChange = { birthDate = it },
            label = { Text("જન્મ તારીખ (DD/MM/YYYY)") },
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = birthTime,
            onValueChange = { birthTime = it },
            label = { Text("જન્મ સમય (દા.ત. 10:30 AM)") },
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(8.dp))

          OutlinedTextField(
            value = birthPlace,
            onValueChange = { birthPlace = it },
            label = { Text("જન્મ સ્થળ (શહેર)") },
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(14.dp))

          Button(
            onClick = {
              viewModel.calculateKundali(birthDate, birthTime, birthPlace)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
          ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("કુંડળી ગણતરી કરો", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
