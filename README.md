# OnlySex

A private, 100% offline intimate game and communication hub ("The Table") for consenting adults, built with **Kotlin Multiplatform** and **Compose Multiplatform**. Zero tracking, no ads, no accounts, and no network permissions.

* **Google Play:** https://play.google.com/store/apps/details?id=com.onlysex.app

---

## 1. Product Vision, Architecture & Design Rules

OnlySex helps adults overcome embarrassment and fear of rejection, communicate their wishes and feelings, and build mutual understanding. The phone is a facilitator, not the center of intimacy.

| Experience | Purpose | Core question | Status |
| --- | --- | --- | --- |
| OnlySex | Variety and discovery | What could we try together? | Active; review planned |
| Secret Desires | Private matching of wishes | What do we both want? | Active; review planned |
| Intimate Signals | Communication and feedback | How can we understand each other better? | Approved concept; implementation pending |

### 1.1 Shared principles

* Privacy: never disclose unilateral wishes or private answers without permission.
* Mutuality: suggestions are invitations, not obligations; consent is ongoing and can be withdrawn at any time.
* Simplicity: minimal setup, clear controls, minimal phone interaction.
* Voluntary participation: any participant may decline, pause or stop without pressure or penalty. Review legacy mechanics against this principle.
* Practical value: each feature must support real communication or intimacy, rather than add complexity for its own sake.
* Independent experiences: do not duplicate the purpose of another hub card.

### 1.2 Architecture

* **Unified Offline Hub (`HubScreen`):** dark tabletop (`#12090F`), hexagonal grid, one-tap EN/RU toggle, illustrated vertical cards, portrait and landscape support.
* **Shared design:** `OnlySexTheme`, bundled `app_regular.ttf`, `app_semibold.ttf`, `app_bold.ttf`, localized `values/strings.xml` and `values-ru/strings.xml`. Each experience retains its own visual accents and independent state.
* **Privacy first:** no network, analytics, cloud storage or accounts. Temporary session data is cleared on exit; only non-intimate technical preferences may persist.
* **Status discipline:** distinguish existing implementation from approved design and future work. Do not mark a feature active until implemented and verified.

---

## 2. OnlySex (Action Party Game) — *Active*
**No questions. No truth. Only action.**  
An offline intimate party game for **Solo**, **2 Players**, and **3 Players** on a single device.

### 2.1 Existing Features (as documented in the previous README)
* **Three Game Modes:** Solo, 2 Players, and 3 Players.
* **5 Progressive Intensity Levels:** Smoothly escalate from sensual warm-up (Level 1) to maximum intensity (Level 5), adjustable between turns.
* **Shake-to-Reveal Gameplay:** Shake the phone to reveal a timed challenge from **580+ tasks**.
* **Temporary Animal Totems & Accessories:** Players pick temporary animal totems, gender preferences, and available toys/accessories for anonymous role matching without real names.
* **PASS / Penalty & Instant STOP:** Voluntary alternative challenges (80+ penalties) when skipping turns in multiplayer, instant skip in Solo mode, and a one-tap **STOP** button that immediately ends the session and wipes all temporary state.

### 2.2 Planned review after Intimate Signals

Keep random discovery as the unique purpose. Review the existing flow, consent controls, accessibility and PASS/Penalty behavior against the shared principles. Declining an activity must never create an obligation to perform an alternative. Exact changes will be agreed separately; no implementation changes are claimed here.

---

## 3. Secret Desires (Blind Fantasy Matcher) — *Active*
**No awkward talks. Swipe privately. Reveal only mutual matches.**  
A pass-and-play card-swiping game for **2** or **3** participants on a single device, styled with a signature cyan-to-violet neon gradient (`#38BDF8` → `#A855F7`).

### 3.1 Existing Features (as documented in the previous README)
* **2-Step Onboarding:**
  1. **Players Setup:** Choose **2** or **3** participants and tap cards to set each partner's gender (*Man*, *Woman*, *Non-binary*) with distinct color-coding.
  2. **Deck Vibes (2×3 Bento Grid):** Toggle any combination of **6 categories** (**60 bilingual cards** total, 10 per category): *Romance & Massage*, *Oral & Teasing*, *Domination & Control*, *Bondage & Toys*, *Bold & Anal Play*, and *Roleplay & Dirty Talk*.
