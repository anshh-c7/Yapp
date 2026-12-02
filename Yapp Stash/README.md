<p align="center">
  <img src="assets/banner.svg" alt="Yapp: let your phone do the yapping" width="100%">
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-FFC93C?style=for-the-badge&logo=kotlin&logoColor=111111">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-D9CCFF?style=for-the-badge&logo=jetpackcompose&logoColor=111111">
  <img alt="Android" src="https://img.shields.io/badge/Android-DDF7A6?style=for-the-badge&logo=android&logoColor=111111">
  <img alt="Status" src="https://img.shields.io/badge/status-UI%20complete-FF6A2B?style=for-the-badge&labelColor=111111">
</p>

<p align="center">
  <img alt="Last commit" src="https://img.shields.io/github/last-commit/YOUR_USERNAME/yapp?style=for-the-badge&color=FF6A2B&labelColor=111111">
  <img alt="Stars" src="https://img.shields.io/github/stars/YOUR_USERNAME/yapp?style=for-the-badge&color=FFC93C&labelColor=111111">
  <img alt="Issues" src="https://img.shields.io/github/issues/YOUR_USERNAME/yapp?style=for-the-badge&color=FF7EB6&labelColor=111111">
  <img alt="License" src="https://img.shields.io/github/license/YOUR_USERNAME/yapp?style=for-the-badge&color=2F6BFF&labelColor=111111">
</p>

<p align="center">
  <a href="#-what-is-yapp"><img alt="About" src="https://img.shields.io/badge/ABOUT-FFF6E5?style=for-the-badge&labelColor=111111"></a>
  <a href="#-how-it-works"><img alt="How it works" src="https://img.shields.io/badge/HOW%20IT%20WORKS-FFC93C?style=for-the-badge&labelColor=111111"></a>
  <a href="#-meet-the-yapp-crew"><img alt="Crew" src="https://img.shields.io/badge/THE%20CREW-D9CCFF?style=for-the-badge&labelColor=111111"></a>
  <a href="#-run-it"><img alt="Run it" src="https://img.shields.io/badge/RUN%20IT-DDF7A6?style=for-the-badge&labelColor=111111"></a>
  <a href="#-roadmap"><img alt="Roadmap" src="https://img.shields.io/badge/ROADMAP-FF7EB6?style=for-the-badge&labelColor=111111"></a>
</p>

---

## 🟠 What is Yapp?

When you don't pick up, Indian operators play the same flat message for everyone: *"the number you are calling is busy"* or *"is not answering"*.

**Yapp lets you replace that moment with your own AI-voiced greeting**, with a different message for each situation: **busy**, **no answer** and **unreachable**. Write it, pick a voice, hear a preview, and turn it on. Calls you answer are never touched.

> [!NOTE]
> Yapp is a college project in active development. The complete Android UI is built and runs on fake data. The real call backend is the next milestone, so nothing is wired to a phone network yet.

---

## 🟡 How it works

The standard "busy / not answering" messages come from the operator's network, so an app can't replace them directly. Yapp uses **conditional call forwarding**: only calls you miss are forwarded to a number we control, which plays your message.

```mermaid
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#FFC93C','primaryBorderColor':'#111111','primaryTextColor':'#111111','lineColor':'#111111','fontFamily':'Arial'}}}%%
flowchart LR
    A["📞 Caller"] --> B["📱 Your phone<br/>busy / no answer"]
    B -->|"conditional forwarding"| C["☎️ Yapp number"]
    C --> D["⚙️ Backend webhook"]
    D --> E["🗣️ Your AI-voiced greeting"]
    E --> A
```

**Trust by design**
- Only *conditional* forwarding is used. Calls you answer never reach our servers.
- A plain-language consent screen shows the exact codes before anything changes.
- **Turn off** is always as visible as **Turn on**.
- No call recording and minimal data.

<details>
<summary><b>Why not hide the forwarding setup?</b></summary>

Hidden forwarding is what scammers do. Yapp shows every step, keeps a persistent ON/OFF status and makes it one tap to undo.
</details>

---

## 🟣 Features

| | Feature | Status |
|---|---|---|
| 🗣️ | Separate message per scenario (busy, no answer, unreachable) | UI done |
| 🎙️ | Voice picker with English, Hindi and Hinglish voices and live preview | UI done |
| 🛡️ | 3-step consent and setup flow, test call, one-tap Turn off all | UI done |
| 🎭 | Switchable app logo and mascot (9 characters) | In progress |
| 📊 | Calls-greeted stats and optional activity log | UI done |
| 🎞️ | Neubrutalist motion: wipes, shared-element cards, confetti, springy toggles | UI done |
| ☎️ | Real call forwarding and voice playback | Next |

---

## 📱 Screens

<table align="center">
  <tr>
    <td align="center"><img src="assets/screenshots/01-onboarding.png" width="190" alt="Onboarding"><br><sub><b>Onboarding</b></sub></td>
    <td align="center"><img src="assets/screenshots/02-home.png" width="190" alt="Home"><br><sub><b>Home</b></sub></td>
    <td align="center"><img src="assets/screenshots/03-editor.png" width="190" alt="Message editor"><br><sub><b>Message editor</b></sub></td>
    <td align="center"><img src="assets/screenshots/04-setup.png" width="190" alt="Consent and setup"><br><sub><b>Consent and setup</b></sub></td>
  </tr>
</table>

---

## 🟢 Meet the Yapp crew

Pick the one that feels like you. The same character shows up as your home screen icon and across the app.

