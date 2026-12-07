package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ProfessionalBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoBlueprintSheet(
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copiedKey by remember { mutableStateOf<String?>(null) }

    val repoName = "aegisgate-web-gateway"
    val aboutDescription =
        "Zero-Trust Enterprise AI Security Gateway & Token Governance Web Control Plane (React + TypeScript + PWA): real-time DLP masking, smart model routing & HSM audit vault."
    val topics =
        "enterprise-ai, ai-gateway, zero-trust, dlp, token-governance, llm-security, gdpr-compliance, react, typescript, tailwindcss, vite, pwa"
    val webCommands = "npm install && npm run dev\nnpm run build"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "WEB SOFTWARE • APACHE-2.0",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldSafe
            )
            Text(
                text = stringResource(id = R.string.repo_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(id = R.string.repo_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CopyableRepoField(
                label = "REPOSITORY NAME",
                value = repoName,
                copied = copiedKey == "name",
                testTag = "copy_repo_name",
                onCopy = {
                    clipboard.setText(AnnotatedString(repoName))
                    copiedKey = "name"
                }
            )
            CopyableRepoField(
                label = "ABOUT DESCRIPTION",
                value = aboutDescription,
                copied = copiedKey == "about",
                testTag = "copy_repo_about",
                onCopy = {
                    clipboard.setText(AnnotatedString(aboutDescription))
                    copiedKey = "about"
                }
            )
            CopyableRepoField(
                label = "TOPICS / TAGS",
                value = topics,
                copied = copiedKey == "topics",
                testTag = "copy_repo_topics",
                onCopy = {
                    clipboard.setText(AnnotatedString(topics))
                    copiedKey = "topics"
                }
            )
            CopyableRepoField(
                label = "RUN & BUILD WEB SOFTWARE",
                value = webCommands,
                copied = copiedKey == "commands",
                testTag = "copy_repo_commands",
                onCopy = {
                    clipboard.setText(AnnotatedString(webCommands))
                    copiedKey = "commands"
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CopyableRepoField(
    label: String,
    value: String,
    copied: Boolean,
    testTag: String,
    onCopy: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onCopy,
                modifier = Modifier.testTag(testTag)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = if (copied) EmeraldSafe else ProfessionalBlue,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (copied) "Copied" else "Copy",
                    color = if (copied) EmeraldSafe else ProfessionalBlue,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
