package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.RoutingRuleEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ProfessionalBlue
import java.util.Locale

@Composable
fun SmartRoutingScreen(
    viewModel: SmartRoutingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onNavigateBack() }

    val mappings by viewModel.filteredMappings.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedTierFilter.collectAsStateWithLifecycle()
    val summary by viewModel.matrixSummary.collectAsStateWithLifecycle()

    var editingRule by remember { mutableStateOf<RoutingRuleEntity?>(null) }
    var showAddRoleDialog by remember { mutableStateOf(false) }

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
                        text = "RBAC MODEL ROUTING MATRIX",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSafe
                    )
                    Text(
                        text = "Smart Routing & Caps",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${summary.totalGroups} groups • ${summary.smartDowngradedCount} downgraded • ${summary.trippedCircuitBreakers} tripped",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddRoleDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSafe,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.testTag("routing_add_role_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add employee role",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Role")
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
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { viewModel.setTierFilter(null) },
                    label = { Text("All (${summary.totalGroups})") },
                    modifier = Modifier.testTag("tier_filter_all")
                )
                AiModelTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedFilter == tier,
                        onClick = { viewModel.setTierFilter(tier) },
                        label = { Text(tier.displayLabel) },
                        modifier = Modifier.testTag("tier_filter_${tier.name}")
                    )
                }
            }
        }

        items(mappings, key = { it.entity.id }) { mapping ->
            val rule = mapping.entity
            val isTripped = rule.circuitBreakerState == "TRIPPED"
            val usageFraction = (rule.budgetUsagePercent / 100f).coerceIn(0f, 1f)
            val statusColor = when {
                isTripped -> CrimsonAlert
                rule.isOverSmartRouteThreshold -> AmberWarning
                rule.isInWarningZone -> ProfessionalBlue
                else -> EmeraldSafe
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.groupName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${rule.roleCode} • ${mapping.tier.displayLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ProfessionalBlue
                            )
                            Text(
                                text = "${rule.idpSource} • ${rule.geoRingFence}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { editingRule = rule },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("edit_rule_${rule.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit limits",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limits", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.3f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "PRIMARY ROUTE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = rule.primaryModel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.3f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "FALLBACK (${rule.downgradeThresholdPercent}%+)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = rule.fallbackModel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberWarning
                                )
                            }
                        }
                    }

                    Text(
                        text = mapping.activeVerdict,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "CAP UTILIZATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "$%,.0f / $%,.0f (%.1f%%)",
                                    rule.currentSpendUsd,
                                    rule.monthlyBudgetCapUsd,
                                    rule.budgetUsagePercent
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = statusColor
                            )
                        }
                        LinearProgressIndicator(
                            progress = { usageFraction },
                            color = statusColor,
                            trackColor = ObsidianSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(45 to "45%", 84 to "84%", 97 to "97%").forEach { (pct, label) ->
                            OutlinedButton(
                                onClick = { viewModel.simulateSpendPercent(rule, pct) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sim_${rule.id}_$pct")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Button(
                            onClick = { viewModel.toggleCircuitBreaker(rule) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isTripped) CrimsonAlert else ObsidianSurfaceElevated,
                                contentColor = if (isTripped) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("circuit_breaker_${rule.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Circuit breaker",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isTripped) "Resume" else "Pause",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }

    editingRule?.let { target ->
        EditLimitsDialog(
            rule = target,
            onDismiss = { editingRule = null },
            onSave = { tier, cap, tpm, warn, down ->
                viewModel.updateRolePolicy(target, tier, cap, tpm, warn, down)
                editingRule = null
            }
        )
    }

    if (showAddRoleDialog) {
        AddRoleDialog(
            onDismiss = { showAddRoleDialog = false },
            onSave = { group, code, tier, cap, tpm, geo ->
                viewModel.addRoleMapping(group, code, tier, cap, tpm, geo)
                showAddRoleDialog = false
            }
        )
    }
}

@Composable
private fun EditLimitsDialog(
    rule: RoutingRuleEntity,
    onDismiss: () -> Unit,
    onSave: (AiModelTier, Double, Int, Int, Int) -> Unit
) {
    var selectedTier by remember { mutableStateOf(AiModelTier.fromCode(rule.modelTier)) }
    var capText by remember { mutableStateOf(rule.monthlyBudgetCapUsd.toInt().toString()) }
    var tpmText by remember { mutableStateOf(rule.tpmLimit.toString()) }
    var warnText by remember { mutableStateOf(rule.warningThresholdPercent.toString()) }
    var downText by remember { mutableStateOf(rule.downgradeThresholdPercent.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${rule.groupName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiModelTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.displayLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = capText,
                    onValueChange = { capText = it.filter(Char::isDigit) },
                    label = { Text("Monthly Cap (USD)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = tpmText,
                    onValueChange = { tpmText = it.filter(Char::isDigit) },
                    label = { Text("TPM Limit") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = warnText,
                        onValueChange = { warnText = it.filter(Char::isDigit) },
                        label = { Text("Warn %") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = downText,
                        onValueChange = { downText = it.filter(Char::isDigit) },
                        label = { Text("Fallback %") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedTier,
                        capText.toDoubleOrNull() ?: rule.monthlyBudgetCapUsd,
                        tpmText.toIntOrNull() ?: rule.tpmLimit,
                        warnText.toIntOrNull() ?: rule.warningThresholdPercent,
                        downText.toIntOrNull() ?: rule.downgradeThresholdPercent
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddRoleDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, AiModelTier, Double, Int, String) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var roleCode by remember { mutableStateOf("ROLE_FINOPS") }
    var selectedTier by remember { mutableStateOf(AiModelTier.BALANCED_ENTERPRISE) }
    var capText by remember { mutableStateOf("10000") }
    var tpmText by remember { mutableStateOf("120000") }
    var geo by remember { mutableStateOf("EU-Central (Frankfurt) GDPR") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Employee Role") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Group Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = roleCode,
                    onValueChange = { roleCode = it },
                    label = { Text("RBAC Role Code") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AiModelTier.entries.forEach { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.displayLabel, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = capText,
                        onValueChange = { capText = it.filter(Char::isDigit) },
                        label = { Text("Cap USD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tpmText,
                        onValueChange = { tpmText = it.filter(Char::isDigit) },
                        label = { Text("TPM") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = geo,
                    onValueChange = { geo = it },
                    label = { Text("Geo Ring-Fence") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        groupName,
                        roleCode,
                        selectedTier,
                        capText.toDoubleOrNull() ?: 10_000.0,
                        tpmText.toIntOrNull() ?: 120_000,
                        geo
                    )
                },
                enabled = groupName.isNotBlank()
            ) {
                Text("Provision")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
