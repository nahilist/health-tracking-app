package com.pulsehealth.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulsehealth.app.ui.auth.AuthCanvasBackground
import com.pulsehealth.app.ui.auth.AuthCardSurface
import com.pulsehealth.app.ui.auth.AuthHairlineBorder
import com.pulsehealth.app.ui.auth.AuthPrimaryInk
import com.pulsehealth.app.ui.auth.AuthSecondaryInk

enum class PolicyDocumentType(val title: String, val summary: String) {
    PRIVACY(
        title = "Privacy Policy",
        summary = "Pulse stores hydration, goals, and profile metrics locally using Android Keystore-backed storage. Health Connect access and optional cloud sync require your explicit action. Pulse includes no ad SDKs or third-party tracking analytics, and never claims medical diagnosis or treatment."
    ),
    TERMS(
        title = "Terms of Use",
        summary = "Pulse is a personal wellness and hydration companion designed for informational tracking only. It does not provide medical advice, diagnosis, or clinical treatment decisions. You retain full control to export or erase your data at any time."
    )
}

@Composable
fun PolicyPreviewDialog(
    document: PolicyDocumentType,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AuthCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = document.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = AuthPrimaryInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Text(
                text = document.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = AuthSecondaryInk
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthPrimaryInk,
                    contentColor = Color.White
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Done", maxLines = 1, softWrap = false)
            }
        }
    )
}

@Composable
fun ConsentCheckCard(
    title: String,
    summary: String,
    checkboxLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    checkboxTag: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AuthPrimaryInk,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (actionLabel != null && onActionClick != null) {
                    OutlinedButton(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AuthHairlineBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = AuthPrimaryInk,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = AuthSecondaryInk
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AuthCanvasBackground)
                    .border(
                        1.dp,
                        if (checked) AuthPrimaryInk else AuthHairlineBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
                    .let { base -> if (checkboxTag != null) base.testTag(checkboxTag) else base }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AuthPrimaryInk,
                        checkmarkColor = Color.White,
                        uncheckedColor = AuthSecondaryInk
                    )
                )
                Text(
                    text = checkboxLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = AuthPrimaryInk,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ConsentChecklistSection(
    privacyAccepted: Boolean,
    termsAccepted: Boolean,
    marketingOptIn: Boolean,
    onPrivacyChange: (Boolean) -> Unit,
    onTermsChange: (Boolean) -> Unit,
    onMarketingChange: (Boolean) -> Unit
) {
    var openPolicy by remember { mutableStateOf<PolicyDocumentType?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ConsentCheckCard(
            title = "Your Health Data",
            summary = "Processed locally with encryption; never shared without explicit consent.",
            checkboxLabel = "Agree to Privacy Policy",
            checked = privacyAccepted,
            onCheckedChange = onPrivacyChange,
            checkboxTag = "consent_privacy_checkbox",
            actionLabel = "Read",
            onActionClick = { openPolicy = PolicyDocumentType.PRIVACY }
        )

        ConsentCheckCard(
            title = "Terms of Use",
            summary = "Wellness tracking only — not a medical device or diagnostic tool.",
            checkboxLabel = "Agree to Terms of Use",
            checked = termsAccepted,
            onCheckedChange = onTermsChange,
            checkboxTag = "consent_terms_checkbox",
            actionLabel = "Read",
            onActionClick = { openPolicy = PolicyDocumentType.TERMS }
        )

        ConsentCheckCard(
            title = "Hydration & Tips",
            summary = "Optional feature tips and app release notices.",
            checkboxLabel = "Agree (Optional)",
            checked = marketingOptIn,
            onCheckedChange = onMarketingChange,
            checkboxTag = "consent_marketing_checkbox"
        )
    }

    openPolicy?.let { doc ->
        PolicyPreviewDialog(
            document = doc,
            onDismiss = { openPolicy = null }
        )
    }
}
