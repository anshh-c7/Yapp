# Yapp: Complete UI Build (Phase-based README for Antigravity)

> **Yapp** lets people replace the operator's "busy / not answering" message with their own AI-voiced greeting. This README covers **only the UI**, built from an empty project. No backend, no telephony, no real forwarding yet. Everything runs on fake data so the whole app can be demoed on its own.
>
> Tagline: *Let your phone do the yapping.*

---

## 0. How to use this file

1. Open an empty Android project in Antigravity and place this file at the repo root as `README.md`.
2. Give the agent the **Master prompt** below once.
3. Run **one phase at a time**. Each phase has a short prompt, a task list, motion deliverables and acceptance criteria.
4. After each phase the agent must: build, run, record or screenshot the result, tick the acceptance list, commit, then **stop and wait for approval**.
5. Do not skip ahead. Later phases depend on the components and motion tokens from earlier ones.

### Master prompt (paste once)

```
You are building the complete UI of an Android app called Yapp, from scratch, following README.md exactly.
Stack: Kotlin, Jetpack Compose, Navigation Compose, Hilt. UI only, with fake repositories.
The visual style is strict neubrutalism (cream background, thick black outlines, hard offset shadows,
pastel circle icons, orange and yellow cards, doodle stickers). Motion is a core feature: every screen
and every interactive component must be animated as specified.
Work phase by phase. After each phase: build, run, verify the acceptance list, commit, then stop and wait.
Never add backend calls, analytics, or libraries that are not listed in README.md section 3.
```

---

## 1. Scope

**In this build**

- All screens from the PRD: onboarding, sign in, OTP, home, scenario editor, voice picker, consent and setup, test call, status and turn off, activity, settings and privacy.
- Complete neubrutalist design system and component library.
- Motion system: screen transitions, shared elements, staggered entrances, signature wipe, micro-interactions, success and error moments.
- Fake data layer behind clean interfaces, so real implementations can be swapped in later.
- Empty, loading, error and offline states for every screen.

**Not in this build (waits for the "steady" step)**

Real OTP auth, real API calls, Amazon Polly voices, telephony, USSD/call forwarding, test-call detection on a real network, push notifications.

---

## 2. Ground rules for the agent

**Visual rules (never break these)**

- Background is warm cream. Text and outlines are solid ink black. No pure white screens, no grey shadows.
- **No blur shadows, no elevation shadows, no gradients, no glassmorphism.** Depth comes only from hard offset shadows (solid black, 4 dp right and 4 dp down).
- Every card, button, chip, input, toggle and icon circle has a 2.5 dp solid black border.
- Corners: 20 dp for cards and sheets, fully rounded pills for buttons and chips, circles for icon buttons.
- Illustrations are flat doodles with thick ink outlines. Draw them as vector drawables or Compose `Canvas` paths. Do not use stock images or external illustration packs.
- Sentence case everywhere. No all-caps eyebrow labels above headings. Headings use the display font; everything else uses the body font.
- One bold idea per screen. Keep the rest calm so the playful element (a sticker, a big number, a card) stands out.

**Engineering rules**

- Single-activity app, Compose only, no XML layouts.
- Every reusable component has a `@Preview` (and a pressed or alternate state preview where relevant).
- No hard-coded colours, sizes or durations in screens. Use design tokens (section 5) and motion tokens (section 6).
- State hoisting, unidirectional data flow, one `ViewModel` per screen exposing a single `UiState`.
- All text in `strings.xml`. All icons from Material Symbols Rounded vectors or custom vectors.
- Touch targets 48 dp or larger. Every icon button has a content description.
- ON/OFF and success/error states never rely on colour alone. Always add a text label or icon.
- Respect "reduce motion" (section 6.5).
- Run `./gradlew lint testDebugUnitTest assembleDebug` at the end of every phase. Fix warnings from your own code.

---