* **Fast 15-Card Rounds:** Each round randomly selects **15 cards** from the chosen categories (`shuffled().take(15)`).
* **Pass-and-Play Privacy:** A privacy lock screen (*"Pass the phone"*) separates each player's turn so nobody sees another player's swipes. Players swipe **Yes (♥)**, **Maybe (★)**, or **No (✕)**.
* **Tonight's Pick Ending:** Rejected cards are discarded permanently. At the end, the app highlights **one top mutual match** for tonight with a reroll button (*"Pick another match"*) and an optional full list view of all overlapping matches.

---

### 3.2 Planned review after Intimate Signals

Preserve independent private choices and mutual-only disclosure. Never reveal rejected or unilateral wishes, individual votes or private preferences through results. Review the handling of Maybe, group matches, privacy handover, session cleanup and consent wording. Matching is not consent to act. Keep this experience distinct from feedback about feelings in Intimate Signals. Exact changes will be agreed separately.

---

## 4. Intimate Signals — *Approved concept / implementation pending*

**Connect. Communicate. Understand.**

Replaces Edging Duel as the third hub card. A private communication assistant for two adult partners using one device. It helps partners express needs, boundaries, feelings and feedback before, during and after intimacy. Its long-term purpose is to make direct communication easier, so the device becomes less necessary over time.

### 4.1 Scope and navigation

* Hub → Intimate Signals home → Before / During / After, each independently accessible. Settings and back navigation on the home screen.
* No competition, scores, winners, penalties, levels, rounds, tactical decks, random events, digital challenges, mini-games or endurance timers.
* No accounts, networking, intimate answer history, action history, compatibility ratings or psychological diagnosis.
* Both partners can stop at any time. A shared result never constitutes consent.

### 4.2 Before — Understand each other's needs

A short private dialogue before intimacy, intended to take no more than two minutes. Each partner answers independently; private handover must prevent the other from seeing answers. Any question may be skipped. Answers are shared only with explicit permission.

| Question | Purpose | Example choices |
| --- | --- | --- |
| How are you feeling today? | Emotional state | Relaxed, Playful, Affectionate, Curious, Tired, Unsure |
| What would you like today? | Current needs | Affection, Conversation, Spontaneity, Calm |
| Is there anything you do not want today? | Boundaries | Optional personal response; may be kept private |

After both finish, display a brief shared summary based only on permitted information. Example heading: **Your connection today**. Example suggestions: “Focus on affection and connection”, “Take your time”, “Check in with each other regularly”. These are illustrative, not fixed outputs for every session. Boundaries take precedence; private answers must not be indirectly revealed by recommendations. A private boundary is not permission to proceed: partners must communicate consent directly. No test scores or compatibility percentages.

### 4.3 During — Express how you feel

A low-distraction screen of large, clearly labeled signals, accessible to either partner. No automatic prompts, tasks, timers or scoring.

| Signal (EN) | Meaning (RU) |
| --- | --- |
| I love this | Мне это нравится |
| Keep going | Продолжай |
| Slower | Медленнее |
| Faster | Быстрее |
| Let's change | Давай изменим |
| Talk to me | Поговори со мной |
| I need a moment | Мне нужна пауза |
| STOP | Стоп |

A selected signal appears as large full-screen text with a clear color and icon; tap to return. Example: **I LOVE THIS** on a dark green background. Text must remain understandable without color. Optional voice reads the selected phrase; optional vibration attracts attention. Both are off by default. Keep screen awake and dim it without compromising readability. STOP immediately ends the session, visibly communicates the request to stop, and clears temporary intimate state. Signals are not a substitute for consent or attention to a partner's response. No interaction history or measurement of physical reactions.

### 4.4 After — Reflect and grow together

A short private reflection, intended to take no more than two minutes. Each partner answers independently, can skip questions, choose multiple answers where appropriate, and optionally enter their own response. Share only explicitly permitted answers.

