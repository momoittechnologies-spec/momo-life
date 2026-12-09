package com.momoit.momolife.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Note
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.R
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.ui.components.*
import com.momoit.momolife.ui.theme.LocalMomoColors

@Composable
fun MomoAiScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE
    val prompts = if (te) {
        listOf("ఈ రోజు ఏ పనులు ఉన్నాయి?", "12 డిసెంబర్ 10 AM కి కరెంట్ బిల్లు కట్టాలని గుర్తు చేయి", "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను")
    } else {
        listOf("What's left for today?", "Remind me to pay electricity bill on 12 Dec at 10 AM", "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను")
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
                    onClick = { vm.clearAiChat() }
                )
            }
        )

        if (vm.aiMessages.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp)
            ) {
                Image(painter = painterResource(R.drawable.brand_symbol_color), contentDescription = "MOMO AI", modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (te) "ఈ రోజు నేను ఎలా సహాయపడగలను?" else "How can I help today?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (te) "మీ రిమైండర్ల గురించి అడగండి లేదా ఏదైనా టైప్ చేయండి. ఇది స్థానిక నమూనా మాత్రమే." else "Ask about your saved reminders or type anything to turn into a draft. Mock local intelligence.",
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
            LazyColumn(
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
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Image(painter = painterResource(R.drawable.brand_symbol_color), contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (te) "MOMO AI · స్థానిక నమూనా" else "MOMO AI · Mock Preview",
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
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Note, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (te) rec.titleTe else rec.titleEn, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                msg.proposal?.let { prop ->
                                    Surface(
                                        color = colors.bgAi,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, colors.accentAi.copy(alpha = 0.45f))
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(12.dp)) {
                                            MomoTagPill(if (te) "ప్రతిపాదిత డ్రాఫ్ట్" else "Proposed Draft", colors.accentAi, colors.bgSurface)
                                            Text(prop.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                            Text(vm.clock.formatNaturalDue(prop.dueDate, prop.dueTime, te), style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                MomoPrimaryButton(
                                                    label = if (te) "నిర్ధారించు" else "Confirm",
                                                    onClick = {
                                                        vm.confirmDraft(prop) { vm.openProposalInCapture(prop) }
                                                    },
                                                    useAiAccent = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                MomoSecondaryButton(
                                                    label = if (te) "సవరించు" else "Edit",
                                                    onClick = { vm.openProposalInCapture(prop) }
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

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            MomoComposerBar(
                value = vm.aiComposerText,
                onValueChange = { vm.updateAiComposer(it) },
                placeholder = if (te) "ఏదైనా చెప్పండి..." else "Tell me anything...",
                onSubmit = { vm.sendAiMessage() }
            )
            Text(
                text = if (te) "స్థానిక డెటర్మినిస్టిక్ నమూనా · లైవ్ AI కనెక్ట్ కాలేదు" else "Simulated preview · Mock intelligence only",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}
