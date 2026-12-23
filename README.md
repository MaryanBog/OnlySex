# OnlySex

A private, 100% offline intimate game hub ("The Table") for consenting adults, built with **Kotlin Multiplatform** and **Compose Multiplatform**. Zero tracking, no ads, no accounts, and no network permissions.

* **Google Play:** https://play.google.com/store/apps/details?id=com.onlysex.app

---

## 1. Core Architecture & Design Rules
* **1.1 Unified Offline Hub (`HubScreen`):** A dark tabletop screen (`#12090F`) with a hexagonal grid background, quick 1-tap `EN` / `RU` language toggle, and illustrated vertical cards (`card_onlysex.webp`, `card_secret_desires.webp`, the Edging Duel artwork, plus upcoming mode artworks) that adapt to both portrait and landscape orientations.
* **1.2 Independent Experiences:** All modes share the dark theme, bundled typography (`OnlySexTheme` with `app_regular.ttf`, `app_semibold.ttf`, `app_bold.ttf`), and localized strings (`values/strings.xml` + `values-ru/strings.xml`), while keeping their gameplay mechanics completely separate.
* **1.3 Privacy First:** Zero cloud storage, zero analytics, and instant session wipe.

---

## 2. OnlySex (Action Party Game) — *Active*
**No questions. No truth. Only action.**  
An offline intimate party game for **Solo**, **2 Players**, and **3 Players** on a single device.

### 2.1 Key Features
* **Three Game Modes:** Solo, 2 Players, and 3 Players.
* **5 Progressive Intensity Levels:** Smoothly escalate from sensual warm-up (Level 1) to maximum intensity (Level 5), adjustable between turns.
* **Shake-to-Reveal Gameplay:** Shake the phone to randomly select the active player and reveal a timed challenge from **580+ tasks**.
* **Temporary Animal Totems & Accessories:** Players pick temporary animal totems, gender preferences, and available toys/accessories for anonymous role matching without real names.
* **PASS / Penalty & Instant STOP:** Voluntary alternative challenges (80+ penalties) when skipping turns in multiplayer, instant skip in Solo mode, and a one-tap **STOP** button that immediately ends the session and wipes all temporary state.

---

## 3. Secret Desires (Blind Fantasy Matcher) — *Active*
**No awkward talks. Swipe privately. Reveal only mutual matches.**  
A pass-and-play card-swiping game for **2** or **3** participants on a single device, styled with a signature cyan-to-violet neon gradient (`#38BDF8` → `#A855F7`).

### 3.1 Key Features
* **2-Step Onboarding:**
  1. **Players Setup:** Choose **2** or **3** participants and tap cards to set each partner's gender (*Man*, *Woman*, *Non-binary*) with distinct color-coding.
  2. **Deck Vibes (2×3 Bento Grid):** Toggle any combination of **6 categories** (**60 bilingual cards** total, 10 per category): *Romance & Massage*, *Oral & Teasing*, *Domination & Control*, *Bondage & Toys*, *Bold & Anal Play*, and *Roleplay & Dirty Talk*.
* **Fast 15-Card Rounds:** Each round randomly selects **15 cards** from the chosen categories (`shuffled().take(15)`).
* **Pass-and-Play Privacy:** A privacy lock screen (*"Pass the phone"*) separates each player's turn so nobody sees another player's swipes. Players swipe **Yes (♥)**, **Maybe (★)**, or **No (✕)**.
* **Tonight's Pick Ending:** Rejected cards are discarded permanently. At the end, the app highlights **one top mutual match** for tonight with a reroll button (*"Pick another match"*) and an optional full list view of all overlapping matches.

---

## 4. Edging Duel (Hold-to-Resist Control Game) — *In Development*
**Hold the button. Resist the edge. Don't break first.**  
A real-time, two-player tactile endurance game.

