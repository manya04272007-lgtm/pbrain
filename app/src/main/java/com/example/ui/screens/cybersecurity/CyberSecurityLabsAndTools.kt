package com.example.ui.screens.cybersecurity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel
import kotlin.math.roundToInt

@Composable
fun CyberCryptographyTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_crypto_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      CyberSectionCard {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Default.Lock, contentDescription = null, tint = CyberAccentPrimary)
          Text(
            text = "Safe Interactive Cryptography Workbench",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
        }
        OutlinedTextField(
          value = uiState.cryptoInput,
          onValueChange = viewModel::updateCryptoInput,
          label = { Text("Plaintext Input") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_crypto_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = uiState.cryptoHashAlgorithm == "SHA-256",
            onClick = { viewModel.selectHashAlgorithm("SHA-256") },
            label = { Text("SHA-256") }
          )
          FilterChip(
            selected = uiState.cryptoHashAlgorithm == "SHA-512",
            onClick = { viewModel.selectHashAlgorithm("SHA-512") },
            label = { Text("SHA-512") }
          )
        }
        CyberCodeBox(
          code = "${uiState.cryptoHashAlgorithm} Hex Digest:\n${uiState.cryptoHashHex}",
          label = "Cryptographic Digest",
          modifier = Modifier.testTag("cyber_crypto_hash_output")
        )
        CyberCodeBox(
          code = "Base64 Encoded (Encoding ≠ Encryption):\n${uiState.cryptoBase64Encoded}",
          label = "Base64 Encoding",
          modifier = Modifier.testTag("cyber_crypto_b64_output")
        )
        OutlinedTextField(
          value = uiState.cryptoBase64DecodeInput,
          onValueChange = viewModel::updateBase64DecodeInput,
          label = { Text("Decode Base64 Text") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_crypto_b64_decode_input")
        )
        if (uiState.cryptoBase64DecodeInput.isNotBlank()) {
          Text(
            text = "Decoded UTF-8: ${uiState.cryptoBase64Decoded}",
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = CyberAccentBlue,
            modifier = Modifier.testTag("cyber_crypto_b64_decoded_text")
          )
        }

        Text(
          text = "Classical Caesar Cipher Shift (+${uiState.cryptoCaesarShift}) — Educational Only:",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold
        )
        Slider(
          value = uiState.cryptoCaesarShift.toFloat(),
          onValueChange = { viewModel.updateCaesarShift(it.roundToInt()) },
          valueRange = 1f..25f,
          steps = 23
        )
        Text(
          text = "Shifted: ${uiState.cryptoCaesarOutput}",
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          modifier = Modifier.testTag("cyber_crypto_caesar_output")
        )
      }
    }

    item {
      CyberSectionCard {
        Text(
          text = "Password Strength & Entropy Estimator",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
          value = uiState.passwordCheckInput,
          onValueChange = viewModel::updatePasswordCheckInput,
          label = { Text("Sample Passphrase to Evaluate") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_password_input")
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Strength: ${uiState.passwordStrengthLabel}",
            fontWeight = FontWeight.Bold,
            color = CyberAccentPrimary
          )
          Text(
            text = "~${uiState.passwordEntropyBits} bits entropy",
            color = CyberAccentBlue,
            fontWeight = FontWeight.SemiBold
          )
        }
        Text(
          text = uiState.passwordFeedback,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    items(viewModel.cryptoConcepts, key = { it.id }) { concept ->
      val isDone = uiState.progress.completedCryptoIds.contains(concept.id)
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = concept.category, style = MaterialTheme.typography.labelSmall, color = CyberAccentViolet, fontWeight = FontWeight.Bold)
          CyberLevelBadge(concept.level)
        }
        Text(text = concept.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(text = concept.summary, style = MaterialTheme.typography.bodySmall)
        concept.strengths.forEach { s ->
          Text(text = "✓ $s", style = MaterialTheme.typography.bodySmall, color = CyberSuccessGreen)
        }
        concept.pitfallsToAvoid.forEach { p ->
          Text(text = "⚠ $p", style = MaterialTheme.typography.bodySmall, color = CyberWarnAmber)
        }
        CyberCodeBox(code = concept.sampleUsage, label = "Secure Usage")
        OutlinedButton(
          onClick = { viewModel.toggleCryptoCompleted(concept.id) },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_crypto_done_${concept.id}")
        ) {
          Text(if (isDone) "Completed ✓" else "Mark Crypto Topic Complete")
        }
      }
    }
  }
}

@Composable
fun CyberPracticeTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  CyberPracticeUpgradeTab(
    viewModel = viewModel,
    uiState = uiState
  )
}
