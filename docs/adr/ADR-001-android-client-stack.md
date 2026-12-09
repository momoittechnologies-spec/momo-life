# ADR-001: Kotlin + Jetpack Compose Native Android Client

**Status:** Proposed (V0.2 Engineering Feasibility)  
**Date:** 9 December 2026

## Context
MOMO Life targets Indian households first, in **Telugu** and **English**, with offline durability, local reminders across strict OEM battery skins, Share-Sheet capture, and future `MOMO Life Devices` compatibility.

## Decision
Use **Kotlin + Jetpack Compose (Material 3 + Adaptive `WindowSizeClass`)** for the V0.2 Android Personal feasibility client.

## Reasoning
1. **OS & OEM reliability:** Direct access to `WorkManager`, `AlarmManager`, `BOOT_COMPLETED`, Android Share Sheet, and `SpeechRecognizer` without native-bridge friction.
2. **Telugu & accessibility support:** First-class `Noto Sans Telugu` rendering, `TalkBack`, dynamic font scaling (`1.3x` Elderly Comfort Mode), and adaptive layouts for smartphones, tablets, and foldables.
3. **Affordable device performance:** Smaller APK/memory footprint than cross-platform runtimes on 3–4 GB RAM Indian Android devices.

## Alternatives Considered
- **Flutter:** Strong UI parity, but adds engine memory overhead and platform-channel complexity for SQLCipher, OEM alarms, and device integrations.
- **React Native:** Faster web-team crossover, but Hermes/bridge overhead and native module maintenance increase reliability risk on budget Android phones.
- **Kotlin Multiplatform (KMP):** Viable future path for sharing domain/sync logic with iOS while keeping Compose UI on Android.

## Limitations & Licensing
- **Limitations:** Android-only in V0.2 (iOS/desktop require separate UI or future KMP sharing).
- **Licensing:** Kotlin, Jetpack Compose, AndroidX, and Material 3 are **Apache 2.0** (permissive, commercial-friendly).
- **Operating Cost:** \$0 licensing cost; relies on existing local Android Studio/SDK setup.
