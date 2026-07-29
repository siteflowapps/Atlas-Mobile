# Atlas Mobile — Architecture & Component Reference

## Project Overview

Reference  from web app :- /Users/saruchihunjan/StudioProjects/Atlas-Frontend/
Website :- https://qa.atlas.siteflow.tech/login

**Atlas** is a Kotlin Multiplatform (KMP) app using Compose Multiplatform targeting Android and iOS.

- Package: `com.siteflow.atlas`
- App name: `Atlas`
- Module: single `composeApp` module with `commonMain / androidMain / iosMain` source sets

---

## Architecture

**Pattern: Clean Architecture + MVVM**

```
Feature (e.g. login/)
├── data/          — API calls, DTOs, Repository implementation
├── domain/        — Repository interface, ViewModel, business logic
└── presentation/  — @Composable screen, UI state
```

**Dependency injection:** Koin (`AppModule`, `NetworkModule`, `ViewModelModule`, platform modules)  
**Networking:** Ktor + `SafeRequest` wrapper → `NetworkResult<T, ApiError>`  
**Navigation:** Jetpack Compose Navigation via `AppNavHost` + `AppDestination`

---

## Package Structure

```
composeApp/src/commonMain/kotlin/com/siteflow/atlas/
├── App.kt                          — Root composable, theme + splash gate
├── core/
│   ├── AppConstants.kt             — Network URLs, endpoints, timeouts, pagination
│   ├── presentation/
│   │   ├── AppStrings.kt           — ALL UI strings (labels, placeholders, errors, buttons)
│   │   ├── design/
│   │   │   ├── AppColors.kt        — Raw colour constants (dark palette + brand)
│   │   │   ├── AppColorTokens.kt   — Semantic tokens (LightAppColors / DarkAppColors)
│   │   │   ├── AppDimens.kt        — All dp/sp values
│   │   │   ├── AppTypography.kt    — expect TextStyle definitions
│   │   │   └── Theme.kt            — AppTheme composable, Material3 colour schemes
│   │   └── components/
│   │       ├── brand/
│   │       │   └── AppBrandmark.kt — App logo + subtitle reusable component
│   │       ├── button/
│   │       │   └── AtlasButton.kt  — Common button (Primary/Secondary/Ghost/Destructive)
│   │       └── textfield/
│   │           └── AtlasTextField.kt — Common input field with label + error
│   ├── data/
│   │   ├── auth/                   — TokenStorage, AuthInterceptor
│   │   └── networking/             — HttpClientProvider, SafeRequest, ResponseMapper
│   ├── domain/                     — AuthRepository, SessionManager, ImagePicker, LocationService
│   ├── navigation/                 — AppDestination, AppNavHost, BottomNavBar
│   └── platform/                  — AppSettings (expect/actual)
├── splash/
│   └── SplashScreen.kt
└── login/
    ├── data/                       — LoginApi, LoginRepository, DTOs
    ├── domain/                     — LoginViewModel, LoginContract
    └── presentation/               — LoginScreen
```

---

## Theme System

### How it works

`AppTheme` in `Theme.kt` provides two things:
1. Material3 `ColorScheme` via `MaterialTheme`
2. Semantic `AppColorTokens` via `LocalAppColors` (CompositionLocal)

```kotlin
// App.kt — theme switch state lives here
var isDark by remember { mutableStateOf(true) }
AppTheme(darkTheme = isDark) { ... }
```

> **Note:** Dark theme palette is finalised (Figma). Light theme is placeholder — update `LightAppColors` in `AppColorTokens.kt` once Figma light design is delivered.

### Accessing colours in any composable

```kotlin
val colors = MaterialTheme.appColors   // always use this — never hardcode
```

### Dark palette (Figma — finalised)

| Token | Hex | Figma name |
|---|---|---|
| `screenBackground` | `#0B1220` | Background |
| `cardBackground` | `#131C2E` | Surface |
| `inputBackground` | `#1A2540` | Elevated |
| `divider` / `inputBorder` | `#1F2A40` | Hairline |
| `brandPrimary` | `#4A90E2` | Primary |
| `primaryText` | `#EAEEF4` | Ice White |
| `secondaryText` | `#6B7A99` | Steel |
| `success` | `#6FD9B0` | Mint |
| `error` | `#E26A6A` | Coral |
| `statusAmber` | `#E4B96B` | Amber |

---

## Design Tokens

### `AppDimens` — all sizing in one place