## 3. Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin (latest stable) |
| UI | Jetpack Compose (latest stable BOM), Material 3 used only as a base, fully re-themed |
| Navigation | Navigation Compose with type-safe routes |
| Shared element transitions | Compose `SharedTransitionLayout` (requires a recent Compose version) |
| DI | Hilt |
| Async | Kotlin Coroutines and Flow |
| Local storage | DataStore (preferences) for onboarding flag and mock session |
| Fonts | Bundled TTF in `res/font`: **Bagel Fat One** (display) and **Plus Jakarta Sans** (body) |
| Min SDK / Target SDK | 26 / latest stable |
| Testing | JUnit, Compose UI tests, screenshot tests (Paparazzi or Roborazzi) |
| Optional | `android.speech.tts.TextToSpeech` to speak voice previews on-device during the UI phase |

No other UI libraries. No Lottie. All motion is built with Compose animation APIs and `Canvas`. Check current stable versions before pinning them in the version catalog.

---

## 4. Project structure

```
app/src/main/java/com/yapp/app/
  YappApplication.kt
  MainActivity.kt
  core/
    designsystem/
      theme/        Color.kt, Type.kt, Shape.kt, Spacing.kt, YappTheme.kt
      components/   BrutalSurface, BrutalButton, CircleIconButton, BrutalChip, BrutalToggle,
                    BrutalTextField, OtpField, BrutalCard, StatusBanner, DotGridChart,
                    BrutalBottomSheet, BrutalDialog, BrutalToast, FloatingNavBar, WaveformBars
      doodles/      Asterisk, Star, Squiggle, Sparkle, SpeechBubble, PhoneMascot, characters
      motion/       MotionTokens.kt, MotionPrefs.kt, Wipe.kt, Stagger.kt, Confetti.kt,
                    Shake.kt, CountUp.kt, Marquee.kt
    util/
  navigation/       YappNavHost.kt, Routes.kt, Transitions.kt
  domain/
    model/          User, Scenario, ScenarioType, Voice, ForwardingState, ActivityEntry, TestCall
    repository/     AuthRepository, ScenarioRepository, VoiceRepository,
                    ForwardingManager, TestCallRepository, ActivityRepository
  data/fake/        Fake implementations + FakeData.kt + DebugFlags.kt
  feature/
    onboarding/  auth/  home/  scenario/  voices/  setup/  testcall/  status/  activity/  settings/
  debug/            ComponentGalleryScreen.kt, MotionLabScreen.kt (debug builds only)
```

---

## 5. Design system

### 5.1 Colour tokens

| Token | Hex | Use |
|---|---|---|
| `Cream` | `#FFF6E5` | Screen background |
| `Ink` | `#111111` | Text, borders, shadows |
| `Orange` | `#FF6A2B` | Primary accent, hero card |
| `Yellow` | `#FFC93C` | Stats card, highlights, success |
| `Lavender` | `#D9CCFF` | Icon circle, Busy |
| `SoftYellow` | `#FFE9A6` | Icon circle, No answer |
| `Lime` | `#DDF7A6` | Icon circle, Unreachable |
| `Pink` | `#FF7EB6` | Badges, error-adjacent highlights |
| `Blue` | `#2F6BFF` | Sticker asterisk, links |
| `CardWhite` | `#FFFFFF` | Inputs and inner pills |
| `Muted` | `#6B6355` | Secondary text (must pass 4.5:1 on cream; adjust if not) |
| `Danger` | `#E5322D` | Turn-off confirmation, errors |

Scenario colours: Busy = Lavender, No answer = SoftYellow, Unreachable = Lime. Use them consistently on the home shortcuts, editor headers and status rows.

### 5.2 Typography

| Style | Font | Size / line | Use |
|---|---|---|---|
| `Display` | Bagel Fat One | 34 / 38 | Onboarding headlines |
| `Headline` | Bagel Fat One | 26 / 30 | Screen titles, welcome line |
| `Title` | Plus Jakarta Sans ExtraBold | 18 / 24 | Card titles |
| `Body` | Plus Jakarta Sans Medium | 14 / 20 | Body text |
| `Label` | Plus Jakarta Sans Bold | 12 / 16 | Chips, captions |
| `Number` | Bagel Fat One | 44 / 48 | Big stats |

