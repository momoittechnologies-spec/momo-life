package com.momoit.momolife.ui.screens

import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.momoit.momolife.MomoViewModel
import com.momoit.momolife.R
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.ui.components.MomoPrimaryButton
import com.momoit.momolife.ui.components.MomoSecondaryButton
import com.momoit.momolife.ui.theme.BrandTokens
import com.momoit.momolife.ui.theme.LocalMomoColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val context = LocalContext.current
    val animScale = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
    val reducedMotion = animScale == 0f
    var visible by remember { mutableStateOf(reducedMotion) }
    var splashDelayDone by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
        delay(if (reducedMotion) 450L else 1150L)
        splashDelayDone = true
    }

    LaunchedEffect(splashDelayDone, vm.vaultInitialized) {
        if (splashDelayDone && vm.vaultInitialized) {
            vm.completeSplash()
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 550),
        label = "splashAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.96f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 550),
        label = "splashScale"
    )

    val bg = if (colors.isDark) BrandTokens.DarkSurface else Color.White
    val resId = if (colors.isDark) R.drawable.brand_stacked_dark else R.drawable.brand_stacked_light

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .systemBarsPadding()
            .padding(32.dp)
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = "MOMO Life — One Life. Live It Better.",
            modifier = Modifier
                .width(224.dp)
                .alpha(alpha)
                .scale(scale)
        )
    }
}

@Composable
fun WelcomeScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Image(
                painter = painterResource(if (colors.isDark) R.drawable.brand_horizontal_dark else R.drawable.brand_horizontal_light),
                contentDescription = "MOMO Life",
                modifier = Modifier.height(30.dp)
            )
            Text(
                text = if (te) "MOMO Life కు స్వాగతం" else "Welcome to MOMO Life",
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary
            )
            Text(
                text = if (te) {
                    "మీ దైనందిన జీవితానికి ప్రశాంతమైన, గోప్యమైన సహచరుడు. సోషల్ మీడియా హడావిడి ఉండదు."
                } else {
                    "A calm, private personal and family companion—built for everyday clarity, never social noise."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = colors.bgAi, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accentAi)
                    }
                }
                Column {
                    Text(
                        text = if (te) "మీ నిర్ధారణతోనే సేవ్" else "Confirmed by You",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (te) "సూచనలను మీరు పరిశీలించి నిర్ధారించిన తర్వాతే రికార్డుగా మారతాయి." else "Suggestions always stay drafts until you review and confirm.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
            HorizontalDivider(color = colors.borderSubtle)
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = colors.bgPersonal, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accentPrimary)
                    }
                }
                Column {
                    Text(
                        text = if (te) "పూర్తి గోప్యత" else "Private by Default",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (te) "మీ వ్యక్తిగత జ్ఞాపకాలు మీ వద్దే ఉంటాయి. పబ్లిక్ ఫీడ్‌లు ఉండవు." else "Personal memories stay strictly yours, with zero public feeds.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }

        MomoPrimaryButton(
            label = if (te) "కొనసాగండి" else "Continue",
            onClick = { vm.navigateTo(AppDestination.LANGUAGE) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LanguageScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .systemBarsPadding()
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (te) "మీ భాషను ఎంచుకోండి" else "Choose Your Language",
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary
            )
            Text(
                text = if (te) "మీరు ఎప్పుడైనా తెలుగు మరియు ఇంగ్లీష్ మధ్య సులభంగా మారవచ్చు." else "Switch naturally between English and Telugu at any time.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            Surface(
                color = colors.bgSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("English (India)", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text("IST · ₹ INR", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                        if (!te) {
                            MomoPrimaryButton("Selected", onClick = { vm.updateLanguage(AppLanguage.EN) })
                        } else {
                            MomoSecondaryButton("Select", onClick = { vm.updateLanguage(AppLanguage.EN) })
                        }
                    }
                    HorizontalDivider(color = colors.borderSubtle)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("తెలుగు (Telugu)", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text("తెలుగు లిపి & సంభాషణ", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                        if (te) {
                            MomoPrimaryButton("ఎంచుకోబడింది", onClick = { vm.updateLanguage(AppLanguage.TE) })
                        } else {
                            MomoSecondaryButton("ఎంచుకోండి", onClick = { vm.updateLanguage(AppLanguage.TE) })
                        }
                    }
                }
            }
        }

        MomoPrimaryButton(
            label = if (te) "కొనసాగండి" else "Continue",
            onClick = { vm.navigateTo(AppDestination.ONBOARDING) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun OnboardingScreen(vm: MomoViewModel) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .systemBarsPadding()
            .imePadding()
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (te) "మీకు తగినట్లుగా మార్చుకోండి" else "Make It Yours",
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary
            )
            OutlinedTextField(
                value = vm.userName,
                onValueChange = { vm.updateName(it) },
                label = { Text(if (te) "మీ పేరు" else "Preferred name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (te) "సహచర శైలి" else "Companion tone",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Calm & Concise", "Warm & Helpful").forEach { tone ->
                    val label = if (te) (if (tone == "Calm & Concise") "సంక్షిప్తం" else "వివరంగా") else tone
                    if (vm.companionTone == tone) {
                        MomoPrimaryButton(label, onClick = { vm.updateTone(tone) }, modifier = Modifier.weight(1f))
                    } else {
                        MomoSecondaryButton(label, onClick = { vm.updateTone(tone) }, modifier = Modifier.weight(1f))
                    }
                }
            }
            Surface(color = colors.statusSuccessBg, shape = RoundedCornerShape(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.statusSuccess)
                    Text(
                        text = if (te) "మీ అనుమతి లేకుండా ఎలాంటి పరికర యాక్సెస్ కోరబడదు." else "No intrusive permissions requested. Everything stays private by default.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.statusSuccess
                    )
                }
            }
        }

        MomoPrimaryButton(
            label = if (te) "ప్రారంభించండి" else "Start Using MOMO Life",
            onClick = { vm.finishOnboarding() },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
