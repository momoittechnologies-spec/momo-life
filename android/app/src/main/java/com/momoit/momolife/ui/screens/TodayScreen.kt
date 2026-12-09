package com.momoit.momolife.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.core.*
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.BrandTokens
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.LocalTouchMin
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val haptics = LocalHapticFeedback.current
    val te = vm.language == AppLanguage.TE
    val snap = vm.clock.snapshot()

    val todayItems = vm.records.filter {
        val b = vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind)
        b == RecordBucket.OVERDUE || b == RecordBucket.TODAY
    }
    val overdueItems = todayItems.filter { vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.OVERDUE }
    val upcomingItems = vm.records.filter { vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.UPCOMING }

    var activeRowSheet by remember { mutableStateOf<LifeRecord?>(null) }
    var showReplanSheet by remember { mutableStateOf(false) }
    var showQuickPrefsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
    ) {
        MomoTopBar(
            title = if (te) "ఈ రోజు" else "Today",
            trailing = {
                IconButton(
                    onClick = { showQuickPrefsSheet = true },
                    modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Appearance & Comfort", tint = colors.textPrimary)
                }
            }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            Column {
                val greet = if (te) snap.greetingTe else snap.greetingEn
                val dateLine = if (te) "${snap.formattedDateTe} · ${snap.formattedTime12}" else "${snap.formattedDateEn} · ${snap.formattedTime12}"
                Text("$greet, ${vm.userName}", style = MaterialTheme.typography.displaySmall, color = colors.textPrimary)
                Spacer(Modifier.height(2.dp))
                Text(dateLine, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }

            // Conversational, non-repetitive Personal Brief
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .background(colors.bgSubtle)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(BrandTokens.IntelligenceViolet)
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    MomoTagPill(
                        text = if (te) "వ్యక్తిగత సారాంశం" else "Personal Brief",
                        fg = colors.accentAi,
                        bg = colors.bgAi
                    )
                    val briefMsg = when {
                        todayItems.isEmpty() -> if (te) "ఈ రోజుకు ముఖ్యమైన పనులన్నీ పూర్తయ్యాయి. ప్రశాంతంగా విశ్రాంతి తీసుకోండి." else "Nothing urgent left on your plate today. Capture a thought or enjoy a calm evening."
                        overdueItems.isNotEmpty() -> if (te) "ఒక పని గడువు దాటింది—దానిని సాయంత్రానికి మార్చుకుంటే మీ రోజు ప్రశాంతంగా ఉంటుంది." else "A light afternoon ahead—once you pick a gentler time for what slipped earlier, your evening stays free."
                        else -> if (te) "మీ పనులన్నీ సమయానికి తగినట్లుగా ఉన్నాయి." else "Everything today is right on schedule. Your evening stays open unless you want to plan ahead."
                    }
                    Text(briefMsg, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    if (overdueItems.isNotEmpty()) {
                        if (vm.comfortMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                MomoPrimaryButton(
                                    label = if (te) "మంచి సమయం ఎంచుకోండి" else "Find a better time",
                                    onClick = { showReplanSheet = true },
                                    useAiAccent = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                MomoSecondaryButton(
                                    label = if (te) "MOMO AI" else "Ask MOMO AI",
                                    onClick = { vm.navigateTo(AppDestination.MOMO_AI) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MomoPrimaryButton(
                                    label = if (te) "మంచి సమయం ఎంచుకోండి" else "Find a better time",
                                    onClick = { showReplanSheet = true },
                                    useAiAccent = true
                                )
                                MomoSecondaryButton(
                                    label = if (te) "MOMO AI" else "Ask MOMO AI",
                                    onClick = { vm.navigateTo(AppDestination.MOMO_AI) }
                                )
                            }
                        }
                    }
                }
            }

            // Inline Quick Capture bar
            MomoComposerBar(
                value = vm.quickCaptureText,
                onValueChange = { vm.updateQuickCapture(it) },
                placeholder = if (te) "ఏదైనా చెప్పండి..." else "Tell me anything...",
                onSubmit = { vm.openQuickCaptureToDraft() },
                onVoiceHint = { vm.navigateTo(AppDestination.MOMO_AI) }
            )

            vm.statusNotice?.let { notice ->
                Surface(color = colors.statusSuccessBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(notice, style = MaterialTheme.typography.bodyMedium, color = colors.statusSuccess, modifier = Modifier.padding(12.dp))
                }
            }

            if (todayItems.isEmpty()) {
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.statusSuccess)
                        Text(if (te) "ఈ రోజు పనులన్నీ పూర్తయ్యాయి" else "You are all clear for today", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(if (te) "కొత్త ఆలోచనను ఎప్పుడైనా నమోదు చేయవచ్చు." else "Capture a note or ask MOMO AI anytime.", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                }
            } else {
                Text(
                    text = if (te) "ఈ రోజు ముఖ్యమైనవి" else "NEEDS ATTENTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        todayItems.forEachIndexed { idx, rec ->
                            val b = vm.clock.classifyBucket(rec.dueDate, rec.dueTime, rec.status, rec.kind)
                            val dueDisp = vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeRowSheet = rec }
                                    .padding(vertical = 10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .sizeIn(minWidth = touchMin, minHeight = touchMin)
                                        .clip(CircleShape)
                                        .border(1.5.dp, colors.borderStrong, CircleShape)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.markCompleted(rec.id)
                                        }
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Mark done", tint = colors.accentPrimary, modifier = Modifier.size(18.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    val amt = rec.amountPaise?.let { " · ${formatInr(it)}" } ?: ""
                                    Text("$dueDisp$amt", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                                if (b == RecordBucket.OVERDUE) {
                                    MomoTagPill(
                                        text = if (te) "గడువు దాటింది" else "Overdue",
                                        fg = colors.accentDue,
                                        bg = colors.bgDue
                                    )
                                }
                            }
                            if (idx < todayItems.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }

            if (upcomingItems.isNotEmpty()) {
                Text(
                    text = if (te) "తర్వాతి అంశాలు" else "COMING UP",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        upcomingItems.take(2).forEachIndexed { idx, rec ->
                            val dueDisp = vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.openMemoryDetail(rec.id) }
                                    .padding(vertical = 12.dp)
                            ) {
                                Surface(color = colors.bgPersonal, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(iconForKind(rec.kind), contentDescription = null, tint = colors.accentPrimary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    val amt = rec.amountPaise?.let { " · ${formatInr(it)}" } ?: ""
                                    Text("$dueDisp$amt", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                            }
                            if (idx == 0 && upcomingItems.size > 1) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }

    activeRowSheet?.let { rec ->
        ModalBottomSheet(onDismissRequest = { activeRowSheet = null }, containerColor = colors.bgSurface) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                Text(vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                MomoPrimaryButton(if (te) "పూర్తయింది" else "Mark Done", onClick = { vm.markCompleted(rec.id); activeRowSheet = null }, modifier = Modifier.fillMaxWidth())
                MomoSecondaryButton(if (te) "+1 గంట వాయిదా" else "Snooze +1 hour", onClick = { vm.snoozeOneHour(rec.id); activeRowSheet = null }, modifier = Modifier.fillMaxWidth())
                MomoSecondaryButton(if (te) "మంచి సమయం ఎంచుకోండి" else "Find a better time", onClick = { activeRowSheet = null; showReplanSheet = true }, modifier = Modifier.fillMaxWidth())
                MomoSecondaryButton(if (te) "వివరాలు చూడు" else "Open in Memory", onClick = { activeRowSheet = null; vm.openMemoryDetail(rec.id) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showReplanSheet) {
        val target = overdueItems.firstOrNull() ?: todayItems.firstOrNull()
        var chosen by remember { mutableStateOf(LocalTime.of(19, 30)) }
        var chosenDate by remember { mutableStateOf(LocalDate.of(2026, 12, 9)) }
        ModalBottomSheet(onDismissRequest = { showReplanSheet = false }, containerColor = colors.bgSurface) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                MomoTagPill(if (te) "నిశ్శబ్ద వేళలు: 10 PM – 7 AM" else "Quiet Hours Respected: 10 PM – 7 AM", colors.accentDue, colors.bgDue)
                Text(if (te) "మంచి సమయం ఎంచుకోండి" else "Find a Better Time", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                listOf(
                    Triple(LocalDate.of(2026, 12, 9), LocalTime.of(19, 30), if (te) "ఈ రోజు రాత్రి 7:30 PM · ఖాళీ సమయం" else "Tonight · 7:30 PM — Free evening slot"),
                    Triple(LocalDate.of(2026, 12, 9), LocalTime.of(20, 30), if (te) "ఈ రోజు రాత్రి 8:30 PM" else "Tonight · 8:30 PM — Calm evening window"),
                    Triple(LocalDate.of(2026, 12, 10), LocalTime.of(8, 30), if (te) "రేపు ఉదయం 8:30 AM" else "Tomorrow · 8:30 AM — Fresh morning start")
                ).forEach { (d, t, lbl) ->
                    val sel = chosen == t && chosenDate == d
                    Surface(
                        color = if (sel) colors.bgAi else colors.bgSubtle,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, if (sel) colors.accentAi else colors.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { chosenDate = d; chosen = t }
                    ) {
                        Text(lbl, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, modifier = Modifier.padding(14.dp))
                    }
                }
                MomoPrimaryButton(
                    label = if (te) "కొత్త సమయాన్ని నిర్ధారించు" else "Confirm New Time",
                    onClick = {
                        target?.let { vm.reschedule(it.id, chosenDate, chosen) }
                        showReplanSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showQuickPrefsSheet) {
        var showDiagnostics by remember { mutableStateOf(false) }
        var confirmRestore by remember { mutableStateOf(false) }
        ModalBottomSheet(onDismissRequest = { showQuickPrefsSheet = false }, containerColor = colors.bgSurface) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                Text(if (te) "సెట్టింగ్స్ & సౌలభ్యం" else "Appearance & Comfort", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ThemePreference.entries.forEach { pref ->
                        val lbl = pref.name.lowercase().replaceFirstChar { it.uppercase() }
                        if (vm.themePreference == pref) {
                            MomoPrimaryButton(lbl, onClick = { vm.updateTheme(pref) }, modifier = Modifier.weight(1f))
                        } else {
                            MomoSecondaryButton(lbl, onClick = { vm.updateTheme(pref) }, modifier = Modifier.weight(1f))
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (te) "కంఫర్ట్ మోడ్ (Easy View)" else "Comfort Mode (Easy View)", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(if (te) "పెద్ద అక్షరాలు & 54dp బటన్లు" else "1.24x typography & 54dp touch targets", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                    Switch(checked = vm.comfortMode, onCheckedChange = { vm.toggleComfortMode() })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MomoSecondaryButton("English", onClick = { vm.updateLanguage(AppLanguage.EN) }, modifier = Modifier.weight(1f))
                    MomoSecondaryButton("తెలుగు", onClick = { vm.updateLanguage(AppLanguage.TE) }, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(color = colors.borderSubtle)
                Surface(
                    color = colors.bgSubtle,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (te) vm.vaultHealth.consumerSummaryTe else vm.vaultHealth.consumerSummaryEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MomoSecondaryButton(
                                label = if (showDiagnostics) "Hide Details" else "Storage Details",
                                onClick = { showDiagnostics = !showDiagnostics },
                                singleLine = true,
                                compactPadding = true,
                                modifier = Modifier.weight(1f)
                            )
                            MomoSecondaryButton(
                                label = if (te) "నమూనా డేటా" else "Restore Samples",
                                onClick = { confirmRestore = true },
                                singleLine = true,
                                compactPadding = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (showDiagnostics) {
                            Text(vm.vaultHealth.diagnosticDetail, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        if (confirmRestore) {
            AlertDialog(
                onDismissRequest = { confirmRestore = false },
                title = { Text(if (te) "నమూనా డేటాను పునరుద్ధరించాలా?" else "Restore Sample Items?") },
                text = { Text(if (te) "ప్రస్తుత జాబితాను మళ్ళీ నమూనా అంశాలతో భర్తీ చేస్తుంది." else "Replaces current local records with the initial synthetic sample items.") },
                confirmButton = {
                    MomoDangerButton(if (te) "పునరుద్ధరించు" else "Restore", onClick = {
                        confirmRestore = false
                        vm.restoreSampleData()
                    })
                },
                dismissButton = {
                    MomoSecondaryButton(if (te) "రద్దు" else "Cancel", onClick = { confirmRestore = false })
                }
            )
        }
    }
}