| Question | Example choices |
| --- | --- |
| How do you feel now? | Happy, Connected, Relaxed, Excited, Thoughtful, Uncomfortable |
| What did you enjoy most? | Affection, Communication, Attention, Trust, Playfulness, Feeling understood |
| What would you like next time? | More affection, More communication, More time, More variety, More spontaneity, Something different, Nothing to change |

Shared screen: **Your moment together**, with sections **What brought you closer** and **Something to talk about**, derived only from permitted answers. Encourage constructive conversation without blaming or rating partners. Shared discomfort must not be hidden behind positive recommendations. No forced discussion. **FINISH** clears temporary answers and returns to navigation.

### 4.5 Settings and privacy

| Technical preference | Default |
| --- | --- |
| Voice signals | Off |
| Vibration | Off |
| Keep screen awake during active sessions | On |
| Dim screen | On |

Privacy notice: **Private · Offline · No saved answers**. Only technical preferences persist. Clear temporary answers, custom text and signals on completion, STOP or session exit; avoid logs, analytics and unintended disclosure. Offline voice availability and lifecycle behavior require implementation testing.

### 4.6 Visual design reference

Approved direction: calm, adult, elegant, dark, non-explicit design; large controls, minimal text, smooth transitions. Preliminary palette: background `#101719`, Before `#E5BB79` (warm gold), During `#E6A2BA` (muted pink), After `#5EEAD4` (teal). Main screen has back and settings icons, heart/handshake motif, title and tagline, three large cards with icons (sunrise, heart/pulse, messages) and chevrons. Before and After use a private player indicator, question progress, large answer choices and a shared summary. During uses a two-column signal grid, full-width pause and STOP controls, and full-screen signal feedback. Settings use four simple toggles. Preserve shared typography and EN/RU localization. New hub artwork must match the existing illustrated cards; exact artwork and final palette remain to be implemented.

### 4.7 Migration and implementation plan

The legacy Edging Duel setup (Patch 007) and subsequent developer-created gameplay are superseded by this concept. The previous README's Patch 008 plan is no longer the target. Existing code must be inspected before removal; preserve reusable navigation, theme and privacy infrastructure where appropriate.

1. Record approved concept and review current source.
2. Remove obsolete Edging Duel mechanics and replace the third card and navigation with Intimate Signals.
3. Implement home, settings and independent Before, During and After flows.
4. Create new artwork and complete EN/RU localization.
5. Verify Android build, portrait/landscape, privacy handover, sharing permissions, STOP, session cleanup, offline operation, optional voice/vibration and lifecycle behavior.
6. Mark Intimate Signals active only after verification.
7. Review and refine OnlySex and Secret Desires under the shared product principles.

**Current status:** Concept approved in discussion. No Intimate Signals code changes, artwork changes or build verification are claimed by this README update. The name is approved as a working product name; availability has not been checked.

---

## 5. Silent Sexting (Burn-After-Reading Local Chat) — *Planned / pending concept review*
**No talking allowed. Pass the phone. Messages self-destruct.**  
A private pass-and-play messenger for **2** or **3** participants sitting in the same room under a strict rule of silence.

This earlier concept is retained for reference, not approved for implementation under the revised product principles. Silence must never prevent communication or withdrawal of consent.

### 5.1 Planned Mechanics
* **Rule of Silence:** Spoken words are forbidden; all flirting, dares, and commands happen strictly through the screen.
* **Quick Provocation Chips & Custom Input:** Pick from ready-made bold dares/commands or type a secret desire, then pass the phone.
* **Self-Destructing Messages:** Once the recipient taps to reveal a message, a 5-to-10-second countdown wipes it from memory forever.

---

## 6. Project Structure
### 6.1 Kotlin Multiplatform Source (`shared/src/commonMain/kotlin/com/onlysex/app/`)
* `navigation/AppNavigation.kt` — Central navigation between `HUB`, `OnlySex` party game flow, `DESIRES` flow, and the legacy Edging Duel flow (to be replaced by Intimate Signals).
* `hub/HubScreen.kt` — Main tabletop hub with three illustrated mode cards; third card replacement planned.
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