```kotlin
// Spacing
AppDimens.spaceXs / spaceSm / spaceMd / spaceLg / spaceXl / spaceXxl / space32

// Corner radius
AppDimens.radiusXs(4) / radiusSm(8) / radiusMd(12) / radiusLg(16) / radiusXl(24)

// Icons
AppDimens.iconXs(16) / iconSm(20) / iconMd(24) / iconLg(32) / iconXl(40)

// Components
AppDimens.buttonHeight(52) / inputHeight(52) / iconContainerMd(72) / dimen_48(48)

// Fonts
AppDimens.fontXs(10) / fontSm(11) / fontMd(12) / fontLg(14) / fontBtn(15) / fontXl(16) / fontH1(24) / fontTitle(36)

// Letter spacing
AppDimens.ls_neg72 / ls_80

// One-offs
AppDimens.dimen_3 / dimen_6 / dimen_14 / dimen_34 / dimen_48
```

### `AppStrings` — all UI text in one place

```kotlin
// App
AppStrings.APP_NAME / APP_SUBTITLE / APP_VERSION

// Login
AppStrings.LOGIN_HEADING / LOGIN_TITLE / LOGIN_DESCRIPTION
AppStrings.LOGIN_EMAIL_LABEL / LOGIN_EMAIL_PLACEHOLDER / LOGIN_EMAIL_VALID / LOGIN_EMAIL_INVALID
AppStrings.LOGIN_PASSWORD_LABEL / LOGIN_PASSWORD_PLACEHOLDER / LOGIN_PASSWORD_SHOW / LOGIN_PASSWORD_HIDE
AppStrings.LOGIN_FORGOT_PASSWORD / LOGIN_BUTTON

// Common field labels
AppStrings.FIELD_NAME / FIELD_EMAIL / FIELD_PHONE / FIELD_PASSWORD / FIELD_SEARCH

// Common placeholders
AppStrings.PLACEHOLDER_NAME / PLACEHOLDER_EMAIL / PLACEHOLDER_PHONE ...

// Validation errors
AppStrings.ERROR_REQUIRED / ERROR_INVALID_EMAIL / ERROR_INVALID_PHONE / ERROR_GENERIC
AppStrings.ERROR_NO_INTERNET / ERROR_SESSION_EXPIRED

// Buttons
AppStrings.BTN_SAVE / BTN_CANCEL / BTN_CONFIRM / BTN_DELETE / BTN_SUBMIT / BTN_RETRY

// States
AppStrings.STATE_LOADING / STATE_NO_DATA / STATE_SUCCESS

// Navigation
AppStrings.NAV_RECCE / NAV_INSTALLATION / NAV_PROFILE
```

---

## Common Components

### `AppBrandmark`

App logo mark — accent dot, app name, divider, subtitle. Used on splash and login.

```kotlin
// Default (uses AppStrings.APP_NAME + APP_SUBTITLE)
AppBrandmark()

// Custom
AppBrandmark(
    appName = "Atlas",
    subtitle = "CUSTOM TAGLINE",
    modifier = Modifier.padding(16.dp),
)
```

---

### `AtlasTextField`

Input field with 4 states: Default → Focused → Filled → Error.

```kotlin
AtlasTextField(
    value = text,
    onValueChange = { text = it },
    label = AppStrings.FIELD_EMAIL,
    placeholder = AppStrings.PLACEHOLDER_EMAIL,
    errorMessage = if (isInvalid) AppStrings.ERROR_INVALID_EMAIL else null,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
    modifier = Modifier.fillMaxWidth(),
)

// With trailing icon (e.g. password toggle)
AtlasTextField(
    value = password,
    onValueChange = { password = it },
    label = AppStrings.FIELD_PASSWORD,
    placeholder = AppStrings.PLACEHOLDER_PASSWORD,
    visualTransformation = PasswordVisualTransformation(),
    trailingIcon = {
        IconButton(onClick = { visible = !visible }) {
            Icon(if (visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null)
        }
    },
)
```

**Parameters:**

| Param | Type | Default | Description |
|---|---|---|---|
| `value` | `String` | required | Current field value |
| `onValueChange` | `(String) -> Unit` | required | Value change callback |
| `label` | `String?` | `null` | Label above the field |
| `placeholder` | `String` | `""` | Placeholder text |
| `errorMessage` | `String?` | `null` | Shows red error text below; also triggers error border |
| `leadingIcon` | `@Composable?` | `null` | Icon on left |
| `trailingIcon` | `@Composable?` | `null` | Icon on right |
| `visualTransformation` | `VisualTransformation` | `None` | e.g. `PasswordVisualTransformation()` |
| `keyboardOptions` | `KeyboardOptions` | `Default` | Keyboard type, IME action |
| `singleLine` | `Boolean` | `true` | Single vs multi-line |
| `enabled` | `Boolean` | `true` | Enabled/disabled state |

