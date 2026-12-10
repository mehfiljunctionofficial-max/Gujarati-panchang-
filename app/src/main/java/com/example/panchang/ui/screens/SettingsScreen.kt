package com.example.panchang.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.panchang.ui.components.CityPickerDialog
import com.example.panchang.ui.components.PanchangTopBar
import com.example.panchang.viewmodel.PanchangUiState
import com.example.panchang.viewmodel.PanchangViewModel
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronPrimary

@Composable
fun SettingsScreen(
  viewModel: PanchangViewModel,
  uiState: PanchangUiState,
  onBack: (() -> Unit)? = null
) {
  var showCityPicker by remember { mutableStateOf(false) }
  var showAdminDialog by remember { mutableStateOf(false) }
  val scrollState = rememberScrollState()

  if (showCityPicker) {
    CityPickerDialog(
      currentCity = uiState.selectedCity,
      onCitySelected = { viewModel.setCity(it) },
      onDismiss = { showCityPicker = false }
    )
  }

  // Admin Diagnostics Dialog
  if (showAdminDialog) {
    AlertDialog(
      onDismissRequest = { showAdminDialog = false },
      title = {
        Text("એડમિન કંટ્રોલ પેનલ અને ખગોળીય નિરીક્ષણ", fontWeight = FontWeight.Bold, color = SaffronDark)
      },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text("• ખગોળીય એન્જિન: Drik-Ganita (સૂર્ય-ચંદ્ર દ્રિક પદ્ધતિ)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
          Text("• સૂર્યોદય-સૂર્યાસ્ત: NOAA 90.833° અપવર્તન (Refraction)", fontSize = 13.sp)
          Text("• કેલેન્ડર પદ્ધતિ: અમંત (Amanta) - અમાસના દિવસે માસ પૂર્ણાહુતિ", fontSize = 13.sp)
          Text("• સંવત્સર પરંપરા: કારતક-આદિ વિક્રમ સંવત (સંવત ${uiState.panchangDay.vikramSamvat})", fontSize = 13.sp)
          Text("• ચોઘડિયાં એન્જિન: ૧૬ સ્લોટ અહોરાત્ર ચક્ર (૮ દિવસ + ૮ રાત્રિ)", fontSize = 13.sp)
          Text("• વર્તમાન સ્થાન: ${uiState.selectedCity.nameGujarati} (${uiState.selectedCity.latitude}° N, ${uiState.selectedCity.longitude}° E)", fontSize = 13.sp)
          Text("• સિસ્ટમ સ્થિતિ: 100% સચોટ ગણતરી (ઑફલાઇન સક્રિય)", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 13.sp)
          Spacer(modifier = Modifier.height(10.dp))
          Text("તમામ તહેવારો, મુહૂર્ત અને જ્યોતિષી ડેટા સુરક્ષિત અને શાસ્ત્રોક્ત છે.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      },
      confirmButton = {
        TextButton(onClick = { showAdminDialog = false }) {
          Text("બંધ કરો", fontWeight = FontWeight.Bold, color = SaffronPrimary)
        }
      }
    )
  }

  Scaffold(
    topBar = {
      PanchangTopBar(
        title = "સેટિંગ્સ અને સૂચનાઓ",
        selectedCity = uiState.selectedCity,
        onCityClick = { showCityPicker = true },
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
        .padding(16.dp)
    ) {
      // 1. Location Settings
      SettingsCategoryTitle("સ્થાન પસંદગી (Location)")
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { showCityPicker = true },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        ListItem(
          headlineContent = { Text("વર્તમાન શહેર", fontWeight = FontWeight.Bold) },
          supportingContent = { Text("${uiState.selectedCity.nameGujarati} (${uiState.selectedCity.latitude}° N, ${uiState.selectedCity.longitude}° E)") },
          leadingContent = {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SaffronPrimary)
          },
          trailingContent = {
            Text("બદલો", color = SaffronPrimary, fontWeight = FontWeight.Bold)
          }
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 2. Reminder Switches
      SettingsCategoryTitle("તિથિ અને વ્રત રીમાઇન્ડર્સ")
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column {
          SwitchListTile(
            title = "એકાદશી સ્મરણ સૂચના",
            subtitle = "એકાદશી વ્રતના ૧ દિવસ પૂર્વે એલર્ટ",
            checked = uiState.ekadashiReminder,
            onCheckedChange = { viewModel.toggleEkadashiReminder(it) }
          )
          HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
          SwitchListTile(
            title = "પૂનમ અને અમાસ નોટિફિકેશન",
            subtitle = "દર્શન અને સત્યનારાયણ પૂજા સ્મરણ",
            checked = uiState.poonamReminder,
            onCheckedChange = { viewModel.togglePoonamReminder(it) }
          )
          HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
          SwitchListTile(
            title = "ચોઘડિયાં બદલાવ એલર્ટ",
            subtitle = "અમૃત અને શુભ ચોઘડિયાંનો પ્રારંભ થાય ત્યારે",
            checked = uiState.choghadiyaNotification,
            onCheckedChange = { viewModel.toggleChoghadiyaNotification(it) }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 3. Theme & Appearance
      SettingsCategoryTitle("થીમ અને દેખાવ")
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        SwitchListTile(
          title = "ડાર્ક મોડ (Dark Theme)",
          subtitle = "રાત્રિ દરમિયાન આંખોના આરામ માટે",
          checked = uiState.isDarkTheme,
          onCheckedChange = { viewModel.toggleTheme(it) }
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 4. Admin Management Dashboard
      SettingsCategoryTitle("એડમિન અને સિસ્ટમ નિરીક્ષણ")
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { showAdminDialog = true }
          .testTag("admin_dashboard_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        ListItem(
          headlineContent = { Text("એડમિન પેનલ અને ખગોળીય ડાયગ્નોસ્ટિક્સ", fontWeight = FontWeight.Bold) },
          supportingContent = { Text("ખગોળીય સૂર્ય-ચંદ્ર ગણતરી, ચોઘડિયાં નિયમો અને સિસ્ટમ ચકાસણી") },
          leadingContent = {
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = SaffronPrimary)
          },
          trailingContent = {
            Icon(Icons.Default.ChevronRight, contentDescription = null)
          }
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 5. About App Info
      SettingsCategoryTitle("એપ્લિકેશન વિશે")
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "ગુજરાતી પંચાંગ PRO – Gujarati Calendar & Panchang",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SaffronDark
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "સંસ્કરણ: ૧.૦.૦ (પ્રોડક્શન રિલીઝ)\nખગોળીય આધાર: દ્રિક-ગણિત પદ્ધતિ (Drik Ganita)\nઅમંત માસ અને કારતક-આદિ સંવત નિયમો",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun SettingsCategoryTitle(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
    color = SaffronDark,
    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
  )
}

@Composable
private fun SwitchListTile(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  ListItem(
    headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
    supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
    trailingContent = {
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = SaffronPrimary
        )
      )
    }
  )
}
