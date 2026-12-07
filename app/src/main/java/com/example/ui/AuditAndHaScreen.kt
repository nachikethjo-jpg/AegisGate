package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ProfessionalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class VaultSubTab { LOGS, TOKENS, EGRESS }

@Composable
fun AuditAndHaScreen(
    viewModel: GatewayViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onNavigateBack() }

    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val tokenHistory by viewModel.tokenUsageHistory.collectAsStateWithLifecycle()
    val egressNodes by viewModel.egressNodes.collectAsStateWithLifecycle()
    val searchQuery by viewModel.auditSearchQuery.collectAsStateWithLifecycle()

    var activeSubTab by remember { mutableStateOf(VaultSubTab.LOGS) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    val q = searchQuery.trim().lowercase()
    val filteredLogs = auditLogs.filter {
        q.isEmpty() ||
            it.employeeGroup.lowercase().contains(q) ||
            it.sanitizedPromptSnippet.lowercase().contains(q) ||
            it.executedModel.lowercase().contains(q) ||
            it.hsmSignatureHash.lowercase().contains(q)
    }
    val filteredTokens = tokenHistory.filter {
        q.isEmpty() ||
            it.employeeRole.lowercase().contains(q) ||
            it.executedModelName.lowercase().contains(q)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ROOM ENCRYPTED AUDIT VAULT",
                    style = MaterialTheme.typography.labelMedium,
                    color = ProfessionalBlue
                )
                Text(
                    text = "Audit Vault & Egress HA",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeSubTab == VaultSubTab.LOGS,
                    onClick = { activeSubTab = VaultSubTab.LOGS },
                    label = { Text("Logs (${auditLogs.size})") },
                    modifier = Modifier.testTag("vault_tab_logs")
                )
                FilterChip(
                    selected = activeSubTab == VaultSubTab.TOKENS,
                    onClick = { activeSubTab = VaultSubTab.TOKENS },
                    label = { Text("Tokens (${tokenHistory.size})") },
                    modifier = Modifier.testTag("vault_tab_tokens")
                )
                FilterChip(
                    selected = activeSubTab == VaultSubTab.EGRESS,
                    onClick = { activeSubTab = VaultSubTab.EGRESS },
                    label = { Text("Egress (${egressNodes.size})") },
                    modifier = Modifier.testTag("vault_tab_egress")
                )
            }
        }

        if (activeSubTab != VaultSubTab.EGRESS) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateAuditSearchQuery(it) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search audit vault"
                        )
                    },
                    placeholder = { Text("Filter group, model, snippet, or HSM hash...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vault_search_input")
                )
            }
        }

        when (activeSubTab) {
            VaultSubTab.LOGS -> {
                items(filteredLogs, key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.35f)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = log.employeeGroup,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = timeFormatter.format(Date(log.timestampEpochMs)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = log.sanitizedPromptSnippet,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = log.executedModel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ProfessionalBlue
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Saved $%.4f",
                                        log.estimatedSavingsUsd
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSafe
                                )
                            }
                            Text(
                                text = "${log.regionNode} • ${log.hsmSignatureHash}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            VaultSubTab.TOKENS -> {
                items(filteredTokens, key = { it.id }) { row ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.35f)),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = row.employeeRole,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${row.executedModelName} • In ${row.promptInputTokens} / Out ${row.completionOutputTokens} tok",
                                style = MaterialTheme.typography.labelMedium,
                                color = ProfessionalBlue
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Saved: ${row.prunedTokensSaved + row.cachedTokensSaved} tok",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSafe
                                )
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Reconciled $%.4f",
                                        row.postCallReconciledCostUsd
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = row.vaultEnvelopeCipher,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            VaultSubTab.EGRESS -> {
                items(egressNodes, key = { it.id }) { node ->
                    val healthy = node.status == "HEALTHY"
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            (if (healthy) EmeraldSafe else AmberWarning).copy(alpha = 0.4f)
                        ),
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = node.providerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${node.regionCode} • ${node.complianceBadge}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = node.status.replace('_', ' '),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (healthy) EmeraldSafe else AmberWarning
                                )
                            }

                            Text(
                                text = "Latency ${node.latencyMs}ms • Load ${node.loadPercent}% • Key Epoch #${node.keyRotationEpoch} (${node.activeKeyCount} keys)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ProfessionalBlue
                            )
                            Text(
                                text = "DR Failover Target: ${node.failoverProvider}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.rotateEgressKeys(node) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("egress_rotate_${node.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Key,
                                        contentDescription = "Rotate API keys",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Rotate Keys", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.toggleEgressFailover(node) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("egress_failover_${node.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = "Toggle failover",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (node.status == "FAILOVER_ACTIVE") "Restore" else "Failover",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
