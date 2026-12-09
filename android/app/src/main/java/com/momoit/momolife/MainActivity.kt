package com.momoit.momolife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.ui.components.MomoBottomNavigation
import com.momoit.momolife.ui.components.MomoNavigationRail
import com.momoit.momolife.ui.screens.*
import com.momoit.momolife.ui.theme.LocalMomoColors
import com.momoit.momolife.ui.theme.MomoLifeTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MomoViewModel = viewModel()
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
}

@Composable
fun MomoLifeAppShell(vm: MomoViewModel, useRail: Boolean) {
    val colors = LocalMomoColors.current
    val te = vm.language == AppLanguage.TE
    val dest = vm.destination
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
