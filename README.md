# 🌙 Lucid Wake — Circadian Smart Alarm & Sleep Advisor

**Lucid Wake** is an intelligent, scientifically informed circadian alarm clock for Android. Designed with a true **OLED Deep Black** aesthetic, it protects melatonin synthesis at night and wakes you up during your lightest sleep phases using ultradian cycle calculation and AI sleep coaching powered by **Google Gemini**.

---

## ✨ Key Features

- **🔬 Circadian Light Profiles**: Evidence-based color environments designed to eliminate blue-light spikes and reduce visual fatigue:
  - *OLED Deep Dark* — Pure black `#000000` with high-contrast amber accents to turn off OLED pixels.
  - *Warm Amber / Red Shift* — Melatonin shield blocking sleep-disrupting wavelengths.
  - *Muted Sage Green* — Low-neurological-strain soothing palette.
  - *Soft Dusty Blue* & *Warm Desaturated Earth*.
- **🤖 AI Sleep Cycle Advisor (Gemini)**: Analyzes 90-minute ultradian REM/NREM cycles to recommend optimal bedtimes and wake times, eliminating sleep inertia.
- **⏰ Smart Wake Windows**: Configurable 30-minute wake-up intervals that gradually awaken you before deep sleep sets in.
- **🗣️ Personalized Voice Greetings**: Dynamic Text-to-Speech coaching tailored to your morning goals and chosen motivator personas (Coach, Stoic, Mindful).
- **🧩 Cognitive Dismissal Challenges**: Prevents accidental snooze with customizable mental challenges (arithmetic, puzzles).
- **🎁 AdMob Rewarded Access**: Ethical, transparent value exchange using AdMob Rewarded Video to unlock premium visual environments for 24 hours.

---

## 🛠️ Tech Stack & Architecture

- **Language**: 100% Kotlin
- **UI Toolkit**: Modern **Jetpack Compose** with Material Design 3 (M3)
- **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture with Kotlin Coroutines & `StateFlow`
- **Local Persistence**:
  - **Room Database**: Encrypted local storage for alarms, schedules, and custom user profiles.
  - **Jetpack Preferences DataStore**: Reactive 24-hour timestamp evaluation for premium feature unlocks.
- **AI Integration**: Google GenAI SDK (Gemini) for sleep cycle analysis and morning greeting generation.
- **Monetization**: Google Mobile Ads SDK (AdMob Rewarded Video).
- **Hardware Integration**: Exact alarm scheduling via `AlarmManager`, Foreground Service audio playback, and Android TTS engine.
- **Testing**: Robolectric & Roborazzi screenshot regression testing.

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17+
- Android SDK 36 (Minimum SDK: 24 / Android 7.0)

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/
alihaider1001/lucid-wake.git
