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
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.core.*
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.LocalMomoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE
    val q = vm.memoryQuery.trim().lowercase()

    val filtered = vm.records.filter { rec ->
        (vm.memoryCategory == null || rec.kind == vm.memoryCategory) &&
            (q.isEmpty() || rec.titleEn.lowercase().contains(q) || rec.titleTe.lowercase().contains(q) || rec.notesEn.lowercase().contains(q))
    }
    val activeUpcoming = filtered.filter { vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) != RecordBucket.HISTORICAL }
    val pastNotes = filtered.filter { vm.clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind) == RecordBucket.HISTORICAL }

    var detailRecordId by remember { mutableStateOf<String?>(null) }
    var editingRecord by remember { mutableStateOf<LifeRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<LifeRecord?>(null) }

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
                    IconButton(onClick = { vm.navigateTo(AppDestination.CAPTURE) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add memory", tint = colors.textPrimary)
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
            OutlinedTextField(
                value = vm.memoryQuery,
                onValueChange = { vm.updateMemoryQuery(it) },
                placeholder = { Text(if (te) "వెతకండి (బీమా, అప్పు, మాదాపూర్)..." else "Search notes, renewals, loans...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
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
                        MomoPrimaryButton(label, onClick = { vm.memoryCategory = kind })
                    } else {
                        MomoSecondaryButton(label, onClick = { vm.memoryCategory = kind })
                    }
                }
            }

            if (activeUpcoming.isNotEmpty()) {
                Text(if (te) "ప్రస్తుత & రాబోయేవి" else "ACTIVE & UPCOMING", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        activeUpcoming.forEachIndexed { idx, rec ->
                            val b = vm.clock.classifyBucket(rec.dueDate, rec.dueTime, rec.status, rec.kind)
                            val dueDisp = vm.clock.formatNaturalDue(rec.dueDate, rec.dueTime, te, rec.snoozedLabel)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                }
                                if (b == RecordBucket.OVERDUE) MomoTagPill(if (te) "గడువు దాటింది" else "Overdue", colors.accentDue, colors.bgDue)
                            }
                            if (idx < activeUpcoming.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }

            if (pastNotes.isNotEmpty()) {
                Text(if (te) "సేవ్ చేసిన నోట్స్ & పాతవి" else "SAVED NOTES & PAST", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                Surface(
                    color = colors.bgSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        pastNotes.forEachIndexed { idx, rec ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                    Text(rec.confirmedAt, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                }
                                if (rec.status == RecordStatus.COMPLETED) {
                                    MomoTagPill(if (te) "పూర్తయింది" else "Done", colors.statusSuccess, colors.statusSuccessBg)
                                }
                            }
                            if (idx < pastNotes.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }

            if (activeUpcoming.isEmpty() && pastNotes.isEmpty()) {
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
            Spacer(Modifier.height(10.dp))
        }
    }

    detailRecordId?.let { rid ->
        val rec = vm.repository.findById(rid)
        if (rec != null) {
            ModalBottomSheet(onDismissRequest = { detailRecordId = null }, containerColor = colors.bgSurface) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MomoTagPill(if (te) "వ్యక్తిగతం మాత్రమే" else "Private · Only You", colors.accentPrimary, colors.bgPersonal)
                        MomoTagPill("v${rec.version}", colors.textSecondary, colors.bgSubtle)
                    }
                    Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
                    if (rec.maskedPreview != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text("SENSITIVE REFERENCE", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                Text(if (vm.revealMasked) (rec.unmaskedValue ?: "") else rec.maskedPreview, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            }
                            MomoSecondaryButton(
                                label = if (vm.revealMasked) "Hide" else "Reveal",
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
                    Text("Source: “$displaySource” · ${rec.confirmedAt}", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MomoSecondaryButton(if (te) "సవరించు" else "Edit", onClick = { editingRecord = rec }, modifier = Modifier.weight(1f))
                        MomoDangerButton(if (te) "తొలగించు" else "Delete", onClick = { deletingRecord = rec })
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    editingRecord?.let { rec ->
        var editTitle by remember(rec.id) { mutableStateOf(if (te) rec.titleTe else rec.titleEn) }
        var editNotes by remember(rec.id) { mutableStateOf(if (te) rec.notesTe else rec.notesEn) }
        AlertDialog(
            onDismissRequest = { editingRecord = null },
            title = { Text(if (te) "సవరించు" else "Edit Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Title") })
                    OutlinedTextField(value = editNotes, onValueChange = { editNotes = it }, label = { Text("Notes") })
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
            title = { Text(if (te) "రికార్డు తొలగించాలా?" else "Delete Sample Record?") },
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
}
