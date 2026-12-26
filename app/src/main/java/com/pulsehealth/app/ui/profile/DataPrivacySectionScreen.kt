package com.pulsehealth.app.ui.profile

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pulsehealth.app.data.LockTimeout
import com.pulsehealth.app.security.BiometricAuthManager
import com.pulsehealth.app.ui.auth.AuthCanvasBackground
import com.pulsehealth.app.ui.auth.AuthCardSurface
import com.pulsehealth.app.ui.auth.AuthErrorRed
import com.pulsehealth.app.ui.auth.AuthHairlineBorder
import com.pulsehealth.app.ui.auth.AuthMutedInk
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.auth.AuthSecondaryInk
import com.pulsehealth.app.ui.auth.AuthSuccessGreen
import com.pulsehealth.app.ui.components.PolicyDocumentType
import com.pulsehealth.app.ui.components.PolicyPreviewDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DataPrivacySectionScreen(
    onBack: () -> Unit,
    biometricLockEnabled: Boolean = false,
    biometricLockTimeoutSeconds: Long = 0L,
    onToggleBiometricLock: (Boolean) -> Unit = {},
    onSetLockTimeoutSeconds: (Long) -> Unit = {},
    onExportData: ((String) -> Unit) -> Unit,
    onExportCsv: ((String) -> Unit) -> Unit = {},
    onExportClinicalSummary: ((String) -> Unit) -> Unit = {},
    onDeleteAllData: () -> Unit,
    consentAcceptedAtMillis: Long? = null
) {
    val context = LocalContext.current
    val biometricStatus = remember(context) { BiometricAuthManager.getBiometricStatus(context) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var openPolicy by remember { mutableStateOf<PolicyDocumentType?>(null) }

    val consentLabel = remember(consentAcceptedAtMillis) {
        if (consentAcceptedAtMillis != null) {
            SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(consentAcceptedAtMillis))
        } else {
            "Not recorded"
        }
    }

    fun shareExportedText(text: String, chooserTitle: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, chooserTitle)
        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(shareIntent) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthCanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProfileSectionHeader(
            title = "Data Vault & Privacy",
            subtitle = null,
            onBack = onBack
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = AuthCardSurface,
            border = BorderStroke(1.dp, AuthHairlineBorder),
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AuthSuccessGreen.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = AuthSuccessGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "On-Device Vault",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = AuthPrimaryInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "No ads · No analytics SDKs · Consent: $consentLabel",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = AuthSecondaryInk,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                StatusDotBadge(label = "AES-256", color = AuthSuccessGreen)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "VAULT LOCK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AuthCanvasBackground)
                                .border(1.dp, AuthHairlineBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = null,
                                tint = AuthPrimaryInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Biometric Vault Lock",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AuthPrimaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (biometricLockEnabled) "Required on open" else biometricStatus.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = AuthSecondaryInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Switch(
                            checked = biometricLockEnabled,
                            onCheckedChange = onToggleBiometricLock,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AuthPrimaryInk,
                                uncheckedBorderColor = AuthHairlineBorder
                            )
                        )
                    }

                    if (biometricLockEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LockTimeout.entries.forEach { timeout ->
                                val selected = biometricLockTimeoutSeconds == timeout.seconds
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSetLockTimeoutSeconds(timeout.seconds) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) AuthPrimaryInk else AuthCanvasBackground,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) AuthPrimaryInk else AuthHairlineBorder
                                    )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = timeout.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (selected) Color.White else AuthPrimaryInk,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "EXPORT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onExportData { json -> shareExportedText(json, "Export Health Data (JSON)") }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AuthPrimaryInk,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.FileDownload, null, Modifier.size(16.dp))
                            Text("Export JSON", maxLines = 1, softWrap = false)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onExportCsv { csv -> shareExportedText(csv, "Export Health Data (CSV)") }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.TableChart, null, tint = AuthPrimaryInk, modifier = Modifier.size(16.dp))
                                Text("Export CSV", color = AuthPrimaryInk, maxLines = 1, softWrap = false)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onExportClinicalSummary { txt ->
                                    shareExportedText(txt, "Export Health Summary (TXT)")
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AuthHairlineBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Description, null, tint = AuthPrimaryInk, modifier = Modifier.size(16.dp))
                                Text("Export TXT", color = AuthPrimaryInk, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "LEGAL & ERASURE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = AuthMutedInk,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { openPolicy = PolicyDocumentType.PRIVACY },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AuthHairlineBorder),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Info, null, tint = AuthSecondaryInk, modifier = Modifier.size(16.dp))
                        Text("Privacy Policy", color = AuthPrimaryInk, maxLines = 1, softWrap = false)
                    }
                }

                OutlinedButton(
                    onClick = { openPolicy = PolicyDocumentType.TERMS },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AuthHairlineBorder),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Terms of Use", color = AuthPrimaryInk, maxLines = 1, softWrap = false)
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDeleteConfirmDialog = true },
                shape = RoundedCornerShape(16.dp),
                color = AuthCardSurface,
                border = BorderStroke(1.dp, AuthHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = AuthErrorRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Erase Local Storage",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = AuthErrorRed,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = AuthCardSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Erase local storage?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = AuthPrimaryInk,
                    maxLines = 1,
                    softWrap = false
                )
            },
            text = {
                Text(
                    text = "Removes all local records and preferences. Health Connect data stays untouched.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AuthSecondaryInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAllData()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuthErrorRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Erase", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancel", color = AuthSecondaryInk, maxLines = 1, softWrap = false)
                }
            }
        )
    }

    openPolicy?.let { doc ->
        PolicyPreviewDialog(
            document = doc,
            onDismiss = { openPolicy = null }
        )
    }
}
