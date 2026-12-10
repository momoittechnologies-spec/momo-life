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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.core.*
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.BrandTokens
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.LocalTouchMin
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val haptics = LocalHapticFeedback.current
    val te = vm.language == AppLanguage.TE
    val snap = vm.clock.snapshot()
    val timeFmt = remember { DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH) }

    val activeTodayItems = vm.records
        .filter {
            val b = vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind)
            (b == RecordBucket.OVERDUE || b == RecordBucket.TODAY) && it.id !in vm.dismissedTodayIds
        }
        .sortedWith(
            compareBy<LifeRecord>(
                { if (vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.OVERDUE) 0 else 1 },
                { it.dueDate ?: LocalDate.MAX },
                { it.dueTime ?: LocalTime.MAX }
            )
        )
    val nextAction = activeTodayItems.firstOrNull()
    val laterTodayItems = activeTodayItems.drop(1)
    val overdueCount = activeTodayItems.count {
        vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.OVERDUE
    }
    val upcomingItems = vm.records.filter {
        vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.UPCOMING
    }
    val quickSlot = remember(snap.zonedNow) { vm.clock.suggestReplanSlots().firstOrNull() }

    var activeRowSheet by remember { mutableStateOf<LifeRecord?>(null) }
    var showQuickPrefsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
    ) {
        MomoTopBar(
            title = if (te) "ఈ రోజు" else "Today",
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MomoSecondaryButton(
                        label = if (te) "+ జతచేయి" else "+ Add",
                        onClick = { vm.navigateTo(AppDestination.CAPTURE) },
                        singleLine = true,
                        compactPadding = true,
                        modifier = Modifier.testTag("todayAddButton")
                    )
                    IconButton(
                        onClick = { showQuickPrefsSheet = true },
                        modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                    ) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = if (te) "సెట్టింగ్స్ & సౌలభ్యం" else "Appearance & Comfort",
                            tint = colors.textPrimary
                        )
                    }
                }
            }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            vm.statusNotice?.let { notice ->
                Surface(color = colors.statusSuccessBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(notice, style = MaterialTheme.typography.bodyMedium, color = colors.statusSuccess, modifier = Modifier.padding(12.dp))
                }
            }

            if (nextAction == null) {
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 28.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.statusSuccess)
                        Text(
                            text = if (te) "ఈ రోజు అత్యవసర పనులేమీ లేవు" else "Nothing urgent for today",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (te) "కొత్త గుర్తును ఎప్పుడైనా + జతచేయి ద్వారా జోడించండి." else "Tap + Add whenever something comes to mind.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            } else {
                val topBucket = vm.clock.classifyBucket(nextAction.dueDate, nextAction.dueTime, nextAction.status, nextAction.kind)
                val isMissed = topBucket == RecordBucket.OVERDUE
                val timeStr = nextAction.dueTime?.format(timeFmt)
                val statusLabel = when {
                    isMissed && timeStr != null -> if (te) "తప్పిపోయింది · $timeStr" else "Missed at $timeStr"
                    isMissed -> if (te) "తప్పిపోయింది" else "Missed"
                    timeStr != null -> timeStr
                    else -> vm.clock.formatNaturalDue(nextAction.dueDate, nextAction.dueTime, te, nextAction.snoozedLabel)
                }
                val amt = nextAction.amountPaise?.let { " · ${formatInr(it)}" } ?: ""

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (te) "తదుపరి పని" else "NEXT ACTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                    Surface(
                        color = colors.bgSurface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nextActionCard")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (te) nextAction.titleTe else nextAction.titleEn,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "$statusLabel$amt",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isMissed) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isMissed) colors.accentDue else colors.textSecondary
                                )
                            }

                            val quickTimeStr = quickSlot?.time?.format(timeFmt)
                            val primaryLabel = if (te) "పూర్తయింది" else "Mark done"
                            val moveLabel = if (quickTimeStr != null) {
                                if (te) "${quickTimeStr}కి మార్చు" else "Move to $quickTimeStr"
                            } else {
                                if (te) "మంచి సమయం ఎంచుకోండి" else "Find a better time"
                            }

                            if (vm.comfortMode || te) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    MomoPrimaryButton(
                                        label = primaryLabel,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.markCompleted(nextAction.id)
                                        },
                                        singleLine = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    MomoSecondaryButton(
                                        label = moveLabel,
                                        onClick = { vm.openReplanForRecord(nextAction.id) },
                                        singleLine = false,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MomoPrimaryButton(
                                        label = primaryLabel,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.markCompleted(nextAction.id)
                                        },
                                        singleLine = false,
                                        compactPadding = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MomoSecondaryButton(
                                        label = moveLabel,
                                        onClick = { vm.openReplanForRecord(nextAction.id) },
                                        singleLine = false,
                                        compactPadding = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.dismissFromToday(nextAction.id)
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minWidth = touchMin, minHeight = touchMin)
                            ) {
                                Text(
                                    text = if (te) "ఇప్పుడు వదిలివేయి" else "Dismiss",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                if (laterTodayItems.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (te) "ఈ రోజు తర్వాత" else "LATER TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                        Surface(
                            color = colors.bgSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, colors.borderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                                laterTodayItems.forEachIndexed { idx, rec ->
                                    val recBucket = vm.clock.classifyBucket(rec.dueDate, rec.dueTime, rec.status, rec.kind)
                                    val recTime = rec.dueTime?.format(timeFmt)
                                    val recPrefix = when {
                                        recBucket == RecordBucket.OVERDUE && recTime != null ->
                                            if (te) "తప్పిపోయింది · $recTime" else "Missed · $recTime"
                                        recBucket == RecordBucket.OVERDUE ->
                                            if (te) "తప్పిపోయింది" else "Missed"
                                        recTime != null -> recTime
                                        else -> vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel)
                                    }
                                    val titleTxt = if (te) rec.titleTe else rec.titleEn
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = touchMin)
                                            .clickable { activeRowSheet = rec }
                                            .padding(vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "$recPrefix · $titleTxt",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = if (te) "ఎంపికలు" else "Options",
                                            tint = colors.textMuted
                                        )
                                    }
                                    if (idx < laterTodayItems.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                                }
                            }
                        }
                    }
                }

                // Concise one-line Personal Brief placed calmly below actions
                val laterCount = laterTodayItems.size
                val briefLine = when {
                    te && overdueCount > 0 && laterCount > 0 ->
                        "9 డిసెంబర్ · $overdueCount తప్పిపోయింది, $laterCount తర్వాత"
                    te && overdueCount > 0 ->
                        "9 డిసెంబర్ · $overdueCount అంశం సమయం దాటింది"
                    te ->
                        "9 డిసెంబర్ · ${laterCount + 1} పని సమయానికి ఉంది"
                    overdueCount > 0 && laterCount > 0 ->
                        "${snap.formattedDateEn} · $overdueCount missed, $laterCount later today"
                    overdueCount > 0 ->
                        "${snap.formattedDateEn} · 1 missed item waiting"
                    else ->
                        "${snap.formattedDateEn} · ${laterCount + 1} item${if (laterCount > 0) "s" else ""} on track"
                }
                Surface(
                    color = colors.bgSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrandTokens.IntelligenceViolet.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = briefLine,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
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
        val rowSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeRowSheet = null },
            sheetState = rowSheetState,
            containerColor = colors.bgSurface,
            contentWindowInsets = { WindowInsets.navigationBars }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                Text(vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                MomoPrimaryButton(if (te) "పూర్తయింది" else "Mark Done", onClick = { vm.markCompleted(rec.id); activeRowSheet = null }, modifier = Modifier.fillMaxWidth())
                MomoSecondaryButton(if (te) "+1 గంట వాయిదా" else "Snooze +1 hour", onClick = { vm.snoozeOneHour(rec.id); activeRowSheet = null }, modifier = Modifier.fillMaxWidth())
                MomoSecondaryButton(
                    label = if (te) "మంచి సమయం ఎంచుకోండి" else "Find a better time",
                    onClick = {
                        val tappedId = rec.id
                        activeRowSheet = null
                        vm.openReplanForRecord(tappedId)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                MomoSecondaryButton(if (te) "వివరాలు చూడు" else "Open in Memory", onClick = { activeRowSheet = null; vm.openMemoryDetail(rec.id) }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    vm.replanTargetId?.let { tid ->
        val target = vm.records.firstOrNull { it.id == tid }
        if (target != null) {
            val slots = remember(snap.zonedNow) { vm.clock.suggestReplanSlots() }
            var selectedSlot by remember(tid, slots) { mutableStateOf(slots.first()) }
            val replanSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { vm.dismissReplan() },
                sheetState = replanSheetState,
                containerColor = colors.bgSurface,
                contentWindowInsets = { WindowInsets.navigationBars }
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    MomoTagPill(if (te) "నిశ్శబ్ద వేళలు: 10 PM – 7 AM" else "Quiet Hours Respected: 10 PM – 7 AM", colors.accentDue, colors.bgDue)
                    Text(if (te) "మంచి సమయం ఎంచుకోండి" else "Find a Better Time", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    Surface(
                        color = colors.bgPersonal,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (te) target.titleTe else target.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.testTag("replanTargetTitle")
                            )
                            Text(
                                text = vm.clock.formatNaturalDue(target.dueDate, target.dueTime, te, target.snoozedLabel),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                    slots.forEach { slot ->
                        val sel = selectedSlot == slot
                        val lbl = if (te) slot.labelTe else slot.labelEn
                        Surface(
                            color = if (sel) colors.bgAi else colors.bgSubtle,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, if (sel) colors.accentAi else colors.borderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSlot = slot }
                        ) {
                            Text(lbl, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, modifier = Modifier.padding(14.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MomoPrimaryButton(
                            label = if (te) "కొత్త సమయాన్ని నిర్ధారించు" else "Confirm New Time",
                            onClick = { vm.confirmReplan(selectedSlot.date, selectedSlot.time) },
                            singleLine = true,
                            compactPadding = true,
                            modifier = Modifier.weight(1f)
                        )
                        MomoSecondaryButton(
                            label = if (te) "రద్దు" else "Cancel",
                            onClick = { vm.dismissReplan() }
                        )
                    }
                    Spacer(Modifier.height(40.dp))
                }
            }
        }
    }

    if (showQuickPrefsSheet) {
        var showDiagnostics by remember { mutableStateOf(false) }
        var confirmRestore by remember { mutableStateOf(false) }
        var exportedJson by remember { mutableStateOf<String?>(null) }
        val prefsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        LaunchedEffect(Unit) { vm.refreshDeviceCapabilities() }
        ModalBottomSheet(
            onDismissRequest = { showQuickPrefsSheet = false },
            sheetState = prefsSheetState,
            containerColor = colors.bgSurface,
            contentWindowInsets = { WindowInsets.navigationBars }
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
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

                // Device Tier & Notifications Readiness
                val report = vm.deviceReport
                Surface(
                    color = colors.bgSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prefsDeviceTierCard")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (te) "పరికరం & నోటిఫికేషన్లు" else "DEVICE & NOTIFICATIONS",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                            MomoTagPill(
                                text = if (te) report.tier.labelTe else report.tier.labelEn,
                                fg = colors.accentPrimary,
                                bg = colors.bgPersonal
                            )
                        }
                        Text(
                            text = "${report.manufacturer} ${report.model} · ${report.totalRamMb} MB RAM (${report.availableRamMb} MB free)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                        val notifStatus = if (report.notificationPermissionGranted) {
                            if (te) "నోటిఫికేషన్ అనుమతి ఉంది" else "Notifications: Allowed"
                        } else {
                            if (te) "నోటిఫికేషన్ అనుమతి అవసరం" else "Notifications: Permission not granted"
                        }
                        val dozeStatus = if (report.batteryOptimizationIgnored) {
                            if (te) "Doze మినహాయింపు ఉంది" else "Doze: Unrestricted"
                        } else {
                            if (te) "బ్యాటరీ ఆప్టిమైజేషన్ (Doze)" else "Doze: Battery optimized"
                        }
                        val alarmStatus = if (report.exactAlarmAllowed) {
                            if (te) "ఖచ్చితమైన అలారం సిద్ధం" else "Exact alarms: Ready"
                        } else {
                            if (te) "WorkManager ఫాల్‌బ్యాక్" else "Alarms: WorkManager fallback"
                        }
                        Text(
                            text = "$notifStatus · $dozeStatus · $alarmStatus",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = if (report.comfortRecommended) {
                                if (te) "ఈ పరికరానికి కంఫర్ట్ మోడ్ సిఫార్సు చేయబడింది" else "Comfort Mode recommended for this device"
                            } else {
                                if (te) "ప్రామాణిక మరియు కంఫర్ట్ మోడ్ రెండూ సాఫీగా పనిచేస్తాయి" else "Standard & Comfort layouts supported smoothly"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accentAi
                        )
                    }
                }

                // Offline / Sync Outbox Status
                Surface(
                    color = colors.bgSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prefsSyncCard")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (te) "ఆఫ్‌లైన్ & సింక్ అవుట్‌బాక్స్" else "OFFLINE & SYNC OUTBOX",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (te) "ఆఫ్‌లైన్ మోడ్ (సిమ్యులేషన్)" else "Offline Mode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (te) "పెండింగ్ సింక్ మార్పులు: ${vm.pendingSyncCount}" else "Pending outbox ops: ${vm.pendingSyncCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary,
                                    modifier = Modifier.testTag("prefsPendingSyncText")
                                )
                            }
                            Switch(
                                checked = vm.isOfflineMode,
                                onCheckedChange = { vm.toggleOfflineMode() },
                                modifier = Modifier.testTag("prefsOfflineSwitch")
                            )
                        }
                        MomoSecondaryButton(
                            label = if (te) "అవుట్‌బాక్స్ సింక్ చేయి (సిమ్యులేటెడ్)" else "Sync Outbox (Simulated)",
                            onClick = { vm.syncNowSimulated() },
                            singleLine = true,
                            compactPadding = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prefsSyncBtn")
                        )
                        vm.lastSyncSummary?.let { syncMsg ->
                            Text(
                                text = syncMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                modifier = Modifier.testTag("prefsLastSyncSummary")
                            )
                        }
                    }
                }

                // Vault Health, Portable JSON Export & 100-Case AI Eval
                Surface(
                    color = colors.bgSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (te) vm.vaultHealth.consumerSummaryTe else vm.vaultHealth.consumerSummaryEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MomoSecondaryButton(
                                label = if (te) "JSON ఎగుమతి" else "Export JSON",
                                onClick = { exportedJson = vm.exportVaultJson() },
                                singleLine = true,
                                compactPadding = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prefsExportJsonBtn")
                            )
                            MomoPrimaryButton(
                                label = if (te) "100-కేసుల AI పరీక్ష" else "Run 100-Case AI Eval",
                                onClick = { vm.runIntelligenceBenchmark() },
                                useAiAccent = true,
                                singleLine = true,
                                compactPadding = true,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("prefsRunEvalBtn")
                            )
                        }
                        vm.benchmarkReport?.let { rep ->
                            Surface(
                                color = colors.bgAi,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.accentAi.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prefsBenchmarkResult")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (te) rep.summaryTe else rep.summaryEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${rep.englishCases} EN + ${rep.teluguCases} TE · ${rep.passedCases}/${rep.totalCases} passed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.accentAi
                                    )
                                }
                            }
                        }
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
                Spacer(Modifier.height(40.dp))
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
        exportedJson?.let { json ->
            MomoPortableJsonDialog(
                jsonText = json,
                telugu = te,
                onDismiss = { exportedJson = null }
            )
        }
    }
}