Keep lines under about 40 characters on mobile where possible. Support system font scaling.

### 5.3 Shape and spacing

- Spacing scale: 4, 8, 12, 16, 20, 24, 32 dp. Screen horizontal padding 20 dp.
- Border width 2.5 dp. Shadow offset 4 dp (large hero cards may use 6 dp). Card radius 20 dp.
- Dashed card variant: 2 dp dashed ink border (used for the stats card and empty states).

### 5.4 The core building block: `BrutalSurface`

Every surface is built from this one composable so shadow and press behaviour is identical everywhere.

```kotlin
@Composable
fun BrutalSurface(
    modifier: Modifier = Modifier,
    shape: Shape = YappShapes.Card,
    color: Color = YappColors.CardWhite,
    shadowOffset: Dp = 4.dp,
    pressed: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val travel by animateDpAsState(
        targetValue = if (pressed) shadowOffset else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "brutal-press"
    )
    Box(modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
        // hard shadow layer
        Box(
            Modifier
                .matchParentSize()
                .offset(shadowOffset, shadowOffset)
                .background(YappColors.Ink, shape)
        )
        // face layer: moves toward the shadow when pressed
        Box(
            Modifier
                .offset(travel, travel)
                .clip(shape)
                .background(color, shape)
                .border(2.5.dp, YappColors.Ink, shape),
            content = content
        )
    }
}
```

Buttons, cards, chips, inputs and the nav bar are all wrappers around this. Pressed state is driven by `MutableInteractionSource.collectIsPressedAsState()`.

### 5.5 Component catalogue

| Component | Details |
|---|---|
| `BrutalButton` | Variants: Primary (Orange fill), Secondary (cream fill, ink border), Danger. Pill shape, Title font. Loading state shows a three-dot bouncing loader inside the button. Disabled state: muted fill, no shadow. |
| `CircleIconButton` | 64 dp circle, pastel fill, ink border, hard shadow, icon centred, label underneath (Label style). Used for the home shortcut row. |
| `BrutalChip` | Pill. Selected = Yellow fill with shadow, unselected = cream with border only. Used for language, template and voice selection. |
| `BrutalToggle` | 56 x 32 dp track with ink border, knob is an ink-bordered circle. ON = Lime track with a check icon, OFF = cream track with a dash icon. Always paired with a text label. |
| `BrutalTextField` | White fill, ink border, hard shadow, label above (Label style), live character counter at bottom right, focus state thickens the shadow to 6 dp. |
| `OtpField` | Six separate boxes, each a mini surface. The active box lifts (offset -2 dp) and shows a blinking cursor. |
| `BrutalCard` | Solid or dashed variants, optional colour (Orange, Yellow, White). |
| `StatusBanner` | Full-width pill-shaped banner: ON (Lime) or OFF (cream), icon, text, and a scrolling marquee line while ON. |
| `DotGridChart` | Grid of circles (white on yellow). Filled dots count up to the value. See motion 6.3. |
| `BrutalBottomSheet` | Slides up with ink top border and hard shadow upwards. Used for SIM chooser, confirmation and permission rationale. |
| `BrutalDialog` | Centred card with shadow, two stacked buttons. |
| `BrutalToast` | Pill at the top that drops in with a bounce and auto-dismisses. Success = Lime, error = Pink. |
| `FloatingNavBar` | Floating pill at the bottom with three icon buttons: Home, Activity, Settings. Selected item has a Yellow circle behind it that slides between tabs. |
| `WaveformBars` | Row of vertical rounded bars that bounce during preview playback. |
| Doodles | Asterisk (blue), star (yellow), squiggle (green), sparkle (pink), speech bubble, phone mascot with open mouth, two onboarding characters. |