### 4.1 Implemented — Patch 007: Edging Duel Setup
* Third illustrated card in the hub and navigation to the new game.
* Dedicated welcome screen and three-step setup flow.
* Two players with distinct temporary animal totems.
* Three selectable modes: **Duel**, **Together**, and **Chaos**.
* Five difficulty levels and **Fixed / Progressive** difficulty progression.
* Session length: **5 / 10 / 20 / Endless** rounds.
* **Quick Game** option.
* English and Russian UI localization.
* Patch 007 was applied successfully; Android debug build completed in 38 seconds without errors (reported by the developer).

### 4.2 Next — Patch 008: Edging Duel Engine
* Implement the independent game engine and session state using the setup options.
* Implement round sequencing, player roles, timers, scoring and mode-specific rules.
* Implement the touch-and-hold controller, release detection, visual and vibration feedback, and cooldown handling. An unconditional STOP must remain available without penalty.
* Apply the selected difficulty, progression and round limit; support Endless sessions.
* Implement gameplay state controls, round transitions and the results screen.
* Clear temporary session data when the game ends.
* Verify the Android build and test all three modes, difficulty settings, round limits, Quick Game and interruption handling.
* Cards, events and mini-games are explicitly outside patch 008.

### 4.3 Remaining Work After Patch 008
* Implement the game-specific cards, events and mini-games in subsequent patches; their detailed rules and content still need to be finalized.
* Integrate these features with the engine and validate their behavior across all three modes.
* Complete EN/RU localization, UI polish, portrait/landscape testing, offline/privacy checks and end-to-end gameplay testing.
* Mark the third game as **Active** only after its full gameplay flow is implemented and verified.

**Current status:** Setup is implemented. Patch 008 has not been created or verified. Full gameplay is not yet complete.

---

## 5. Silent Sexting (Burn-After-Reading Local Chat) — *Planned*
**No talking allowed. Pass the phone. Messages self-destruct.**  
A private pass-and-play messenger for **2** or **3** participants sitting in the same room under a strict rule of silence.

### 5.1 Planned Mechanics
* **Rule of Silence:** Spoken words are forbidden; all flirting, dares, and commands happen strictly through the screen.
* **Quick Provocation Chips & Custom Input:** Pick from ready-made bold dares/commands or type a secret desire, then pass the phone.
* **Self-Destructing Messages:** Once the recipient taps to reveal a message, a 5-to-10-second countdown wipes it from memory forever.

---

## 6. Project Structure
### 6.1 Kotlin Multiplatform Source (`shared/src/commonMain/kotlin/com/onlysex/app/`)
* `navigation/AppNavigation.kt` — Central navigation between `HUB`, `OnlySex` party game flow, `DESIRES` flow, and the Edging Duel setup flow.
* `hub/HubScreen.kt` — Main tabletop hub with three illustrated mode cards.
* `games/secretdesires/ui/DesiresScreen.kt` — Complete flow for *Secret Desires* (Welcome, Players, Categories, Pass Device, Swipe Deck, Results).
* `games/onlysex/ui/welcome/`, `game/`, `players/`, `totems/`, `toys/`, `intensity/`, `penalty/`, `summary/` — *OnlySex* party game screens.
* `games/secretdesires/model/DesireCard.kt` — 60 bilingual desire cards across 6 categories.
* `core/theme/OnlySexTheme.kt` — Dark color scheme and custom typography.

### 6.2 Resources & Database
* `shared/src/commonMain/composeResources/drawable/` — Optimized `.webp` card artworks (`card_onlysex.webp`, `card_secret_desires.webp`).
* `shared/src/commonMain/composeResources/font/` — Bundled `.ttf` fonts (`app_regular.ttf`, `app_semibold.ttf`, `app_bold.ttf`).
* `shared/src/commonMain/composeResources/values/` & `values-ru/` — Full UI localization (`strings.xml`).
* `shared/src/commonMain/composeResources/files/content.json` — Compiled database for the *OnlySex* party game.
* `database/` — Source CSV tables (`tasks.csv`, `penalties.csv`, `totems.csv`, `toys.csv`, `categories.csv`) and `build_db.py`.