---

### `AtlasButton`

Full button system with 4 variants + disabled state.

```kotlin
// Primary (default) — blue #4A90E2
AtlasButton(text = "Approve Request", onClick = { })

// Secondary — transparent with border
AtlasButton(text = "Review Details", onClick = { }, variant = AtlasButtonVariant.Secondary)

// Ghost — text with underline, no background
AtlasButton(text = "View All", onClick = { }, variant = AtlasButtonVariant.Ghost)

// Destructive — red coral
AtlasButton(text = "Reject", onClick = { }, variant = AtlasButtonVariant.Destructive)

// Disabled
AtlasButton(text = "Submit", onClick = { }, enabled = false)

// With icons
AtlasButton(
    text = "Approve",
    onClick = { },
    leadingIcon = { Icon(Icons.Default.Check, null, tint = Color.White) },
)
```

**Variants:**

| Variant | Background | Border | Text | Pressed |
|---|---|---|---|---|
| `Primary` | `#4A90E2` | none | Ice White | `#2D6FCC` |
| `Secondary` | Transparent | `buttonSecondaryBorder` | `buttonSecondaryText` | Ripple |
| `Ghost` | Transparent | none | `primaryText` + accent underline | Ripple |
| `Destructive` | Error 12% | Error | Error colour | Ripple |
| Disabled | `disabledBackground` | none | `disabledText` | no-op |

---

## Environment Configuration

Environments live in `core/data/config/AppEnvironment.kt`. The active environment is managed by `EnvironmentManager` (singleton) and read at request time by `NetworkConfig.BASE_URL` — no Ktor client recreation needed on switch.

| Environment | Host | Default |
|---|---|---|
| `QA` | `https://qa.atlas.siteflow.tech` | ✅ Yes (dev default) |
| `PROD` | `https://api.atlas.siteflow.tech` | No |

**How to add a new environment:** Add an entry to `AppEnvironment` enum — everything else (dialog, badge, storage, network) picks it up automatically.

**Secret tap:** Tap the logo area on the login screen **5 times within 3 seconds** to open the environment selector. A coloured badge (`QA` = red) appears above the logo when not on PROD.

**Storage:** Selected environment persists across logout via `TokenStorage.saveEnvironment()` (SharedPreferences on Android, NSUserDefaults on iOS).

**URL source of truth:** `AppEnvironment.kt` → `EnvironmentManager` → `NetworkConfig.BASE_URL` → all API calls. `AppConstants.Network` no longer holds `BASE_URL`.

---

## Rules & Conventions

### ✅ Always do

- Use `MaterialTheme.appColors` for all colours — never hardcode `Color(0xFF...)`
- Use `AppDimens.*` for all dp/sp values — never use `16.dp` inline
- Use `AppStrings.*` for all user-visible text — never hardcode strings in composables
- Use `AppConstants.*` for timeouts, HTTP status codes, pagination, date formats
- Use `AppEnvironment.*` for environment-specific API hosts — never hardcode URLs
- Place new screens in their own feature package: `featureName/data`, `featureName/domain`, `featureName/presentation`
- Use `AtlasTextField` for all form inputs
- Use `AtlasButton` for all buttons
- Use `AppBrandmark` wherever the app logo appears

### ❌ Never do

- Hardcode colours in composables
- Hardcode strings in composables
- Hardcode dp/sp values inline
- Use `SiteFlowTextField` or `SiteFlowPrimaryButton` (legacy — replaced by Atlas components)
- Add platform-specific code to `commonMain` (use `expect/actual`)

### Adding a new screen

1. Create `featureName/presentation/FeatureScreen.kt` in `commonMain`
2. Add route to `AppDestination`
3. Wire composable in `AppNavHost`
4. Add ViewModel to `ViewModelModule`
5. Add strings to `AppStrings`

### Adding a new string

Open `core/presentation/AppStrings.kt` and add to the relevant section.

### Changing theme colours

- **Dark:** Edit `DarkAppColors` in `AppColorTokens.kt`
- **Light:** Edit `LightAppColors` in `AppColorTokens.kt` (pending Figma light design)
- Both cascade to all components automatically

### Switching light/dark

Currently forced to dark in `App.kt` (light theme not yet designed).
Once light Figma is delivered:
1. Update `LightAppColors` in `AppColorTokens.kt`
2. Change `App.kt` to `AppTheme(darkTheme = isSystemInDarkTheme())`
3. Remove the toggle button from `LoginScreen` (or keep for QA)