Build a **Component Gallery** debug screen showing every component in all states. Use it to review the design system before building screens.

---

## 6. Motion system

Motion is a headline feature of Yapp. It should feel like physical, chunky blocks being slapped and snapped into place. It must always explain what changed (opened, saved, turned on) and never block the user.

### 6.1 Motion tokens (`MotionTokens.kt`)

| Token | Value | Use |
|---|---|---|
| `Micro` | 120 ms | Press, toggle, chip select |
| `Standard` | 280 ms | Component enter/exit |
| `Emphasis` | 450 ms | Screen transitions, shared elements |
| `Hero` | 700 ms | Signature moments (wipe, success burst) |
| `SpringSnappy` | damping 0.55, stiffness 900 | Presses |
| `SpringBouncy` | damping 0.5, stiffness 400 | Entrances with overshoot |
| `SpringGentle` | damping 0.8, stiffness 200 | Layout shifts |
| `EaseOutBack` | cubic-bezier(0.34, 1.56, 0.64, 1) | Pop-ins |
| `StaggerStep` | 60 ms | Delay between list items |

### 6.2 Signature transitions

1. **Brutal wipe.** On major screen changes (onboarding to sign in, sign in to home, setup success), three full-height colour blocks (Orange, Yellow, Lavender) with ink borders slide across the screen in sequence (stagger 80 ms, total about 500 ms). The destination screen swaps in while the blocks cover the screen, then the blocks exit the other side. Implement as `Wipe.kt` with a `WipeController` held at the root of `YappNavHost`, exposing `navigateWithWipe(route)`.
2. **Shared-element card expansion.** Tapping a scenario card on Home expands that same card (border, colour and shadow preserved) into the Scenario editor header. Back reverses it. Use `SharedTransitionLayout` with matching keys per scenario type.
3. **Slap-in push.** Regular forward navigation: the new screen enters from the right with a slight rotation (3 degrees to 0) and overshoot, while the old screen shifts left 15 percent and dims to 85 percent. Back is the mirror, without rotation.
4. **Bottom sheet slam.** Sheets rise with `SpringBouncy` and the scrim fades in at 40 percent ink.
5. **Success burst.** Confetti of small squares, stars and circles in the palette colours fires from the centre of the success card (see 6.4).

### 6.3 Micro-interactions

| Interaction | Motion |
|---|---|
| Button press | Face moves 4 dp toward shadow in `Micro`, springs back with overshoot. Optional light haptic. |
| Toggle | Knob slides with squash and stretch (stretches to 1.3x width mid-travel, then settles). Track colour changes with a quick wipe from the knob. |
| Chip select | Pops to 1.08x scale then settles; shadow appears. |
| Text field focus | Shadow grows from 4 to 6 dp, label nudges up 2 dp. |
| Character counter | Pulses in Pink when within 10 characters of the limit. |
| Number stats | Count up from 0 with ease-out over `Hero`; the dot grid fills dot by dot with a 12 ms stagger. |
| Status marquee | Continuous horizontal ticker "forwarding is on, missed calls get yapped" while ON. Respect reduced motion. |
| Waveform | Bars bounce with randomised amplitude while a preview plays; settle to a flat line when stopped. |
| Error | Whole component shakes (rotation plus horizontal offset, three oscillations, `Standard`). |
| Doodle idle | Stickers on onboarding slowly bob and rotate (2 to 4 seconds, sine easing). Only on onboarding and empty states. |
| Pull to refresh | A spinning asterisk sticker. |

### 6.4 Per-screen motion spec

