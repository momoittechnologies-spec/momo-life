package com.momoit.momolife.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.LocalMomoColors
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun CaptureConfirmScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE
    val d = vm.currentDraft
    var expanded by remember(d.draftId, d.ambiguous) { mutableStateOf(d.ambiguous) }
    val summary = vm.intelligence.humanSummary(d, vm.clock, te)
    val dueDisplay = vm.clock.formatNaturalDue(d.dueDate, d.dueTime, te)
    val canConfirm = !d.stale && !((d.kind == RecordKind.TASK || d.kind == RecordKind.RENEWAL) && (d.dueDate == null || d.dueTime == null))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .imePadding()
    ) {
        MomoTopBar(
            title = if (te) "నమోదు & నిర్ధారణ" else "Capture & Confirm",
            showBack = true,
            onBack = { vm.navigateTo(AppDestination.TODAY) }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            OutlinedTextField(
                value = d.source,
                onValueChange = { vm.onDraftSourceEdited(it) },
                label = { Text(if (te) "మీ ఆలోచన" else "Your thought") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "Airtel" to "Airtel prepaid recharge ₹299 on 2026-12-09T18:00:00+05:30",
                    "Loan (TE)" to "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను",
                    "Ambiguous" to "Remind me tomorrow evening to book gas cylinder"
                ).forEach { (lbl, sample) ->
                    MomoSecondaryButton(
                        label = lbl,
                        onClick = { vm.reparseDraft(sample) },
                        singleLine = true,
                        compactPadding = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (d.stale) {
                MomoPrimaryButton(
                    label = if (te) "మళ్ళీ విశ్లేషించండి" else "Interpret Updated Text",
                    onClick = { vm.reparseDraft() },
                    useAiAccent = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(color = colors.statusWarningBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.statusWarning)
                        Text(if (te) "టెక్స్ట్ మారింది—దయచేసి మళ్ళీ విశ్లేషించండి." else "Text changed—previous interpretation cleared. Tap Interpret Updated Text.", style = MaterialTheme.typography.bodyMedium, color = colors.statusWarning)
                    }
                }
            } else {
                // Progressive disclosure human-readable interpretation
                Surface(
                    color = if (d.ambiguous) colors.statusWarningBg else colors.bgAi,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, if (d.ambiguous) colors.statusWarning else colors.borderStrong),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                        MomoTagPill(
                            text = if (d.ambiguous) (if (te) "తేదీ అవసరం" else "Date needed") else (if (te) "నిర్ధారణకు సిద్ధం" else "Ready to confirm"),
                            fg = if (d.ambiguous) colors.statusWarning else colors.accentAi,
                            bg = colors.bgSurface
                        )
                        Text(summary, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        val amtText = d.amountStr.takeIf { it.isNotBlank() }?.let { " · ₹$it" } ?: ""
                        Text("${d.kind.labelEn} · $dueDisplay$amtText · Private", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                }
            }

            // Collapsible Edit Details
            MomoSecondaryButton(
                label = if (expanded) (if (te) "వివరాలు దాచు" else "Hide details") else (if (te) "వివరాలు సవరించు" else "Edit details (Type, Date, Notes)"),
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            )

            if (expanded && !d.stale) {
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            RecordKind.entries.forEach { k ->
                                if (d.kind == k) {
                                    MomoPrimaryButton(k.labelEn, onClick = { vm.updateDraftFields(kind = k) }, singleLine = true, compactPadding = true, modifier = Modifier.weight(1f))
                                } else {
                                    MomoSecondaryButton(k.labelEn, onClick = { vm.updateDraftFields(kind = k) }, singleLine = true, compactPadding = true, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        OutlinedTextField(
                            value = d.title,
                            onValueChange = { vm.updateDraftFields(title = it) },
                            label = { Text(if (te) "శీర్షిక" else "Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = d.amountStr,
                            onValueChange = { vm.updateDraftFields(amountStr = it) },
                            label = { Text(if (te) "మొత్తం (₹)" else "Amount (₹ INR)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (d.kind != RecordKind.MEMORY) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                MomoSecondaryButton(
                                    label = if (d.dueDate == LocalDate.of(2026, 12, 9)) "Today (9 Dec) ✓" else "Set Today (9 Dec)",
                                    onClick = { vm.updateDraftFields(dueDate = LocalDate.of(2026, 12, 9), dueTime = d.dueTime ?: LocalTime.of(19, 0)) },
                                    modifier = Modifier.weight(1f)
                                )
                                MomoSecondaryButton(
                                    label = if (d.dueDate == LocalDate.of(2026, 12, 10)) "Tomorrow ✓" else "Set Tomorrow",
                                    onClick = { vm.updateDraftFields(dueDate = LocalDate.of(2026, 12, 10), dueTime = d.dueTime ?: LocalTime.of(9, 0)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                            Text(if (te) "గోప్యత: మీకు మాత్రమే కనిపిస్తుంది" else "Visibility: Private · Only You", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }
                }
            }

            vm.statusNotice?.let { msg ->
                Surface(color = colors.statusSuccessBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(msg, style = MaterialTheme.typography.bodyMedium, color = colors.statusSuccess, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // Bottom-anchored confirmation bar
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            MomoPrimaryButton(
                label = if (te) "నిర్ధారించి సేవ్ చేయి" else "Confirm & Save",
                onClick = { vm.confirmDraft() },
                enabled = canConfirm,
                modifier = Modifier.weight(1f)
            )
            MomoSecondaryButton(
                label = if (te) "రద్దు" else "Cancel",
                onClick = { vm.navigateTo(AppDestination.TODAY) }
            )
        }
    }
}
