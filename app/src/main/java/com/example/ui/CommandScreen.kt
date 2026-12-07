package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ProfessionalBlue
import com.example.ui.theme.ProfessionalBlueContainer
import java.util.Locale

private data class ArchLayerUi(
    val id: Int,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val bullets: List<String>
)

private val gatewayLayers = listOf(
    ArchLayerUi(
        id = 1,
        title = "Global Ingress Layer",
        subtitle = "Zero-Trust Identity & Regional Geo-Routing",
        badge = "SSO / SCIM",
        icon = Icons.Filled.Language,
        bullets = listOf(
            "Okta, Microsoft Entra ID & Ping Identity SSO authentication.",
            "SCIM lifecycle sync for onboarding & department transfers.",
            "RBAC permission mapping across low-cost & frontier tiers.",
            "Geo-routing to nearest regional proxy node (<45ms)."
        )
    ),
    ArchLayerUi(
        id = 2,
        title = "Inline Security & Compliance Engine",
        subtitle = "Real-Time DLP Masking, GDPR Ring-Fencing & HSM Vault",
        badge = "GDPR • ZDR",
        icon = Icons.Filled.Security,
        bullets = listOf(
            "Scans outbound prompts for PII, PHI, PCI-DSS PANs & secrets.",
            "Replaces sensitive values with <SYNTH_*> placeholders live.",
            "Enforces EU/APAC data residency & Zero-Data-Retention headers.",
            "Persists HSM-signed access logs in the local Audit Vault."
        )
    ),
    ArchLayerUi(
        id = 3,
        title = "Token Analytics & Budget Controller",
        subtitle = "Pre-Call Forecasting & Dual-Metric Quotas",
        badge = "TPM + USD",
        icon = Icons.Filled.Speed,
        bullets = listOf(
            "Forecasts prompt execution cost before upstream egress.",
            "Tracks rolling monthly USD budgets alongside TPM caps.",
            "Reconciles exact input/output tokens per employee group."
        )
    ),
    ArchLayerUi(
        id = 4,
        title = "Proprietary Optimization Engines",
        subtitle = "Circuit Breaker, Dynamic Pruner, Smart Router & Cache",
        badge = "FINOPS",
        icon = Icons.Filled.AutoAwesome,
        bullets = listOf(
            "Runaway Agent Circuit Breaker pauses recursive script loops.",
            "Dynamic Prompt Pruner trims fluff by up to 32% in warning zones.",
            "Cross-Model Smart Router downgrades over-cap teams cleanly.",
            "Team Semantic Cache serves repeat queries at 0 token cost."
        )
    ),
    ArchLayerUi(
        id = 5,
        title = "High-Availability Provider Egress",
        subtitle = "Enterprise Key Pool & Cross-Cloud Disaster Recovery",
        badge = "99.99% SLA",
        icon = Icons.Filled.CloudSync,
        bullets = listOf(
            "Rotates across corporate API contracts to eliminate 429 errors.",
            "Fails over transparently between Azure OpenAI, AWS Bedrock & GCP."
        )
    )
)

@Composable
fun CommandScreen(
    viewModel: GatewayViewModel,
    onOpenTab: (GatewayTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val routingRules by viewModel.routingRules.collectAsStateWithLifecycle()
    val dlpRules by viewModel.dlpRules.collectAsStateWithLifecycle()
    val egressNodes by viewModel.egressNodes.collectAsStateWithLifecycle()
    val expandedLayer by viewModel.expandedArchLayer.collectAsStateWithLifecycle()

    val totalRedacted = dlpRules.sumOf { it.interceptedCount }
    val totalSpend = routingRules.sumOf { it.currentSpendUsd }
    val totalCap = routingRules.sumOf { it.monthlyBudgetCapUsd }.coerceAtLeast(1.0)
    val usagePct = (totalSpend / totalCap) * 100.0
    val healthyNodes = egressNodes.count { it.status == "HEALTHY" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ProfessionalBlue.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(ObsidianSurface, ProfessionalBlueContainer.copy(alpha = 0.35f))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ZERO-TRUST AI CONTROL PLANE",
                                style = MaterialTheme.typography.labelMedium,
                                color = ProfessionalBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Command Center",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.ic_gateway_topology),
                            contentDescription = "AegisGate global proxy topology diagram",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryStatPill(
                            label = "DLP REDACTED",
                            value = String.format(Locale.US, "%,d", totalRedacted),
                            accent = ProfessionalBlue,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryStatPill(
                            label = "BUDGET UTIL",
                            value = String.format(Locale.US, "%.1f%%", usagePct),
                            accent = AmberWarning,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryStatPill(
                            label = "EGRESS NODES",
                            value = "$healthyNodes/${egressNodes.size}",
                            accent = EmeraldSafe,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpotlightLaunchCard(
                    title = "DLP Masking",
                    subtitle = "Live Split-View",
                    accent = ProfessionalBlue,
                    icon = Icons.Filled.Security,
                    testTag = "spotlight_dlp_button",
                    onClick = { onOpenTab(GatewayTab.DLP_MASKING) },
                    modifier = Modifier.weight(1f)
                )
                SpotlightLaunchCard(
                    title = "Smart Routing",
                    subtitle = "RBAC & Caps",
                    accent = EmeraldSafe,
                    icon = Icons.Filled.Tune,
                    testTag = "spotlight_routing_button",
                    onClick = { onOpenTab(GatewayTab.SMART_ROUTING) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "5-LAYER GATEWAY ARCHITECTURE",
                style = MaterialTheme.typography.labelLarge,
                color = ProfessionalBlue,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(gatewayLayers, key = { it.id }) { layer ->
            val isExpanded = expandedLayer == layer.id
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (isExpanded) ProfessionalBlue.copy(alpha = 0.5f) else ObsidianOutline.copy(alpha = 0.4f)
                ),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arch_layer_${layer.id}")
                    .clickable { viewModel.toggleArchLayer(layer.id) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isExpanded) ProfessionalBlue else ObsidianSurfaceElevated
                                )
                        ) {
                            Icon(
                                imageVector = layer.icon,
                                contentDescription = layer.title,
                                tint = if (isExpanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "0${layer.id} ${layer.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = layer.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse layer" else "Expand layer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, start = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            layer.bullets.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(ProfessionalBlue)
                                    )
                                    Text(
                                        text = bullet,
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
    }
}

@Composable
private fun TelemetryStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
    }
}

@Composable
private fun SpotlightLaunchCard(
    title: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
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
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Icon(
                    imageVector = Icons.Filled.ArrowOutward,
                    contentDescription = "Open $title",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