| Screen | Motion |
|---|---|
| Splash | Wordmark "Yapp" drops in letter by letter with overshoot (50 ms stagger), speech-bubble tail pops last, then auto-advance. |
| Onboarding | Pager with parallax: headline, doodle cards and stickers move at different speeds (1.0x, 0.6x, 0.3x). Cards tilt as they leave. Active dot stretches into a pill. Sign in button bounces once when the last slide settles. |
| Sign in | Fields pop in with stagger. Send OTP button shows loading dots, then the wipe to OTP. |
| OTP | Boxes fill with a pop. Wrong code: shake. Correct code: boxes flip to Lime one by one, then the wipe to Home. |
| Home | Welcome line slides in, the four circle shortcuts pop with stagger (60 ms), orange card slaps in from below with overshoot, yellow stats card slides in from the right, stats count up. Status banner drops from the top. |
| Scenario editor | Header is the shared-element card. Text field, chips and Preview button stagger in. Saving: button morphs into a check with a small burst. |
| Voice picker | Voice cards stagger. Tapping play makes the card's waveform animate and the card lifts 4 dp. |
| Setup (3 steps) | Progress bar blocks fill with a bounce. Steps slide horizontally with the slap-in push. The "exact code" box types itself out character by character. |
| Test call | A ringing phone mascot shakes while waiting (rotation oscillation with expanding rings). On received: rings stop, bubble pops with "Greeting played", then success burst. |
| Status and Turn off | Rows flip their toggles in sequence when Turn off all is confirmed. Banner changes to OFF with a wipe from left to right. |
| Activity | Entries drop in with stagger. Clear log: entries fall away and the empty state's doodle pops in. |
| Settings | Rows slide in with stagger. Delete confirmations use the dialog slam. |

### 6.5 Reduced motion and performance

- `MotionPrefs.reduced` reads the system animator duration scale (`Settings.Global.ANIMATOR_DURATION_SCALE == 0`) and an in-app toggle in Settings. When reduced: no wipe, no parallax, no confetti, no marquee, no idle bobbing. Keep short fades and instant state changes.
- Target 60 fps on a mid-range phone. Avoid recomposition in animations: use `graphicsLayer`, `Animatable` and `drawBehind` instead of recomposing layouts.
- Confetti and doodles are drawn on one `Canvas` each with a capped particle count (40).
- Add a **Motion Lab** debug screen with a button for each signature transition and micro-interaction so they can be reviewed in isolation.

---

## 7. Screens, routes and copy

Routes: `splash`, `onboarding`, `signin`, `otp`, `home`, `scenario/{type}`, `voices/{type}`, `setup`, `testcall`, `status`, `activity`, `settings`, `privacy`. Bottom nav tabs: `home`, `activity`, `settings`.

| Screen | Content and copy |
|---|---|
| Onboarding (3 slides) | Headlines: "Make missed calls fun", "One message for every situation", "You stay in control". Sub line: "Your phone speaks for you, in your voice style." Button: "Sign in". |
| Sign in | Title "Your number, your greeting". Field "Mobile number" with +91 chip. Button "Send OTP". Small text "We only use your number to match your calls." |
| OTP | Title "Enter the 6-digit code". Resend timer "Resend in 0:30". Error "That code doesn't match. Try again." |
| Home | "Welcome back, {name}!", shortcuts: Busy, No answer, Unreachable, Test. Orange card: "Write a message" with latest message preview. Yellow card: "Calls greeted this month". Banner: "Forwarding is on" or "Forwarding is off". |
| Scenario editor | Title per scenario. Field label "What should callers hear?" Counter "0/160". Chips: English, Hindi, Hinglish. Template chips (3 per scenario). Buttons: "Preview", "Save message". |
| Voice picker | Cards: name, short description, play button, "Use this voice". |
| Setup step 1 | "Here's what will happen." "When you don't answer, your calls go to our number, which plays your message." "Calls you answer are never touched." |
| Setup step 2 | "These are the exact codes." Shows each code in a monospace box. "You can turn this off any time." |
| Setup step 3 | "Allow Yapp to set this up." Buttons "Turn on" and "Not now". Permission rationale sheet explains why the phone permission is needed. |
| Test call | "Ask a friend to call you and don't pick up." States: Waiting, Call received, Greeting played, Didn't work. Retry button "Try again". |
| Status | Rows per scenario with toggle and "Last checked" text. Full-width button "Turn off all". Confirmation: "Turn off Yapp? Your calls will go back to the operator's messages." |
| Activity | "Calls greeted: {n}". Optional list: time, scenario, masked caller. Button "Clear log". Empty: "No missed calls yet." |
| Settings and privacy | Plain summary "What we store": message audio and settings. "What we don't": call recordings, contacts. Rows: Reduce motion, Clear log, Delete account, Privacy policy, Help. |

