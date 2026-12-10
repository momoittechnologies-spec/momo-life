package com.momoit.momolife.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Note
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.R
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.LocalTouchMin

@Composable
fun MomoAiScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val touchMin = LocalTouchMin.current
    val te = vm.language == AppLanguage.TE
    val prompts = if (te) {
        listOf(
            "ఈ రోజు ఏ పనులు ఉన్నాయి?",
            "12 డిసెంబర్ 10 AM కి కరెంట్ బిల్లు కట్టాలని గుర్తు చేయి",
            "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను"
        )
    } else {
        listOf(
            "What's left for today?",
            "Remind me to pay electricity bill on 12 Dec at 10 AM",
            "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను"
        )
    }

    var dismissedDraftIds by remember { mutableStateOf(setOf<String>()) }
    var confirmedDraftIds by remember { mutableStateOf(setOf<String>()) }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                vm.updateAiComposer(spoken)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .imePadding()
    ) {
        MomoTopBar(
            title = "MOMO AI",
            trailing = {
                MomoSecondaryButton(
                    label = if (te) "కొత్త చాట్" else "New Chat",
                    onClick = { vm.clearAiChat() },
                    singleLine = true,
                    compactPadding = true
                )
            }
        )

        // Honest capability badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.brand_symbol_color),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            MomoTagPill(
                text = if (te) "ఆఫ్‌లైన్ డెటర్మినిస్టిక్ డెమో — క్లౌడ్ AI కాల్స్ లేవు" else "Offline deterministic demo — zero cloud AI calls",
                fg = colors.accentAi,
                bg = colors.bgAi
            )
        }

        vm.aiSafetyNotice?.let { notice ->
            Surface(
                color = colors.statusDangerBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.statusDanger),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp)
                    .testTag("aiSafetyNoticeBanner")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.statusDanger)
                        Text(
                            text = if (te) "భద్రతా సూచన" else "Safety Notice",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.statusDanger
                        )
                    }
                    Text(notice, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                    MomoSecondaryButton(
                        label = if (te) "తొలగించు" else "Dismiss",
                        onClick = { vm.clearAiSafetyNotice() },
                        singleLine = true,
                        compactPadding = true,
                        modifier = Modifier.testTag("aiSafetyDismissBtn")
                    )
                }
            }
        }

        if (vm.aiMessages.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.brand_symbol_color),
                    contentDescription = "MOMO AI",
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (te) "ఈ రోజు నేను ఎలా సహాయపడగలను?" else "How can I help today?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (te) {
                        "మీ రిమైండర్ల గురించి అడగండి లేదా ఏదైనా టైప్ చేయండి — నిర్ధారించే ముందు ప్రతి మార్పును చూపిస్తాము."
                    } else {
                        "Ask about your saved reminders or type a note — every action stays a draft until you confirm."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(18.dp))
                prompts.forEach { p ->
                    MomoSecondaryButton(
                        label = p,
                        onClick = { vm.sendAiMessage(p) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        } else {
            val listState = rememberLazyListState()
            LaunchedEffect(vm.aiMessages.size, vm.isAiThinking) {
                if (vm.aiMessages.isNotEmpty()) {
                    listState.scrollToItem(vm.aiMessages.lastIndex)
                }
            }
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(vm.aiMessages, key = { it.id }) { msg ->
                    if (msg.isUser) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Surface(
                                color = colors.btnPrimaryBg,
                                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 5.dp),
                                modifier = Modifier.widthIn(max = 300.dp)
                            ) {
                                Text(
                                    text = if (te) msg.textTe else msg.textEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.btnPrimaryFg,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = colors.bgSurface,
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 5.dp),
                            border = BorderStroke(1.dp, colors.borderSubtle),
                            modifier = Modifier.widthIn(max = 330.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Image(painter = painterResource(R.drawable.brand_symbol_color), contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (te) "MOMO AI · ఆఫ్‌లైన్ డెమో" else "MOMO AI · Offline Deterministic",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                                Text(if (te) msg.textTe else msg.textEn, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)

                                msg.sourceRecordIds.forEach { sid ->
                                    val rec = vm.repository.findById(sid)
                                    if (rec != null) {
                                        OutlinedButton(
                                            onClick = { vm.openMemoryDetail(rec.id) },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.btnSecBg, contentColor = colors.btnSecFg),
                                            border = BorderStroke(1.dp, colors.borderSubtle),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = touchMin)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Note, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                msg.proposal?.let { prop ->
                                    if (prop.draftId in dismissedDraftIds) {
                                        MomoTagPill(
                                            text = if (te) "రద్దు చేయబడింది — డ్రాఫ్ట్ సేవ్ కాలేదు" else "Cancelled — draft not saved",
                                            fg = colors.textSecondary,
                                            bg = colors.bgSubtle
                                        )
                                    } else if (prop.draftId in confirmedDraftIds) {
                                        MomoTagPill(
                                            text = if (te) "నిర్ధారించబడింది & సేవ్ చేయబడింది" else "Confirmed & saved to vault",
                                            fg = colors.statusSuccess,
                                            bg = colors.statusSuccessBg
                                        )
                                    } else {
                                        val needsDateOrTime = (prop.kind == RecordKind.TASK || prop.kind == RecordKind.RENEWAL) &&
                                            (prop.dueDate == null || prop.dueTime == null)
                                        val dueText = vm.clock.formatNaturalDue(prop.dueDate, prop.dueTime, te)
                                        val amtSuffix = prop.amountStr.takeIf { it.isNotBlank() }?.let { " · ₹$it" } ?: ""
                                        Surface(
                                            color = if (prop.ambiguous || needsDateOrTime) colors.statusWarningBg else colors.bgAi,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(
                                                1.2.dp,
                                                if (prop.ambiguous || needsDateOrTime) colors.statusWarning else colors.accentAi.copy(alpha = 0.5f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("aiTargetConfirmCard")
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(12.dp)) {
                                                MomoTagPill(
                                                    text = if (te) "లక్ష్య నిర్ధారణ కార్డు" else "Target Confirmation",
                                                    fg = if (prop.ambiguous || needsDateOrTime) colors.statusWarning else colors.accentAi,
                                                    bg = colors.bgSurface
                                                )
                                                Text(
                                                    text = if (te) "ప్రభావితమయ్యే అంశం:" else "Will create / save draft:",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.textMuted
                                                )
                                                Text(
                                                    text = prop.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = colors.textPrimary,
                                                    modifier = Modifier.testTag("aiTargetTitle")
                                                )
                                                Text(
                                                    text = "${if (te) prop.kind.labelTe else prop.kind.labelEn} · $dueText$amtSuffix",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textSecondary
                                                )
                                                if (prop.ambiguous || needsDateOrTime) {
                                                    Text(
                                                        text = if (te) {
                                                            "ఖచ్చితమైన తేదీ/సమయం లేదు — Capture లో ఎంచుకోండి."
                                                        } else {
                                                            "Exact date & time needed — tap Edit in Capture to choose."
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = colors.statusWarning
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    MomoPrimaryButton(
                                                        label = if (te) "నిర్ధారించు" else "Confirm",
                                                        onClick = {
                                                            vm.confirmDraft(prop) { vm.openProposalInCapture(prop) }
                                                            confirmedDraftIds = confirmedDraftIds + prop.draftId
                                                        },
                                                        enabled = !prop.ambiguous && !needsDateOrTime,
                                                        useAiAccent = true,
                                                        singleLine = true,
                                                        compactPadding = true,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("aiProposalConfirmBtn")
                                                    )
                                                    MomoSecondaryButton(
                                                        label = if (te) "Capture లో సవరించు" else "Edit in Capture",
                                                        onClick = { vm.openProposalInCapture(prop) },
                                                        singleLine = true,
                                                        compactPadding = true,
                                                        modifier = Modifier.weight(1.2f)
                                                    )
                                                }
                                                MomoSecondaryButton(
                                                    label = if (te) "రద్దు" else "Cancel",
                                                    onClick = { dismissedDraftIds = dismissedDraftIds + prop.draftId },
                                                    singleLine = true,
                                                    compactPadding = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (vm.isAiThinking) {
                    item(key = "ai_thinking") {
                        Surface(
                            color = colors.bgSurface,
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 5.dp),
                            border = BorderStroke(1.dp, colors.borderSubtle)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Image(painter = painterResource(R.drawable.brand_symbol_color), contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (te) "ఆలోచిస్తున్నాను..." else "Preparing draft...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MomoComposerBar(
                value = vm.aiComposerText,
                onValueChange = { vm.updateAiComposer(it) },
                placeholder = if (te) "ఏదైనా చెప్పండి..." else "Tell me anything...",
                onSubmit = { vm.sendAiMessage() },
                onVoiceHint = {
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
                modifier = Modifier.testTag("aiComposerBar")
            )
            vm.statusNotice?.let { notice ->
                Text(
                    text = notice,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.accentDue,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
            Text(
                text = if (te) "స్థానిక నియమాలు · మీ నిర్ధారణతోనే సేవ్ అవుతుంది" else "On-device rules · Drafts require your confirmation",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}
