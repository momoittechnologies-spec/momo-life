package com.momoit.momolife.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import com.momoit.momolife.core.*
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.LocalTouchMin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val te = vm.language == AppLanguage.TE
    val q = vm.memoryQuery.trim().lowercase()

    val filtered = vm.records.filter { rec ->
        (vm.memoryCategory == null || rec.kind == vm.memoryCategory) &&
            (q.isEmpty() || rec.titleEn.lowercase().contains(q) || rec.titleTe.lowercase().contains(q) || rec.notesEn.lowercase().contains(q))
    }
    val activeCurrent = filtered.filter { vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) != RecordBucket.HISTORICAL }
    val completedHistorical = filtered.filter { vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.HISTORICAL }

    var detailRecordId by remember { mutableStateOf<String?>(null) }
    var editingRecord by remember { mutableStateOf<LifeRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<LifeRecord?>(null) }
    var purgingRecord by remember { mutableStateOf<LifeRecord?>(null) }
    var exportedJson by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
    ) {
        MomoTopBar(
            title = if (te) "మెమరీ" else "Memory",
            trailing = {
                if (vm.memoryQuery.isNotBlank()) {
                    MomoSecondaryButton(
                        label = if (te) "తొలగించు" else "Clear",
                        onClick = { vm.updateMemoryQuery("") },
                        singleLine = true,
                        compactPadding = true
                    )
                } else {
                    IconButton(
                        onClick = { vm.navigateTo(AppDestination.CAPTURE) },
                        modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = if (te) "కొత్తది జోడించు" else "Add memory", tint = colors.textPrimary)
                    }
                }
            }
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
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

            OutlinedTextField(
                value = vm.memoryQuery,
                onValueChange = { vm.updateMemoryQuery(it) },
                placeholder = { Text(if (te) "వెతకండి (బీమా, అప్పు, మాదాపూర్)..." else "Search notes, renewals, loans...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memorySearchField")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                val cats = listOf<Pair<RecordKind?, String>>(
                    null to (if (te) "అన్నీ" else "All"),
                    RecordKind.TASK to (if (te) "పనులు" else "Tasks"),
                    RecordKind.RENEWAL to (if (te) "రెన్యూవల్స్" else "Renewals"),
                    RecordKind.LOAN to (if (te) "అప్పులు" else "Loans"),
                    RecordKind.MEMORY to (if (te) "నోట్స్" else "Notes")
                )
                cats.forEach { (kind, label) ->
                    if (vm.memoryCategory == kind) {
                        MomoPrimaryButton(label, onClick = { vm.memoryCategory = kind }, singleLine = true, compactPadding = true)
                    } else {
                        MomoSecondaryButton(label, onClick = { vm.memoryCategory = kind }, singleLine = true, compactPadding = true)
                    }
                }
            }

            if (activeCurrent.isNotEmpty()) {
                Text(
                    text = if (te) "ప్రస్తుత & క్రియాశీల అంశాలు" else "ACTIVE & CURRENT",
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
                        activeCurrent.forEachIndexed { idx, rec ->
                            val b = vm.clock.classifyBucket(rec.dueDate, rec.dueTime, rec.status, rec.kind)
                            val dueDisp = vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = touchMin)
                                    .clickable { detailRecordId = rec.id; vm.revealMasked = false }
                                    .padding(vertical = 12.dp)
                            ) {
                                Surface(color = if (b == RecordBucket.OVERDUE) colors.bgDue else colors.bgPersonal, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(iconForKind(rec.kind), contentDescription = null, tint = if (b == RecordBucket.OVERDUE) colors.accentDue else colors.accentPrimary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    val amt = rec.amountPaise?.let { " · ${formatInr(it)}" } ?: ""
                                    Text("$dueDisp$amt", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                    Text(
                                        text = if (te) "నిర్ధారణ: ${rec.confirmedAt}" else "Confirmed ${rec.confirmedAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                                if (b == RecordBucket.OVERDUE) MomoTagPill(if (te) "గడువు దాటింది" else "Overdue", colors.accentDue, colors.bgDue)
                            }
                            if (idx < activeCurrent.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }

            if (completedHistorical.isNotEmpty()) {
                Text(
                    text = if (te) "పూర్తయినవి & గత అంశాలు" else "COMPLETED & HISTORICAL",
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
                        completedHistorical.forEachIndexed { idx, rec ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = touchMin)
                                    .clickable { detailRecordId = rec.id; vm.revealMasked = false }
                                    .padding(vertical = 12.dp)
                            ) {
                                Surface(color = colors.bgPersonal, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(38.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(iconForKind(rec.kind), contentDescription = null, tint = colors.accentPrimary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    val previewTxt = rec.maskedPreview?.let { " · $it" } ?: ""
                                    Text("${rec.confirmedAt}$previewTxt", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                                if (rec.status == RecordStatus.COMPLETED) {
                                    MomoTagPill(if (te) "పూర్తయింది" else "Done", colors.statusSuccess, colors.statusSuccessBg)
                                }
                            }
                            if (idx < completedHistorical.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }

            if (activeCurrent.isEmpty() && completedHistorical.isEmpty()) {
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(32.dp))
                        Text(
                            text = if (te) "సరిపోలే మెమరీలు లేవు" else "No matching memories",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (te) "మరో శోధన పదంతో ప్రయత్నించండి లేదా ఫిల్టర్‌ను క్లియర్ చేయండి." else "Try another keyword or clear your search filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        MomoSecondaryButton(
                            label = if (te) "శోధనను క్లియర్ చేయి" else "Clear search & filters",
                            onClick = {
                                vm.updateMemoryQuery("")
                                vm.memoryCategory = null
                            }
                        )
                    }
                }
            }

            // Portable Local JSON Export card
            Surface(
                color = colors.bgSubtle,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (te) "డేటా పోర్టబిలిటీ" else "Your Data, Portable",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (te) "స్థానిక JSON ప్రివ్యూ చూడండి" else "Inspect local JSON export anytime",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    MomoSecondaryButton(
                        label = if (te) "JSON ఎగుమతి" else "Export Portable JSON",
                        onClick = { exportedJson = vm.exportVaultJson() },
                        singleLine = true,
                        compactPadding = true,
                        modifier = Modifier.testTag("memoryExportJsonBtn")
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    detailRecordId?.let { rid ->
        val rec = vm.repository.findById(rid)
        if (rec != null) {
            val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { detailRecordId = null },
                sheetState = detailSheetState,
                containerColor = colors.bgSurface,
                contentWindowInsets = { WindowInsets.navigationBars }
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MomoTagPill(if (te) "వ్యక్తిగతం మాత్రమే" else "Private · Only You", colors.accentPrimary, colors.bgPersonal)
                        MomoTagPill("v${rec.version}", colors.textSecondary, colors.bgSubtle)
                    }
                    Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    if (rec.maskedPreview != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (te) "సున్నితమైన సూచన" else "SENSITIVE REFERENCE", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                Text(if (vm.revealMasked) (rec.unmaskedValue ?: "") else rec.maskedPreview, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            }
                            MomoSecondaryButton(
                                label = if (vm.revealMasked) (if (te) "దాచు" else "Hide") else (if (te) "చూపించు" else "Reveal"),
                                onClick = { vm.revealMasked = !vm.revealMasked }
                            )
                        }
                    }
                    Text(if (te) rec.notesTe else rec.notesEn, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    val displaySource = if (rec.maskedPreview != null && !vm.revealMasked && rec.unmaskedValue != null) {
                        rec.source.replace(rec.unmaskedValue, rec.maskedPreview)
                    } else {
                        rec.source
                    }
                    Surface(
                        color = colors.bgSubtle,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (te) "మూలం: “$displaySource”" else "Source: “$displaySource”",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                            Text(
                                text = if (te) "నిర్ధారణ సమయం: ${rec.confirmedAt}" else "Confirmed: ${rec.confirmedAt}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MomoSecondaryButton(
                            label = if (te) "సవరించు" else "Edit",
                            onClick = { editingRecord = rec },
                            modifier = Modifier.weight(1f)
                        )
                        MomoSecondaryButton(
                            label = if (te) "తొలగించు" else "Delete",
                            onClick = { deletingRecord = rec },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    MomoDangerButton(
                        label = if (te) "శాశ్వతంగా చెరిపివేయి" else "Permanently Erase",
                        onClick = { purgingRecord = rec },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("memoryPurgeBtn")
                    )
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }

    editingRecord?.let { rec ->
        var editTitle by remember(rec.id) { mutableStateOf(if (te) rec.titleTe else rec.titleEn) }
        var editNotes by remember(rec.id) { mutableStateOf(if (te) rec.notesTe else rec.notesEn) }
        AlertDialog(
            onDismissRequest = { editingRecord = null },
            containerColor = colors.bgSurface,
            title = { Text(if (te) "సవరించు" else "Edit Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text(if (te) "శీర్షిక" else "Title") })
                    OutlinedTextField(value = editNotes, onValueChange = { editNotes = it }, label = { Text(if (te) "నోట్స్" else "Notes") })
                }
            },
            confirmButton = {
                MomoPrimaryButton(if (te) "సేవ్" else "Save", onClick = {
                    vm.editRecord(rec.id, editTitle, editNotes)
                    editingRecord = null
                })
            },
            dismissButton = {
                MomoSecondaryButton(if (te) "రద్దు" else "Cancel", onClick = { editingRecord = null })
            }
        )
    }

    deletingRecord?.let { rec ->
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            containerColor = colors.bgSurface,
            title = { Text(if (te) "రికార్డు తొలగించాలా?" else "Delete Record?") },
            text = { Text(if (te) rec.titleTe else rec.titleEn) },
            confirmButton = {
                MomoDangerButton(if (te) "తొలగించు" else "Delete", onClick = {
                    vm.deleteRecord(rec.id)
                    deletingRecord = null
                    detailRecordId = null
                })
            },
            dismissButton = {
                MomoSecondaryButton(if (te) "రద్దు" else "Cancel", onClick = { deletingRecord = null })
            }
        )
    }

    purgingRecord?.let { rec ->
        AlertDialog(
            onDismissRequest = { purgingRecord = null },
            containerColor = colors.bgSurface,
            title = { Text(if (te) "శాశ్వతంగా చెరిపివేయాలా?" else "Permanently Erase Record?") },
            text = {
                Text(
                    text = if (te) {
                        "“${rec.titleTe}” రికార్డు, దాని డ్రాఫ్ట్ రసీదు మరియు స్థానిక సింక్ క్యూ నుండి శాశ్వతంగా తొలగించబడతాయి. దీనిని వెనక్కి తీసుకోలేము."
                    } else {
                        "“${rec.titleEn}”, its draft receipt, and pending outbox history will be permanently erased from your encrypted vault. This cannot be undone."
                    }
                )
            },
            confirmButton = {
                MomoDangerButton(
                    label = if (te) "శాశ్వతంగా చెరిపివేయి" else "Confirm Permanent Erase",
                    onClick = {
                        vm.purgeRecordPermanently(rec.id)
                        purgingRecord = null
                        detailRecordId = null
                    },
                    modifier = Modifier.testTag("memoryConfirmPurgeBtn")
                )
            },
            dismissButton = {
                MomoSecondaryButton(if (te) "రద్దు" else "Cancel", onClick = { purgingRecord = null })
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