Copy rules: active voice, sentence case, buttons name the exact action ("Save message", "Turn off all"), errors say what happened and what to do, empty states invite an action.

**Required states for every screen:** loading (skeleton blocks with an animated shimmer-free pulse), empty, error with retry, offline banner, and a long-text / large-font variant.

---

## 8. Fake data layer

Define these interfaces in `domain/repository` and implement them in `data/fake` with `delay()` to simulate latency (300 to 1200 ms).

```kotlin
interface AuthRepository {
    suspend fun sendOtp(phone: String): Result<Unit>
    suspend fun verifyOtp(code: String): Result<User>       // accept "123456", reject others
    suspend fun deleteAccount(): Result<Unit>
    val session: Flow<User?>
}
interface ScenarioRepository {
    fun scenarios(): Flow<List<Scenario>>
    suspend fun save(scenario: Scenario): Result<Scenario>   // simulate 1.5 s "generating voice"
    suspend fun preview(type: ScenarioType, text: String, voiceId: String): Result<PreviewHandle>
}
interface VoiceRepository { fun voices(language: Language): Flow<List<Voice>> }
interface ForwardingManager {
    val state: Flow<ForwardingState>
    suspend fun enable(types: Set<ScenarioType>): Result<Unit>
    suspend fun disableAll(): Result<Unit>
    fun codesFor(types: Set<ScenarioType>): List<ForwardingCode>
}
interface TestCallRepository { fun start(): Flow<TestCallStatus> }  // Waiting -> Received -> Played after ~6 s
interface ActivityRepository {
    fun summary(): Flow<ActivitySummary>
    suspend fun clear(): Result<Unit>
}
```

- Seed data: user "Ansh", three scenarios (Busy has a message, the others are empty), 6 voices (3 English, 3 Hindi), 12 activity entries with masked numbers.
- `DebugFlags` (debug builds only, opened from a hidden long-press on the Home title): force errors, force offline, slow network, empty data, large font preview, reduced motion.
- The real `ForwardingManager` will later send the codes listed in the PRD/TRD. For now `codesFor()` returns the real code strings so the consent screen shows realistic content, but nothing is dialled.

---

## 9. Phases

### Phase 0: Bootstrap
**Prompt:** `Execute Phase 0 from README.md. Stop when the acceptance list is complete.`

- Create the project, version catalog, Hilt, Navigation Compose, DataStore, and the package structure from section 4.
- Bundle the two fonts. Create empty `YappTheme`.
- Set up CI-style local checks: `lint`, `testDebugUnitTest`, `assembleDebug`.
- Add the debug source set for the Component Gallery and Motion Lab (empty shells).

**Acceptance:** app launches to a blank cream screen, fonts load, lint passes, repo committed.

### Phase 1: Design system and components
**Prompt:** `Execute Phase 1 from README.md. Build tokens, BrutalSurface and every component in section 5.5, then the Component Gallery.`

- Implement tokens (colour, type, shape, spacing) exactly as specified.
- Implement `BrutalSurface` and all components with their pressed, disabled, selected, focused and error states.
- Draw all doodles with `Canvas` or vector drawables.
- Build the **Component Gallery** debug screen.
- Add `@Preview`s and screenshot tests for each component.

**Motion deliverables:** press travel, toggle squash and stretch, chip pop, field focus growth, shake, loading dots.

**Acceptance:** gallery shows every component in every state and matches the reference style (thick outlines, hard shadows, pastel circles, orange and yellow cards). Contrast and 48 dp targets verified.

