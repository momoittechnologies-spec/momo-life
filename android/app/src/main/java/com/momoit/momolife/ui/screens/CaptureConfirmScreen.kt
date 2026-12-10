package com.momoit.momolife.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.LocalTouchMin
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun CaptureConfirmScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val te = vm.language == AppLanguage.TE
    val d = vm.currentDraft

    var showPreview by remember {
        mutableStateOf(
            vm.consumeSharedPreviewRequest(d.draftId) ||
                vm.aiMessages.any { it.proposal?.draftId == d.draftId }
        )
    }
    LaunchedEffect(d.draftId, vm.sharedPreviewDraftId) {
        if (vm.consumeSharedPreviewRequest(d.draftId) || vm.aiMessages.any { it.proposal?.draftId == d.draftId }) {
            showPreview = true
        }
    }
    var naturalInput by remember { mutableStateOf("") }
    var advancedExpanded by remember(d.draftId) { mutableStateOf(false) }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                naturalInput = spoken
                vm.reparseDraft(spoken)
                showPreview = true
            }
        }
    }

    val summary = vm.intelligence.humanSummary(d, vm.clock, te)
    val dueDisplay = vm.clock.formatNaturalDue(d.dueDate, d.dueTime, te)
    val needsDateAndTime = d.kind == RecordKind.TASK || d.kind == RecordKind.RENEWAL
    val missingDateOrTime = needsDateAndTime && (d.dueDate == null || d.dueTime == null)
    val safetyBlocked = d.safetyBlockedReasonEn != null
    val canConfirm = showPreview && !d.stale && !safetyBlocked && d.title.isNotBlank() && !missingDateOrTime

    val primarySaveLabel = when (d.kind) {
        RecordKind.TASK, RecordKind.RENEWAL -> if (te) "రిమైండర్ సేవ్ చేయి" else "Save reminder"
        RecordKind.LOAN, RecordKind.MEMORY -> if (te) "సేవ్ చేయి" else "Save"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .imePadding()
    ) {
        MomoTopBar(
            title = if (te) "నమోదు & నిర్ధారణ" else "Capture & Confirm",
            showBack = true,
            onBack = { vm.navigateTo(AppDestination.TODAY) },
            trailing = {
                if (showPreview) {
                    MomoSecondaryButton(
                        label = if (te) "కొత్తది" else "New input",
                        onClick = { showPreview = false },
                        singleLine = true,
                        compactPadding = true,
                        modifier = Modifier.testTag("captureNewInputBtn")
                    )
                }
            }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            if (!showPreview) {
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(18.dp)) {
                        MomoTagPill(
                            text = if (te) "సులభ నమోదు · ప్రైవేట్" else "Quick Capture · Private",
                            fg = colors.accentPrimary,
                            bg = colors.bgPersonal
                        )
                        Text(
                            text = if (te) "మీరు ఏమి గుర్తుంచుకోవాలనుకుంటున్నారు?" else "What would you like to remember?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (te) {
                                "ఒక వాక్యంలో రాయండి — సేవ్ చేసే ముందు స్పష్టమైన ప్రివ్యూ చూపిస్తాము."
                            } else {
                                "Write one natural sentence — MOMO prepares an editable preview before saving."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        OutlinedTextField(
                            value = naturalInput,
                            onValueChange = { naturalInput = it },
                            label = { Text(if (te) "మీ ఆలోచన" else "Your thought") },
                            placeholder = {
                                Text(
                                    if (te) "ఉదా: రేపు ఉదయం 9 గంటలకు నీటి బిల్లు కట్టాలి" else "e.g. Pay water bill tomorrow at 9 AM"
                                )
                            },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("captureNaturalInput")
                        )
                        MomoPrimaryButton(
                            label = if (te) "డ్రాఫ్ట్ చూడండి" else "Review Draft",
                            onClick = {
                                vm.reparseDraft(naturalInput)
                                showPreview = true
                            },
                            enabled = naturalInput.isNotBlank(),
                            useAiAccent = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("captureReviewBtn")
                        )
                        MomoSecondaryButton(
                            label = if (te) "వాయిస్ ఇన్‌పుట్ (TE / EN)" else "Voice Input (TE / EN)",
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (te) "te-IN" else "en-IN")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, if (te) "తెలుగు లేదా ఇంగ్లీష్‌లో చెప్పండి" else "Speak in Telugu or English")
                                }
                                try {
                                    voiceLauncher.launch(intent)
                                } catch (_: ActivityNotFoundException) {
                                    vm.reportVoiceUnavailable()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("captureVoiceBtn")
                        )
                        vm.statusNotice?.let { notice ->
                            Surface(color = colors.bgSubtle, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(notice, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }

                Text(
                    text = if (te) "త్వరిత ఉదాహరణలు" else "TRY AN EXAMPLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
                val quickSamples = listOf(
                    (if (te) "నీటి బిల్లు" else "Water bill") to "Pay water bill tomorrow at 9 AM",
                    (if (te) "ఎయిర్‌టెల్ ₹299" else "Airtel ₹299") to "Airtel prepaid recharge ₹299 on 2026-12-09T18:00:00+05:30",
                    (if (te) "అప్పు (TE)" else "Loan (TE)") to "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను",
                    (if (te) "తేదీ లేనిది" else "Missing date") to "Remind me tomorrow evening to book gas cylinder"
                )
                quickSamples.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (lbl, sample) ->
                            MomoSecondaryButton(
                                label = lbl,
                                onClick = {
                                    naturalInput = sample
                                    vm.reparseDraft(sample)
                                    showPreview = true
                                },
                                singleLine = true,
                                compactPadding = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                if (safetyBlocked) {
                    Surface(
                        color = colors.statusDangerBg,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, colors.statusDanger),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("captureSafetyBlockedBanner")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.statusDanger)
                                Text(
                                    text = if (te) "భద్రతా నియమం ద్వారా నిరోధించబడింది" else "Blocked by Safety Guard",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.statusDanger
                                )
                            }
                            Text(
                                text = if (te) (d.safetyBlockedReasonTe ?: d.safetyBlockedReasonEn.orEmpty()) else d.safetyBlockedReasonEn.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                            MomoSecondaryButton(
                                label = if (te) "వేరే వాక్యం రాయండి" else "Try another thought",
                                onClick = { showPreview = false },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else if (d.stale) {
                    Surface(
                        color = colors.statusWarningBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.statusWarning),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.statusWarning)
                                Text(
                                    text = if (te) "మూల టెక్స్ట్ మారింది — దయచేసి మళ్ళీ విశ్లేషించండి." else "Source text changed — previous interpretation cleared.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.statusWarning
                                )
                            }
                            OutlinedTextField(
                                value = d.source,
                                onValueChange = { vm.onDraftSourceEdited(it) },
                                label = { Text(if (te) "మూల టెక్స్ట్" else "Source text") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            MomoPrimaryButton(
                                label = if (te) "మళ్ళీ విశ్లేషించండి" else "Interpret Updated Text",
                                onClick = { vm.reparseDraft() },
                                useAiAccent = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("captureReparseBtn")
                            )
                        }
                    }
                } else {
                    Surface(
                        color = if (d.ambiguous || missingDateOrTime) colors.statusWarningBg else colors.bgAi,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.2.dp, if (d.ambiguous || missingDateOrTime) colors.statusWarning else colors.borderStrong),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                            MomoTagPill(
                                text = if (d.ambiguous || missingDateOrTime) (if (te) "తేదీ & సమయం అవసరం" else "Date & time needed") else (if (te) "నిర్ధారణకు సిద్ధం" else "Ready to save"),
                                fg = if (d.ambiguous || missingDateOrTime) colors.statusWarning else colors.accentAi,
                                bg = colors.bgSurface
                            )
                            Text(summary, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            val amtText = d.amountStr.takeIf { it.isNotBlank() }?.let { " · ₹$it" } ?: ""
                            Text(
                                text = "${if (te) d.kind.labelTe else d.kind.labelEn} · $dueDisplay$amtText · ${if (te) "ప్రైవేట్" else "Private"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            if (d.ambiguous || missingDateOrTime) {
                                Text(
                                    text = if (te) "MOMO ఖాళీ తేదీలను ఊహించదు — దయచేసి క్రింద తేదీ మరియు సమయాన్ని ఎంచుకోండి." else "MOMO never invents missing dates — choose an exact date and time below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.statusWarning
                                )
                            }
                        }
                    }

                    // Crisp Editable Preview Card
                    Surface(
                        color = colors.bgSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (te) "వివరాలను సరిచూడండి" else "EDITABLE PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                            OutlinedTextField(
                                value = d.title,
                                onValueChange = { vm.updateDraftFields(title = it) },
                                label = { Text(if (te) "శీర్షిక" else "Title") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("captureTitleField")
                            )

                            Text(
                                text = if (te) "రకం" else "Record Kind",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                RecordKind.entries.forEach { k ->
                                    val lbl = if (te) k.labelTe else k.labelEn
                                    if (d.kind == k) {
                                        MomoPrimaryButton(
                                            label = lbl,
                                            onClick = { vm.updateDraftFields(kind = k) },
                                            singleLine = true,
                                            compactPadding = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        MomoSecondaryButton(
                                            label = lbl,
                                            onClick = { vm.updateDraftFields(kind = k) },
                                            singleLine = true,
                                            compactPadding = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            if (d.kind != RecordKind.MEMORY) {
                                val todayDate = LocalDate.of(2026, 12, 9)
                                val tomorrowDate = LocalDate.of(2026, 12, 10)
                                val dec12Date = LocalDate.of(2026, 12, 12)

                                Text(
                                    text = if (te) "తేదీ: ${d.dueDate?.toString() ?: "ఎంచుకోలేదు"}" else "Date: ${d.dueDate?.toString() ?: "Not set"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(
                                        (if (te) "ఈ రోజు (9 డిసెం)" else "Today (9 Dec)") to todayDate,
                                        (if (te) "రేపు (10 డిసెం)" else "Tomorrow") to tomorrowDate,
                                        (if (te) "12 డిసెం" else "12 Dec") to dec12Date
                                    ).forEach { (lbl, dateVal) ->
                                        val selected = d.dueDate == dateVal
                                        if (selected) {
                                            MomoPrimaryButton(
                                                label = lbl,
                                                onClick = { vm.updateDraftFields(dueDate = dateVal, dueTime = d.dueTime) },
                                                singleLine = true,
                                                compactPadding = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            MomoSecondaryButton(
                                                label = lbl,
                                                onClick = { vm.updateDraftFields(dueDate = dateVal, dueTime = d.dueTime) },
                                                singleLine = true,
                                                compactPadding = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = if (te) "సమయం: ${d.dueTime?.toString() ?: "ఎంచుకోలేదు"}" else "Time: ${d.dueTime?.toString() ?: "Not set"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    listOf(
                                        "9:00 AM" to LocalTime.of(9, 0),
                                        "5:30 PM" to LocalTime.of(17, 30),
                                        "7:00 PM" to LocalTime.of(19, 0)
                                    ).forEach { (lbl, timeVal) ->
                                        val selected = d.dueTime == timeVal
                                        if (selected) {
                                            MomoPrimaryButton(
                                                label = lbl,
                                                onClick = { vm.updateDraftFields(dueDate = d.dueDate, dueTime = timeVal) },
                                                singleLine = true,
                                                compactPadding = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            MomoSecondaryButton(
                                                label = lbl,
                                                onClick = { vm.updateDraftFields(dueDate = d.dueDate, dueTime = timeVal) },
                                                singleLine = true,
                                                compactPadding = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = d.notes,
                                onValueChange = { vm.updateDraftFields(notes = it) },
                                label = { Text(if (te) "నోట్స్ (ఐచ్ఛికం)" else "Notes (optional)") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("captureNotesField")
                            )
                        }
                    }

                    // Expandable Advanced Details
                    OutlinedButton(
                        onClick = { advancedExpanded = !advancedExpanded },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.btnSecBg, contentColor = colors.btnSecFg),
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = touchMin)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (te) "అదనపు వివరాలు (మొత్తం, మూల టెక్స్ట్)" else "Advanced Details (Amount, Source)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Icon(
                                imageVector = if (advancedExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }
                    }

                    AnimatedVisibility(visible = advancedExpanded) {
                        Surface(
                            color = colors.bgSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, colors.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = d.amountStr,
                                    onValueChange = { vm.updateDraftFields(amountStr = it) },
                                    label = { Text(if (te) "మొత్తం (₹ INR)" else "Amount (₹ INR)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = d.source,
                                    onValueChange = { vm.onDraftSourceEdited(it) },
                                    label = { Text(if (te) "మూల టెక్స్ట్ (మారిస్తే మళ్ళీ విశ్లేషించాలి)" else "Original source text (editing resets draft)") },
                                    minLines = 2,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("captureSourceEditField")
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (te) "గోప్యత: మీకు మాత్రమే · రిమైండర్: ${d.reminderPref}" else "Visibility: Private · Only You · Alert: ${d.reminderPref}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            vm.statusNotice?.let { msg ->
                Surface(
                    color = colors.statusSuccessBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("captureStatusNotice")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text(msg, style = MaterialTheme.typography.bodyMedium, color = colors.statusSuccess)
                        MomoSecondaryButton(
                            label = if (te) "ఈ రోజు జాబితాలో చూడండి" else "Back to Today",
                            onClick = { vm.navigateTo(AppDestination.TODAY) },
                            singleLine = true,
                            compactPadding = true
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        if (showPreview) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                MomoPrimaryButton(
                    label = primarySaveLabel,
                    onClick = { vm.confirmDraft() },
                    enabled = canConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("captureSaveBtn")
                )
                MomoSecondaryButton(
                    label = if (te) "రద్దు" else "Cancel",
                    onClick = { vm.navigateTo(AppDestination.TODAY) }
                )
            }
        }
    }
}
