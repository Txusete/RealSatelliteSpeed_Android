# AGENTS.md - Real Satellite Speed Android

## Project Overview

Real Satellite Speed is an Android application that displays GPS-based real-time speed and altitude data with configurable speed alarm functionality. It demonstrates modern Android development patterns with modernized dependencies and clean architecture.

**Key Technologies:**
- Gradle 8.13 (latest)
- Android Gradle Plugin 7.4.2
- AndroidX libraries (v1.6+)
- Minimum SDK: 21 | Target SDK: 34
- Java 11 compatibility

## Architecture

### Core Components

**AppConfig** (`Tools/AppConfig.java`)
- Singleton pattern for global app configuration
- Uses `SharedPreferences` for persistent storage (replaced legacy file-based system)
- Manages: speed unit selection (0=km/h, 1=mph, 2=m/s), alarm settings, production mode
- **Key pattern**: Always access via `AppConfig.getInstance()`

**Tools** (`Tools/Tools.java`)
- Utility class with Singleton pattern
- Google Mobile Ads integration with RequestConfiguration for test devices
- DP to pixel conversion helpers
- **Important**: Test devices configured via `MobileAds.setRequestConfiguration()` (not deprecated `addTestDevice()`)

**MainActivity** (`MainActivity.java`)
- Container for two-tab ViewPager system (Speed Display / Alarm Configuration)
- Manages toolbar styling and menu navigation
- Sets up Google Ads initialization

**Fragments**
- `SpeedDisplayFragment`: GPS location listener, speed conversion, alarm threshold checking
- `AlarmFragment`: Number picker for speed threshold, toggle switch for alarm enable/disable

### Data Flow

```
GPS Location Updates
    ↓
SpeedDisplayFragment.onLocationChanged()
    ↓
Speed Conversion (m/s → selected unit)
    ↓
AppConfig alarm check
    ↓
MediaPlayer alarm sound or update display
```

Configuration changes persist via `SharedPreferences` → `AppConfig.saveConfig()` → automatic apply()

## Build Configuration

### Gradle Setup (gradle/wrapper/gradle-wrapper.properties)
```
gradle-8.13-all.zip
```

### Key Dependencies
- `androidx.appcompat:appcompat:1.6.1`
- `androidx.constraintlayout:constraintlayout:2.1.4`
- `com.google.android.material:material:1.9.0`
- `com.google.firebase:firebase-ads:21.5.0`
- `com.github.patgdut:RadioRealButton:v2.1.2` (JitPack)

### Important Build Properties (gradle.properties)
```properties
android.useAndroidX=true
android.enableJetifier=true
android.viewBindingEnabled=true
org.gradle.parallel=true
```

## Coding Patterns & Conventions

### Section Organization (MARK Comments)
All files use `// MARK:` comments for section organization, matching iOS conventions:
```java
// MARK: - Constants
// MARK: - Properties
// MARK: - Lifecycle
// MARK: - Setup Methods
// MARK: - Event Handlers
```

### Naming Conventions
- Constants: `UPPER_SNAKE_CASE` (e.g., `GPS_UPDATE_INTERVAL_MS`)
- Test devices: Configured in `RequestConfiguration`, not per-request
- SharedPreferences keys: Nested static class `Keys` inside AppConfig

### AndroidX Migration
- All `android.support` imports → `androidx`
- `android.support:appcompat-v7` → `androidx.appcompat:appcompat`
- `android.support:constraint` → `androidx.constraintlayout`
- Use `androidx.fragment.app.FragmentPagerAdapter` with `BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT`

### Logging
- Tag format: `"RealSpeed - <Component>"` (max 23 characters per Android lint)
- Example: `private static final String TAG = "RealSpeed - Speed";`

## Common Development Tasks

### Building
```bash
./gradlew clean build        # Full build
./gradlew build -x test      # Skip tests
./gradlew assembleDebug      # Debug APK only
./gradlew bundleRelease      # App Bundle for Play Store
```

### Common Issues & Solutions

**Issue**: Gradle daemon crashes
```bash
./gradlew --stop
rm -rf .gradle
./gradlew clean build --no-daemon
```

**Issue**: "Package not found" in IDE
- Check `minSdkVersion` matches AndroidX requirements (≥21)
- Verify `android.useAndroidX=true` in gradle.properties
- Run `./gradlew --refresh-dependencies`

**Issue**: Lint tag too long
- Max 23 characters for logging tag: `Log.e(TAG, message, error)`
- Shorten: `"RealSpeed - Speed"` not `"RealSpeed - SpeedDisplay"`

## GPS & Location Handling

**Permission Model**: Uses `ContextCompat.checkSelfPermission()` with runtime permission requests
- `ACCESS_FINE_LOCATION` for accurate GPS
- `ACCESS_COARSE_LOCATION` fallback
- Implementation in `SpeedDisplayFragment.requestLocationUpdatesIfPermitted()`

**Speed Conversion Factors** (embedded in SpeedDisplayFragment):
- km/h: `speedMs * 3.6`
- mph: `speedMs * 2.236936`
- m/s: no conversion

**Lifecycle**:
- `onResume()`: Request location updates
- `onPause()`: Stop location updates (battery optimization)
- `onLocationChanged()`: Handle incoming Location objects

## Google Ads Integration

**Configuration**:
- Ad banner unit IDs in respective fragments (production IDs in code)
- Test device setup via `RequestConfiguration.Builder()` in debug mode
- `MobileAds.initialize(this)` called once in MainActivity

**API Changes** (Gradle 8.13):
- No `addTestDevice()` in `AdRequest.Builder()` → use `MobileAds.setRequestConfiguration()`
- Initialize once, not per request

## Testing & Quality

**Lint Baseline**: Created to suppress non-critical warnings
- Run `./gradlew updateLintBaseline` if updating lint rules
- Check HTML report: `app/build/reports/lint-results-debug.html`

**Deprecated APIs**: Intentionally using `FragmentPagerAdapter` (not `FragmentStateAdapter`) for compatibility with existing ViewPager

## Related Files

- **Configuration**: `app/build.gradle` | `build.gradle` | `gradle.properties` | `settings.gradle`
- **Manifest**: `app/src/main/AndroidManifest.xml` (note `android:exported="true"` for Android 12+ compliance)
- **Resources**: `app/src/main/res/menu/` | `app/src/main/res/layout/`
- **iOS equivalent**: `/Users/txusc/Desktop/iOSProjects/Real Satellite Speed/` (Config.swift, AlarmViewController.swift)

## Recent Modernization (Gradle 8.13 Upgrade)

### Changes Made
1. ✅ Gradle: 5.4.1 → 8.13
2. ✅ Android Gradle Plugin: 3.5.0 → 7.4.2
3. ✅ Compile SDK: 28 → 34 | Min SDK: 18 → 21
4. ✅ Support Libraries → AndroidX (complete)
5. ✅ Added `namespace` declaration in build.gradle
6. ✅ Firebase/GMS dependencies updated (ads:21.5.0, core:21.1.1)
7. ✅ Java 11 source/target compatibility
8. ✅ ViewPager2-ready architecture

### Compatibility Notes
- Targets Android 14 (SDK 34) but maintains min SDK 21 support
- Uses `FragmentPagerAdapter` not `FragmentStateAdapter` (ViewPager v1 compatible)
- `onActivityCreated()` deprecated but still works; consider `onViewCreated()` for new code