<table align="center">
  <tr>
    <td align="center"><img src="assets/characters/main.png" width="150" alt="Ringo"><br><b>Ringo</b><br><sub>Always on the line</sub></td>
    <td align="center"><img src="assets/characters/jazz.png" width="150" alt="Jazz"><br><b>Jazz</b><br><sub>Smooth talker</sub></td>
    <td align="center"><img src="assets/characters/jhumki.png" width="150" alt="Jhumki"><br><b>Jhumki</b><br><sub>Swings by every call</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/characters/lilac.png" width="150" alt="Lilac"><br><b>Lilac</b><br><sub>Calm, cool, connected</sub></td>
    <td align="center"><img src="assets/characters/kiwi.png" width="150" alt="Kiwi"><br><b>Kiwi</b><br><sub>Fresh news only</sub></td>
    <td align="center"><img src="assets/characters/tango.png" width="150" alt="Tango"><br><b>Tango</b><br><sub>Ready to talk</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/characters/pixel.png" width="150" alt="Pixel"><br><b>Pixel</b><br><sub>Sharp and sassy</sub></td>
    <td align="center"><img src="assets/characters/indigo.png" width="150" alt="Indigo"><br><b>Indigo</b><br><sub>Keeps it real</sub></td>
    <td align="center"><img src="assets/characters/echo.png" width="150" alt="Echo"><br><b>Echo</b><br><sub>Loud and clear</sub></td>
  </tr>
</table>

---

## 🧱 Design system: neubrutalism

Thick black outlines, hard offset shadows (no blur), flat colour, chunky type and doodle stickers.

<p>
  <img alt="Cream" src="https://img.shields.io/badge/Cream-FFF6E5?style=for-the-badge&labelColor=111111">
  <img alt="Ink" src="https://img.shields.io/badge/Ink-111111?style=for-the-badge&labelColor=111111&logoColor=FFF6E5">
  <img alt="Orange" src="https://img.shields.io/badge/Orange-FF6A2B?style=for-the-badge&labelColor=111111">
  <img alt="Yellow" src="https://img.shields.io/badge/Yellow-FFC93C?style=for-the-badge&labelColor=111111">
  <img alt="Lavender" src="https://img.shields.io/badge/Lavender-D9CCFF?style=for-the-badge&labelColor=111111">
  <img alt="Lime" src="https://img.shields.io/badge/Lime-DDF7A6?style=for-the-badge&labelColor=111111">
  <img alt="Pink" src="https://img.shields.io/badge/Pink-FF7EB6?style=for-the-badge&labelColor=111111">
  <img alt="Blue" src="https://img.shields.io/badge/Blue-2F6BFF?style=for-the-badge&labelColor=111111">
</p>

<details>
<summary><b>Tokens and motion rules</b></summary>

| Token | Value |
|---|---|
| Border | 2.5 dp solid ink |
| Shadow | 4 dp right and down, solid ink, no blur |
| Corners | 20 dp cards, pill buttons, circle icon buttons |
| Display font | Bagel Fat One |
| Body font | Plus Jakarta Sans |
| Motion | Springy presses, a three-block wipe between major screens, shared-element card expansion, confetti on success. Everything respects "reduce motion". |

</details>

---

## 🛠️ Tech stack

| Layer | Choice |
|---|---|
| App | Kotlin, Jetpack Compose, Navigation Compose, Hilt, DataStore |
| Today's data | Fake repositories behind clean interfaces, so real ones can be swapped in |
| Planned backend | FastAPI webhook, Twilio voice with Amazon Polly voices (Lite plan) |
| Production path | AWS Lambda, DynamoDB, S3 and an Indian telephony provider |

---

## 🧭 Project structure

```
yapp/
├─ app/                     Android app (Compose UI, fake data layer)
├─ assets/
│  ├─ banner.svg            Animated README banner
│  ├─ characters/           The 9 logo characters (main.png = default)
│  └─ screenshots/          App screenshots used in this README
├─ docs/                    PRD, TRD and the UI build plan
└─ README.md
```

---

## 🚀 Run it

**You need:** Android Studio (latest stable) and an emulator or Android phone (Android 8.0 / API 26 or higher).

```bash
git clone https://github.com/YOUR_USERNAME/yapp.git
cd yapp
# open the folder in Android Studio, let Gradle sync, then press Run
```

**Demo login:** any phone number works, and the OTP is `123456`. All data is fake and stays on the device.

---

## 🗺️ Roadmap

- [x] Product requirements and technical design (PRD + TRD)
- [x] Complete neubrutalist UI with motion, built on fake data
- [ ] Logo switcher: 9 characters, launcher icon and in-app mascot
- [ ] Lite backend: webhook returns the saved message using Polly voices
- [ ] Real conditional forwarding from the app (Android)
- [ ] Test-call verification against the real backend
- [ ] India-native telephony number after KYC
- [ ] Per-caller messages and AI message-taking mode

---

## 🔒 Privacy and limits

- No recording of callers. Caller numbers aren't stored by default.
- iPhone can't set call forwarding from an app, so iOS would use a guided manual step.
- Operator behaviour for forwarding varies across Jio, Airtel and Vi, so it needs testing on real SIMs.
- Caller phone numbers are personal data under India's DPDP Act 2023. Get proper legal advice before any public launch.

---

## 🤝 Contributing

Issues and ideas are welcome. Keep to the design rules above: thick outlines, hard shadows, no gradients or blur.

## 📄 License

Add a `LICENSE` file (MIT is a simple choice) and update the badge above.

<p align="center">
  <br>
  <img alt="Made with attitude" src="https://img.shields.io/badge/MADE%20WITH-ATTITUDE%20%26%20ANDROID%20STUDIO-111111?style=for-the-badge&labelColor=FF6A2B">
  <br><sub>Built by [your name] as a college project.</sub>
</p>
