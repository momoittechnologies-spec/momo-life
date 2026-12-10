package com.momoit.momolife

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.ui.components.MomoBottomNavigation
import com.momoit.momolife.ui.components.MomoDangerButton
import com.momoit.momolife.ui.components.MomoNavigationRail
import com.momoit.momolife.ui.components.MomoPrimaryButton
import com.momoit.momolife.ui.components.MomoSecondaryButton
import com.momoit.momolife.ui.screens.*
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.MomoLifeTheme

class MainActivity : ComponentActivity() {
    private var pendingSharedText by mutableStateOf<String?>(null)

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingSharedText = extractSharedPlainText(intent)
        setContent {
            val vm: MomoViewModel = viewModel()
            LaunchedEffect(pendingSharedText, vm.onboarded) {
                val incoming = pendingSharedText
                if (incoming != null && vm.onboarded) {
                    vm.receiveSharedText(incoming)
                    pendingSharedText = null
                }
            }
            val windowSize = calculateWindowSizeClass(this)
            val useRail = windowSize.widthSizeClass != WindowWidthSizeClass.Compact
            MomoLifeTheme(
                themePreference = vm.themePreference,
                comfortMode = vm.comfortMode
            ) {
                MomoLifeAppShell(vm = vm, useRail = useRail)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val incoming = extractSharedPlainText(intent)
        if (incoming != null) {
            pendingSharedText = incoming
        }
    }

    private fun extractSharedPlainText(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_SEND) return null
        if (intent.type?.startsWith("text/") != true) return null
        return intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() }
    }
}

@Composable
fun MomoLifeAppShell(vm: MomoViewModel, useRail: Boolean) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE
    val dest = vm.destination

    if (vm.vaultInitialized && (vm.vaultHealth.invalidated || vm.vaultHealth.recoverableError)) {
        VaultRecoveryScreen(vm = vm, te = te)
        return
    }

    val isOnboarding = dest in listOf(
        AppDestination.SPLASH,
        AppDestination.WELCOME,
        AppDestination.LANGUAGE,
        AppDestination.ONBOARDING
    )

    if (isOnboarding) {
        when (dest) {
            AppDestination.SPLASH -> SplashScreen(vm)
            AppDestination.WELCOME -> WelcomeScreen(vm)
            AppDestination.LANGUAGE -> LanguageScreen(vm)
            AppDestination.ONBOARDING -> OnboardingScreen(vm)
            else -> Unit
        }
        return
    }

    Scaffold(
        containerColor = colors.bgCanvas,
        bottomBar = {
            if (!useRail) {
                MomoBottomNavigation(
                    current = dest,
                    telugu = te,
                    onSelect = { vm.navigateTo(it) }
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgCanvas)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            if (useRail) {
                MomoNavigationRail(
                    current = dest,
                    telugu = te,
                    onSelect = { vm.navigateTo(it) }
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                when (dest) {
                    AppDestination.TODAY -> TodayScreen(vm)
                    AppDestination.MOMO_AI -> MomoAiScreen(vm)
                    AppDestination.CAPTURE -> CaptureConfirmScreen(vm)
                    AppDestination.MEMORY -> MemoryScreen(vm)
                    else -> TodayScreen(vm)
                }
            }
        }
    }
}

@Composable
private fun VaultRecoveryScreen(vm: MomoViewModel, te: Boolean) {
    val colors = LocalMomoColors.current
    var confirmReset by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgCanvas)
            .padding(24.dp)
    ) {
        Surface(
            color = colors.bgSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, colors.borderStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(20.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.accentDue)
                Text(
                    text = if (te) "స్థానిక వాల్ట్ తెరవడం కుదరలేదు" else "Encrypted Vault Locked",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary
                )
                Text(
                    text = if (te) vm.vaultHealth.consumerSummaryTe else vm.vaultHealth.consumerSummaryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                MomoPrimaryButton(
                    label = if (te) "మళ్ళీ ప్రయత్నించండి" else "Retry Unlock",
                    onClick = { vm.retryVaultUnlock() },
                    modifier = Modifier.fillMaxWidth()
                )
                MomoSecondaryButton(
                    label = if (te) "కొత్తగా రీసెట్ చేయి" else "Reset Local Vault...",
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(if (te) "స్థానిక డేటాను తొలగించాలా?" else "Reset Encrypted Local Vault?") },
            text = { Text(if (te) "మీ స్థానిక రికార్డులన్నీ తొలగించబడి కొత్త కీతో ప్రారంభమవుతాయి." else "This permanently deletes existing encrypted local data and restores synthetic samples.") },
            confirmButton = {
                MomoDangerButton(if (te) "రీసెట్ చేయి" else "Reset Vault", onClick = {
                    confirmReset = false
                    vm.resetEncryptedVaultAfterConsent()
                })
            },
            dismissButton = {
                MomoSecondaryButton(if (te) "రద్దు" else "Cancel", onClick = { confirmReset = false })
            }
        )
    }
}