### Phase 2: Motion system and navigation shell
**Prompt:** `Execute Phase 2 from README.md. Build motion tokens, the wipe, shared element setup, stagger, count-up, confetti, marquee, reduced-motion handling, the nav graph with placeholder screens, and the Motion Lab.`

- Implement `MotionTokens`, `MotionPrefs`, `Wipe`, `Stagger`, `CountUp`, `Confetti`, `Shake`, `Marquee`.
- Build `YappNavHost` with all routes as placeholders, the slap-in push transition and `navigateWithWipe`.
- Wrap the graph in `SharedTransitionLayout`.
- Add `FloatingNavBar` with the sliding selector.
- Build the **Motion Lab** screen.

**Acceptance:** every signature transition can be triggered from the Motion Lab, runs smoothly, and is disabled or simplified when reduced motion is on.

### Phase 3: Splash, onboarding, sign in, OTP
**Prompt:** `Execute Phase 3 from README.md. Build splash, onboarding pager with parallax, sign in and OTP with fake auth.`

- Splash with the letter-drop wordmark.
- Onboarding pager with three slides, doodle characters, parallax, tilt-out, stretching dots.
- Sign in and OTP screens using fake `AuthRepository` (code `123456` succeeds).
- Persist the "seen onboarding" flag and the mock session in DataStore.
- Wipe transitions between onboarding, sign in, OTP and Home.

**Acceptance:** first launch shows splash, then onboarding, then sign in, OTP and Home. Relaunch skips onboarding. Wrong OTP shakes, correct OTP flips boxes to Lime.

### Phase 4: Home and shell
**Prompt:** `Execute Phase 4 from README.md. Build Home exactly as in section 7 with all entrance motion, plus the floating nav bar.`

- Welcome row, four circle shortcuts, orange "Write a message" card with latest message pill, yellow stats card with dot grid and count-up, status banner with marquee.
- Staggered entrance sequence from 6.4.
- Pull to refresh with spinning asterisk.
- Loading, empty and error states.

**Acceptance:** Home visually matches the reference (cream background, outlined pastel circles, orange card with inner pill, yellow dashed stats card). Entrance sequence plays once per visit, not on every recomposition.

### Phase 5: Scenario editor and voice picker
**Prompt:** `Execute Phase 5 from README.md. Build the scenario editor, templates, voice picker and preview with the shared-element card expansion.`

- Shared-element expansion from Home card or shortcut to the editor.
- Text field with live counter, language chips, template chips, save with the 1.5 s fake "generating voice" state and success morph.
- Voice picker with waveform animation. Optionally speak previews using on-device `TextToSpeech`.
- Validation errors (empty text, over limit, rejected text) with shake and clear copy.

**Acceptance:** saving updates the Home card preview. Back navigation reverses the shared element smoothly. Error states are covered.

### Phase 6: Consent, setup, test call, status
**Prompt:** `Execute Phase 6 from README.md. Build the 3-step consent and setup flow, SIM chooser sheet, permission rationale sheet, test call and the status screen using the fake ForwardingManager.`

- Three-step setup with progress blocks, typed-out codes box, "Turn on" and "Not now".
- SIM chooser bottom sheet (fake two SIMs) and permission rationale sheet.
- Test call with ringing mascot, ring waves, success burst and failure state with retry.
- Status screen with per-scenario toggles and a prominent **Turn off all** with confirmation dialog and sequential toggle flip.
- The Turn off control must be as visible as Turn on on every relevant screen.

**Acceptance:** the full flow from "write message" to "forwarding on" to "test call success" to "turn off" works end to end on fake data, with every motion in 6.4 present.

### Phase 7: Activity, settings, privacy, system states
**Prompt:** `Execute Phase 7 from README.md. Build Activity, Settings, Privacy, and add loading, empty, error, offline and large-font variants everywhere.`

