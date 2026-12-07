package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AuditAndHaScreen
import com.example.ui.CommandScreen
import com.example.ui.DlpMaskingScreen
import com.example.ui.GatewayTab
import com.example.ui.GatewayViewModel
import com.example.ui.RepoBlueprintSheet
import com.example.ui.SmartRoutingScreen
import com.example.ui.SmartRoutingViewModel
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ProfessionalBlue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AegisGateRootApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: GatewayTab,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(GatewayTab.COMMAND, R.string.nav_command, Icons.Filled.Dashboard, "nav_command"),
    NavDestination(GatewayTab.DLP_MASKING, R.string.nav_dlp_masking, Icons.Filled.Security, "nav_dlp"),
    NavDestination(GatewayTab.SMART_ROUTING, R.string.nav_smart_routing, Icons.Filled.Tune, "nav_routing"),
    NavDestination(GatewayTab.AUDIT_VAULT, R.string.nav_audit_vault, Icons.Filled.Lock, "nav_vault")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AegisGateRootApp(
    gatewayViewModel: GatewayViewModel = viewModel(),
    smartRoutingViewModel: SmartRoutingViewModel = viewModel()
) {
    val selectedTab by gatewayViewModel.selectedTab.collectAsStateWithLifecycle()
    var showRepoSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 640.dp

        Scaffold(
            containerColor = ObsidianBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ObsidianBackground,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmeraldSafe.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = stringResource(id = R.string.zdr_enforced_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSafe,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = { showRepoSheet = true },
                            modifier = Modifier.testTag("top_bar_repo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Code,
                                contentDescription = stringResource(id = R.string.repo_details_action),
                                tint = ProfessionalBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.repo_details_action),
                                style = MaterialTheme.typography.labelMedium,
                                color = ProfessionalBlue
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = ObsidianSurface) {
                        navDestinations.forEach { dest ->
                            val label = stringResource(id = dest.labelRes)
                            NavigationBarItem(
                                selected = selectedTab == dest.tab,
                                onClick = { gatewayViewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navDestinations.forEach { dest ->
                            val label = stringResource(id = dest.labelRes)
                            NavigationRailItem(
                                selected = selectedTab == dest.tab,
                                onClick = { gatewayViewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        GatewayTab.COMMAND -> CommandScreen(
                            viewModel = gatewayViewModel,
                            onOpenTab = { gatewayViewModel.selectTab(it) }
                        )
                        GatewayTab.DLP_MASKING -> DlpMaskingScreen(
                            viewModel = gatewayViewModel,
                            onNavigateBack = { gatewayViewModel.selectTab(GatewayTab.COMMAND) }
                        )
                        GatewayTab.SMART_ROUTING -> SmartRoutingScreen(
                            viewModel = smartRoutingViewModel,
                            onNavigateBack = { gatewayViewModel.selectTab(GatewayTab.COMMAND) }
                        )
                        GatewayTab.AUDIT_VAULT -> AuditAndHaScreen(
                            viewModel = gatewayViewModel,
                            onNavigateBack = { gatewayViewModel.selectTab(GatewayTab.COMMAND) }
                        )
                    }
                }
            }
        }
    }

    if (showRepoSheet) {
        RepoBlueprintSheet(onDismiss = { showRepoSheet = false })
    }
}
