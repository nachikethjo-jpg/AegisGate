package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ProfessionalBlue
import com.example.ui.theme.ProfessionalBlueContainer

@Composable
fun DlpMaskingScreen(
    viewModel: GatewayViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onNavigateBack() }

    val draftPrompt by viewModel.draftPrompt.collectAsStateWithLifecycle()
    val preview by viewModel.liveMaskingPreview.collectAsStateWithLifecycle()
    val dlpRules by viewModel.dlpRules.collectAsStateWithLifecycle()
    val pruneEnabled by viewModel.livePruneToggle.collectAsStateWithLifecycle()
    val latestInspection by viewModel.latestInspection.collectAsStateWithLifecycle()

    var showAddRuleDialog by remember { mutableStateOf(false) }

    val highlightedMaskedText = remember(preview.prunedAndMaskedText) {
        buildAnnotatedString {
            val regex = Regex("<SYNTH_[A-Z0-9_]+>")
            var cursor = 0
            val text = preview.prunedAndMaskedText
            regex.findAll(text).forEach { match ->
                if (match.range.first > cursor) {
                    append(text.substring(cursor, match.range.first))
                }
                withStyle(
                    SpanStyle(
                        color = ProfessionalBlue,
                        background = ProfessionalBlueContainer.copy(alpha = 0.7f),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(" ${match.value} ")
                }
                cursor = match.range.last + 1
            }
            if (cursor < text.length) {
                append(text.substring(cursor))
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "INLINE DLP PROXY",
                        style = MaterialTheme.typography.labelMedium,
                        color = ProfessionalBlue
                    )
                    Text(
                        text = "Real-Time Token Masking",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Pruner",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pruneEnabled) EmeraldSafe else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = pruneEnabled,
                        onCheckedChange = { viewModel.toggleLivePruner(it) },
                        modifier = Modifier.testTag("dlp_pruner_switch")
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.presets.forEach { preset ->
                    FilterChip(
                        selected = draftPrompt == preset.promptText,
                        onClick = { viewModel.applyPreset(preset) },
                        label = { Text(preset.label, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("preset_${preset.id}")
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ProfessionalBlue.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PANE A • RAW OUTBOUND INPUT",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${preview.rawTokenEstimate} tok",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = draftPrompt,
                        onValueChange = { viewModel.updateDraftPrompt(it) },
                        placeholder = { Text("Paste a prompt containing PII, PCI cards, or secrets...") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dlp_raw_prompt_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PANE B • MASKED EGRESS PAYLOAD",
                            style = MaterialTheme.typography.labelMedium,
                            color = ProfessionalBlue
                        )
                        Text(
                            text = "-${preview.tokensSavedCount} pruned",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldSafe
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, ProfessionalBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (draftPrompt.isBlank()) {
                                buildAnnotatedString { append("Waiting for prompt input...") }
                            } else {
                                highlightedMaskedText
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMonoFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(12.dp)
                                .testTag("dlp_masked_output")
                        )
                    }

                    if (preview.detectedMatches.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "LIVE REPLACEMENT MAP (${preview.detectedMatches.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = ProfessionalBlue
                            )
                            preview.detectedMatches.forEach { match ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = match.rawMatchedValue,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = CrimsonAlert,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = match.placeholderToken,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ProfessionalBlue
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.runInlineInspection() },
                        enabled = draftPrompt.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfessionalBlue,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("dlp_commit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = "Commit to Audit Vault",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Inspect & Commit to HSM Vault", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (latestInspection != null) {
            item {
                val res = latestInspection!!
                Card(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Committed",
                                tint = EmeraldSafe,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "HSM Vault Signed • ${res.executedModel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSafe
                            )
                        }
                        Text(
                            text = res.optimizationSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${res.geoNodeUsed} • ${res.hsmHash}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MASKING RULE REGISTRY",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showAddRuleDialog = true },
                    modifier = Modifier.testTag("dlp_add_rule_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add DLP rule",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Rule")
                }
            }
        }

        items(dlpRules, key = { it.id }) { rule ->
            Card(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = rule.categoryName,
                        tint = if (rule.isEnabled) ProfessionalBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rule.categoryName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${rule.syntheticPlaceholder} • ${rule.interceptedCount} hits",
                            style = MaterialTheme.typography.labelSmall,
                            color = ProfessionalBlue
                        )
                    }
                    Switch(
                        checked = rule.isEnabled,
                        onCheckedChange = { viewModel.toggleDlpRule(rule) },
                        modifier = Modifier.testTag("dlp_rule_toggle_${rule.id}")
                    )
                }
            }
        }
    }

    if (showAddRuleDialog) {
        AddDlpRuleDialog(
            onDismiss = { showAddRuleDialog = false },
            onSave = { name, framework, regex, placeholder ->
                viewModel.addCustomDlpRule(name, framework, regex, placeholder, "HIGH")
                showAddRuleDialog = false
            }
        )
    }
}

@Composable
private fun AddDlpRuleDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var framework by remember { mutableStateOf("GDPR / Custom") }
    var pattern by remember { mutableStateOf("""\bEMP-\d{6}\b""") }
    var placeholder by remember { mutableStateOf("<SYNTH_EMP_BADGE>") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom DLP Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = framework,
                    onValueChange = { framework = it },
                    label = { Text("Compliance Framework") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = pattern,
                    onValueChange = { pattern = it },
                    label = { Text("Regex Pattern") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = placeholder,
                    onValueChange = { placeholder = it },
                    label = { Text("Synthetic Placeholder") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, framework, pattern, placeholder) },
                enabled = name.isNotBlank() && pattern.isNotBlank()
            ) {
                Text("Save Rule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