- Activity list with stagger and clear-log animation, empty state with doodle.
- Settings with Reduce motion toggle, privacy summary, delete flows with dialog slam.
- Audit every screen for the five required states (section 7).
- Add the DebugFlags menu.

**Acceptance:** every screen can be forced into loading, empty, error, offline and large-font states from the debug menu, and each looks intentional.

### Phase 8: Polish, accessibility and demo build
**Prompt:** `Execute Phase 8 from README.md. Run the motion audit, accessibility pass, performance pass, app icon, and prepare the demo build.`

- **Motion audit:** every item in 6.3 and 6.4 verified. Remove any motion that does not explain a change.
- **Accessibility:** TalkBack labels and order, 48 dp targets, contrast, font scale up to 200 percent, reduced motion verified.
- **Performance:** check jank in the Motion Lab and onboarding, cap particles, avoid recomposition in animations.
- App icon (speech bubble on a yellow rounded square), splash, adaptive icon, app name "Yapp".
- Screenshot tests for key screens. Short written demo script (60 seconds) covering the flow.
- Remove placeholder strings and unused assets. Update this README's checklist.

**Acceptance:** demo build runs the entire flow smoothly on a mid-range phone, passes lint and tests, and is ready for the real backend.

---

## 10. Global QA checklist

- [x] No blur shadows, gradients or elevation anywhere.
- [x] Every interactive element has a pressed state and a 48 dp target.
- [x] Every screen has loading, empty, error, offline and large-font states.
- [x] All colours, sizes and durations come from tokens.
- [x] Reduced motion switches off wipe, parallax, confetti, marquee and idle bobbing.
- [x] ON/OFF is never conveyed by colour alone.
- [x] Turn off is as prominent as Turn on.
- [x] No network calls, analytics or unlisted libraries.
- [x] Lint, unit tests and screenshot tests pass.
- [x] The app works fully offline on fake data.

---

## 11. Hand-off to "steady" (caller and backend)

When the UI is approved, the next step swaps the fake implementations for real ones without changing any screen:

| Fake | Real replacement |
|---|---|
| `FakeAuthRepository` | Firebase phone auth plus backend `/v1/users` |
| `FakeScenarioRepository` | Backend `/v1/scenarios` with Polly audio generation |
| `FakeVoiceRepository` | Backend `/v1/voices` |
| `FakeForwardingManager` | Real USSD/dialer code sending and `/v1/forwarding/events` |
| `FakeTestCallRepository` | Backend `/v1/test-calls` polling |
| `FakeActivityRepository` | Backend `/v1/activity` |

Keep the interfaces stable. If the UI needs a change to an interface during these phases, note it here so the backend plan stays in sync.

---

## 12. Logo switcher

Yapp supports 9 selectable mascot logos (`Ringo` as default `main`, plus `Jazz`, `Jhumki`, `Lilac`, `Kiwi`, `Tango`, `Pixel`, `Indigo`, and `Echo`), each backed by an adaptive launcher icon (`#FFF6E5` cream background + 18% inset foreground):

- **Activity aliases (`AndroidManifest.xml`):** `MainActivity` is exported without a `LAUNCHER` filter; 9 `<activity-alias>` entries (`LogoMain` enabled by default, all others disabled) point to `.MainActivity` with their own adaptive icons.
- **Repository (`LogoRepository` / `LogoRepositoryImpl`):** Persists the selected `AppLogo.id` in DataStore, serialises `select()` calls with a `Mutex`, enables the target alias before disabling others (`DONT_KILL_APP`), and reconciles alias state on app start in `YappApplication`.
- **Mascot & Picker (`YappMascot`, `LogoPickerScreen`):** `YappMascot` observes `LogoRepository.current` via `LocalAppLogo` so Splash, the Home avatar, Settings (`App logo`), and empty states update immediately with a `SpringBouncy` flip. `LogoPickerScreen` (`logo_picker`) presents a 3-column neubrutalist grid with pop + 20-particle confetti on selection and shake on re-tap.
