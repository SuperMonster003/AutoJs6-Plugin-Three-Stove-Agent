# Third-party notices

This file records third-party components shipped with or consumed by the 3-Stove Agent plugin. The
plugin itself is licensed under the Mozilla Public License 2.0; the components below retain their
own licenses. Runtime dependencies are added to this list in the same commit that introduces them.

## AutoJs6 plugin APIs

- Components: `common-plugin-api.aar`, `host-capability-api.aar`, `three-stove-agent-api.aar`
- Source: <https://github.com/SuperMonster003/AutoJs6> (`plugin-api/common-plugin-api`, `plugin-api/host-capability-api`, `plugin-api/three-stove-agent-api`), host build 5298 (6.8.0), commit `86d9bfa26b`, built together as release artifacts on 2026-09-27
- common-plugin-api SHA-256: `9849b15091dcb255cd1c47140790081eebc074aec2e3e9b28c18f12bf9ef4a6a` (since 1.4.0: version 1.1.1, release artifact from host commit `1676e7489d` built on 2026-11-05, unsigned; it adds the settings transfer contract v1 with the import purpose, roadmap P20 / D97, and keeps the signatures and constants of the classes above)
- host-capability-api SHA-256: `23024fd981b7846936ef59f595f4da2208adf38d7c2d35594c20c7dfc1a86bd1`
- three-stove-agent-api SHA-256: `1ae0bf66746c5625cf9d511d846398841f2b76b1dc7aa3bd9e2442118b4c8891` (since 1.4.1: release artifact from host commit `52ba898be7` built on 2026-11-06, unsigned; over the 86d9bfa26b build it adds the ordered attach reply constants and the unavailable reason codes of AutoJs6 6.8.1 (host feedback-680 P3.2, build `c8f814c5de`) and the `ROOTS_REJECTED` reason for script directories the host does not accept (host issue #589), and keeps the signatures and constants of the 86d9bfa26b build; contract version 2)
- Component: `speech-api.aar` (`plugin-api/speech-api`, speech plugin contract version 3, used by the resident listener to bind 3-Macaw Speech), host commit `1b95cc0201` (6.8.1), release artifact assembled on 2026-11-06 and byte-identical to the copies 3-Macaw Speech and 3-Stone AI stage (since 1.5.0, roadmap P26 / D98; before: contract version 1, host commit `1d6280bf8`)
- speech-api SHA-256: `ad3dff26233d43afac148fce5d2844b3d631694a0517060621bf2dc4d0e1639c`
- All hashes are pinned in `locks/host-api-aars.lock` and checked during Gradle configuration
- License: Mozilla Public License 2.0

## Gson

- Component: `com.google.code.gson:gson:2.13.2`, used through tree/stream APIs without reflection
- Source: <https://github.com/google/gson/releases/tag/gson-parent-2.13.2>
- License: Apache License 2.0
- Maven JAR SHA-256: `dd0ce1b55a3ed2080cb70f9c655850cda86c206862310009dcb5e5c95265a5e0`
- Transitive runtime component: `com.google.errorprone:error_prone_annotations:2.41.0`, Apache License 2.0, source <https://github.com/google/error-prone>
- Annotations JAR SHA-256: `a56e782b5b50811ac204073a355a21d915a2107fce13ec711331ad036f660fcc`

## AndroidX AppCompat and Material Components for Android

- Components: `androidx.appcompat:appcompat:1.7.1` and `com.google.android.material:material:1.13.0`, used for the Material 3 standalone interface (themes, buttons, switches, text fields, chips, dialogs, bottom sheets, snackbars and progress indicators)
- Sources: <https://developer.android.com/jetpack/androidx/releases/appcompat#1.7.1> and <https://github.com/material-components/material-components-android/releases/tag/1.13.0>
- License: Apache License 2.0
- appcompat AAR SHA-256: `2ad334a323b28046e89b738c77d184cb3dcca32a551ab048851b2fda23a3ba26`
- appcompat-resources AAR SHA-256: `8e2db31224ca53b108c784da2b361959062716d416b210cfef3d5a3828306df0`
- material AAR SHA-256: `6d5e1cbb67c05bcdcbbf84005787dafd354a155f59a4d3800fd45fa7eb3689f5`
- Transitive runtime components (all Apache License 2.0), as resolved for the release APK:
  - AndroidX: `activity:1.12.2`, `activity-ktx:1.12.2`, `annotation:1.9.1`, `annotation-experimental:1.4.1`, `appcompat-resources:1.7.1`, `arch.core:core-common:2.2.0`, `arch.core:core-runtime:2.2.0`, `autofill:1.0.0`, `cardview:1.0.0`, `collection:1.5.0`, `collection-ktx:1.5.0`, `concurrent:concurrent-futures:1.1.0`, `constraintlayout:2.1.0`, `constraintlayout-core:1.0.0`, `coordinatorlayout:1.1.0`, `core:1.16.0`, `core-ktx:1.16.0`, `core-viewtree:1.0.0`, `cursoradapter:1.0.0`, `customview:1.1.0`, `customview-poolingcontainer:1.0.0`, `drawerlayout:1.1.1`, `dynamicanimation:1.1.0`, `emoji2:1.4.0`, `emoji2-views-helper:1.4.0`, `fragment:1.5.4`, `graphics:graphics-shapes:1.0.1`, `interpolator:1.0.0`, `lifecycle-common/common-java8/livedata/livedata-core/livedata-core-ktx/process/runtime/runtime-ktx/runtime-compose/viewmodel/viewmodel-ktx/viewmodel-savedstate:2.9.4`, `loader:1.0.0`, `navigationevent:navigationevent:1.0.1`, `navigationevent:navigationevent-compose:1.0.1`, `profileinstaller:1.4.0`, `recyclerview:1.2.1`, `resourceinspection-annotation:1.0.1`, `savedstate:1.3.2`, `savedstate-ktx:1.3.2`, `savedstate-compose:1.3.2`, `startup-runtime:1.1.1`, `tracing:1.2.0`, `transition:1.5.0`, `vectordrawable:1.1.0`, `vectordrawable-animated:1.1.0`, `versionedparcelable:1.1.1`, `viewpager:1.0.0`, `viewpager2:1.0.0`, `window:1.5.0`, `window-core:1.5.0` (source <https://android.googlesource.com/platform/frameworks/support>); the `-android` and `-jvm` platform artifacts (for example `annotation-jvm`, `collection-jvm`, `graphics-shapes-android`, `lifecycle-runtime-android`) resolve at the same versions
  - `org.jetbrains.kotlinx:kotlinx-coroutines-core`, `kotlinx-coroutines-core-jvm`, `kotlinx-coroutines-android` and `kotlinx-coroutines-bom`, all 1.9.0 (source <https://github.com/Kotlin/kotlinx.coroutines>); `org.jetbrains.kotlinx:kotlinx-serialization-core`, `kotlinx-serialization-core-jvm` and `kotlinx-serialization-bom`, all 1.7.3 (source <https://github.com/Kotlin/kotlinx.serialization>)
  - `com.google.guava:listenablefuture:1.0` (source <https://github.com/google/guava>), `org.jetbrains:annotations:23.0.0` (source <https://github.com/JetBrains/java-annotations>), `org.jspecify:jspecify:1.0.0` (source <https://github.com/jspecify/jspecify>)
- Vector icons in `app/src/main/res/drawable/ic_*.xml` follow Google Material Symbols path data, Apache License 2.0, source <https://github.com/google/material-design-icons>

## Jetpack Compose

- Component: Jetpack Compose `runtime`, `ui`, `foundation`, `material3` and `animation` at the BOM version `androidx.compose:compose-bom` 2026.09.00, with `androidx.activity:activity-compose` 1.12.2 (the BOM does not manage it); used only by the release history page (plugin-center P21.8)
- Source: <https://developer.android.com/jetpack/androidx>, Google Maven
- License: Apache License 2.0
- Resolved for the release APK: Compose 1.12.1 (`runtime`, `runtime-annotation`, `runtime-retain`, `runtime-saveable`, `ui`, `ui-geometry`, `ui-graphics`, `ui-text`, `ui-unit`, `ui-util`, `foundation`, `foundation-layout`, `animation`, `animation-core`, `material:material-ripple`, with their `-android` platform artifacts), `material3` 1.4.0 and `androidx.graphics:graphics-path` 1.0.1
- `ui-graphics` depends on `androidx.graphics:graphics-path`, whose `libandroidx.graphics.path.so` (arm64-v8a, armeabi-v7a, x86, x86_64; stored uncompressed, 16 KB aligned) is the only native library in the APK

## Kotlin standard library

- Component: `org.jetbrains.kotlin:kotlin-stdlib:2.3.20` (provided through the Android Gradle Plugin built-in Kotlin support), with `kotlin-bom:1.8.22` resolved into the release APK (the `kotlin-stdlib-common`, `kotlin-stdlib-jdk7` and `kotlin-stdlib-jdk8` artifacts no longer resolve since the Compose update)
- Source: <https://github.com/JetBrains/kotlin>
- License: Apache License 2.0

## Test-only dependencies

These libraries are used by the JVM and instrumentation test source sets only and are not shipped
in the APK.

- JUnit 4 (`junit:junit:4.13.2`): Eclipse Public License 1.0
- JSON in Java (`org.json:json:20231013`): Public Domain; the JVM tests of the settings transfer document (roadmap P20) need the real implementation, since `android.jar` only has stubs
- AndroidX Test (`androidx.test:runner:1.7.0`, `androidx.test:rules:1.7.0`, `androidx.test.ext:junit:1.3.0`): Apache License 2.0
- Espresso (`androidx.test.espresso:espresso-core`) 3.7.0 and Compose UI Test (`androidx.compose.ui:ui-test-junit4`) at the Compose BOM version: Apache License 2.0

## Device test recordings (not in the APK)

- Files: `app/src/androidTest/assets/test-audio/kws-zh-6.wav` and `mixed-zh-en.wav`, used only by the acoustic resident listener device test (roadmap D79)
- Source: `test_wavs` members of the sherpa-onnx model archives `sherpa-onnx-kws-zipformer-zh-en-3M-2025-12-20` and `sherpa-onnx-streaming-zipformer-bilingual-zh-en-2023-02-20` (<https://github.com/k2-fsa/sherpa-onnx>), byte-identical to the copies 3-Macaw Speech stages
- License: Apache License 2.0
- Hashes and archive members are pinned in `locks/test-audio.lock` and checked by `TestAudioLockTest`
