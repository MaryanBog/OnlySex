# OnlySex

A private, 100% offline intimate game and communication hub ("The Table") for consenting adults, built with **Kotlin Multiplatform** and **Compose Multiplatform**. Zero tracking, no ads, no accounts, and no network permissions.

* **Google Play:** https://play.google.com/store/apps/details?id=com.onlysex.app

---

## 1. Product Vision, Architecture & Design Rules

OnlySex helps adults overcome embarrassment and fear of rejection, communicate their wishes and feelings, and build mutual understanding. The phone is a facilitator, not the center of intimacy.

| Experience | Purpose | Core question | Status |
| --- | --- | --- | --- |
| OnlySex | Variety and discovery | What could we try together? | Implemented / active |
| Secret Desires | Private matching of wishes | What do we both want? | Implemented / active |
| Intimate Signals | Communication and feedback | How can we understand each other better? | Implemented / active |

### 1.1 Shared principles

* Privacy: never disclose unilateral wishes or private answers without permission.
* Mutuality: suggestions are invitations, not obligations; consent is ongoing and can be withdrawn at any time.
* Simplicity: minimal setup, clear controls, minimal phone interaction.
* Voluntary participation: any participant may decline, pause or stop without pressure or penalty. Legacy PASS alternatives must remain voluntary.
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

### 2.1 Implemented features
* **Three Game Modes:** Solo, 2 Players, and 3 Players.
* **5 Progressive Intensity Levels:** Smoothly escalate from sensual warm-up (Level 1) to maximum intensity (Level 5), adjustable between turns.
* **Shake-to-Reveal Gameplay:** Shake the phone to reveal a timed challenge from **600 tasks**.
* **Temporary Animal Totems & Accessories:** Players pick temporary animal totems, gender preferences, and available toys/accessories for anonymous role matching without real names.
* **PASS / Penalty & Instant STOP:** Voluntary alternative challenges (80 penalties) when skipping turns in multiplayer, instant skip in Solo mode, and a one-tap **STOP** button that immediately ends the session and wipes all temporary state.

### 2.2 Current content and quality

* 600 bilingual tasks, 80 penalties, 8 totems, 10 toys/accessories and 24 categories.
* The module has received a visual redesign and adaptive layout improvements. Random discovery remains its unique purpose.
* PASS alternatives must remain optional; declining an activity never creates an obligation.
* Technical content validation and partial RU/EN language corrections were completed through Patch 050. Full literary review was stopped by project decision and is not claimed complete.

---

## 3. Secret Desires (Blind Fantasy Matcher) — *Active*
**No awkward talks. Swipe privately. Reveal only mutual matches.**  
A pass-and-play card-swiping game for **2** or **3** participants on a single device, styled with a lilac-accented interface, aligned with the shared visual system.

### 3.1 Implemented features
* **2-Step Onboarding:**
  1. **Players Setup:** Choose **2** or **3** participants and tap cards to set each partner's gender (*Man*, *Woman*, *Non-binary*) with distinct color-coding.
  2. **Deck Vibes (2×3 Bento Grid):** Toggle any combination of **6 categories** (**60 bilingual cards** total, 10 per category): *Romance & Massage*, *Oral & Teasing*, *Domination & Control*, *Bondage & Toys*, *Bold & Anal Play*, and *Roleplay & Dirty Talk*.
* **Fast 15-Card Rounds:** Each round randomly selects **15 cards** from the chosen categories (`shuffled().take(15)`).
* **Pass-and-Play Privacy:** A privacy lock screen (*"Pass the phone"*) separates each player's turn so nobody sees another player's swipes. Players swipe **Yes (♥)**, **Maybe (★)**, or **No (✕)**.
* **Tonight's Pick Ending:** Rejected cards are discarded permanently. At the end, the app highlights **one top mutual match** for tonight with a reroll button (*"Pick another match"*) and an optional full list view of all overlapping matches.

---

### 3.2 Current design and privacy

The welcome, player setup, categories, handover and results screens have been redesigned. The voting screen and swipe mechanics were preserved. Results must reveal only mutual matches, not individual votes or unilateral wishes. Matching is not consent to act. Partial language corrections have been applied; a full card-by-card literary review is not claimed.

---

## 4. Intimate Signals — *Active*

**Connect. Communicate. Understand.**

Has replaced Edging Duel as the third hub card. A private communication assistant for two adult partners using one device. It helps partners express needs, boundaries, feelings and feedback before, during and after intimacy. Its long-term purpose is to make direct communication easier, so the device becomes less necessary over time.

### 4.1 Scope and navigation

* Hub → Intimate Signals home → Before / During / After, each independently accessible. Settings and back navigation on the home screen.
* No competition, scores, winners, penalties, levels, rounds, tactical decks, random events, digital challenges, mini-games or endurance timers.
* No accounts, networking, intimate answer history, action history, compatibility ratings or psychological diagnosis.
* Both partners can stop at any time. A shared result never constitutes consent.

### 4.2 Before — Understand each other's needs

Implemented private sequential questionnaires for two partners, with a device handover and a joint practical plan based on their answers. The result presents shared recommendations rather than individual responses. The aim is to help partners discuss current needs and boundaries, not to score compatibility or infer consent. Private answers must not be indirectly disclosed.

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

A selected signal appears as large full-screen text with a clear color and icon; tap to return. Example: **I LOVE THIS** on a dark green background. Text must remain understandable without color. Optional voice reads the selected phrase; optional vibration attracts attention. Both are enabled by default for new settings; existing saved preferences are retained. Keep screen awake and dim it without compromising readability. STOP immediately ends the session, visibly communicates the request to stop, and clears temporary intimate state. Signals are not a substitute for consent or attention to a partner's response. No interaction history or measurement of physical reactions.

### 4.4 After — Reflect and grow together

Implemented private reflection questionnaires and shared practical recommendations for future experiences. The revised result separates reflection from next-time advice, without showing individual responses or rating partners. FINISH returns to navigation and ends the temporary reflection session. Discussion remains voluntary.

### 4.5 Settings and privacy

| Technical preference | Default |
| --- | --- |
| Voice signals | On |
| Vibration | On |
| Keep screen awake during active sessions | On |
| Dim screen | On |

Privacy notice: **Private · Offline · No saved answers**. Only technical preferences persist. Clear temporary answers, custom text and signals on completion, STOP or session exit; avoid logs, analytics and unintended disclosure. Android uses 16 bundled offline voice recordings (eight per language), played locally without system text-to-speech. Device playback and lifecycle behavior should be rechecked before release.

### 4.6 Implemented visual direction

Dark, calm interface with warm gold (Before), muted pink (During) and teal (After), shared typography, localized controls and adaptive layouts. The During screen uses six equally sized main signal cards plus pause and STOP controls, with large signal feedback. Voice and vibration can be configured independently.

### 4.7 Implementation and verification status

Intimate Signals replaced the legacy Edging Duel concept. Patches 009–040 introduced the three flows, settings, localization, adaptive layouts, regression tests, practical shared recommendations and embedded Android voice. Patches 041–050 addressed language and content quality across the application.

The last reported successful regression run after Patch 039 included 50 host tests and 3 Android instrumentation tests. A fresh full regression run after Patch 050 and on-device verification of embedded voice are not documented here. The module is implemented; this is not a claim that every release check has passed.

---

## 5. Future Experiences — Product Backlog

All concepts below are proposals, not implemented features or approved development commitments. Working names may change. Each must remain offline, private, voluntary and distinct from the three existing modules. New modules should support EN/RU, accessible controls, adaptive layouts and temporary session data only.

| Experience | Purpose | Suggested scope | Status |
| --- | --- | --- | --- |
| Intimate Quiz | Learn how well partners know each other | 2 players | Proposed |
| Secret Roles | Shared improvisation with private roles | 2 players initially | Proposed |
| Intimate Journey | A guided romantic evening | 2 players initially | Proposed |
| Between Us | Meaningful conversation | 2 players initially | Proposed |
| Five Senses | Explore sensory preferences | 2 players initially | Proposed |
| Intimate Guide | Educational reference | Individual or shared use | Proposed |
| Silent Sexting | Temporary local messages | 2–3 players | Earlier concept; review required |

### 5.1 Intimate Quiz

**Core question:** How well do we know each other?

One partner privately answers a question; the other predicts the answer. Reveal only answers explicitly agreed for sharing, then switch roles. A final summary may show agreement on shared answers and optional conversation topics. Any score measures quiz answers only, not relationship quality. Unlike Secret Desires, the mechanic is prediction rather than mutual wish matching.

### 5.2 Secret Roles

**Core question:** How can we enjoy improvising together?

Partners choose mutually acceptable themes and receive separate fictional roles and optional private objectives. They improvise together and may reveal their roles at the end. Hidden objectives never override agreed boundaries or require deception about consent. Skip and stop are always available. The distinct mechanic is role-based improvisation rather than random tasks.

### 5.3 Intimate Journey

**Core question:** How can we plan a shared evening?

Choose duration, mood and mutually acceptable boundaries. Build a sequence of optional stages such as conversation, relaxation, shared activities and reflection. Optional timers help pace the evening; stages can be skipped or ended. Unlike OnlySex, this is a structured sequence rather than independent random challenges.

### 5.4 Between Us

**Core question:** What would we like to talk about?

Take turns choosing or drawing conversation prompts about trust, romance, preferences, expectations and boundaries. No mandatory answers, matching algorithm or scores. The conversation itself is the experience, distinct from Secret Desires and Intimate Signals.

### 5.5 Five Senses

**Core question:** Which sensory experiences do we enjoy?

Explore sight, sound, smell, taste and touch through optional safe exercises, guessing and feedback. Allow participants to exclude senses, materials or activities and account for allergies and sensitivities. The distinctive mechanic is sensory discovery rather than escalating intensity.

### 5.6 Intimate Guide

**Core question:** Where can we find reliable information privately?

An offline educational reference covering sexual health, consent, communication, hygiene and safety. Organize articles by topic, with search and clear source references. Content requires evidence-based editorial review, dated sources and a maintenance process. It is not a diagnostic or medical advice service.

### 5.7 Silent Sexting — earlier concept, pending review

A pass-and-play local messenger for 2–3 adults in the same room. Optional quiet play, predefined neutral prompts and custom messages, private handover and automatic message removal after a proposed 5–10-second display period. Speaking, declining or stopping must always remain possible. No message history or network. Privacy and deletion behavior require verification; do not promise forensic erasure. The original strict-silence rule is not approved.

### 5.8 Suggested development priorities

Intimate Quiz is a suggested first candidate because it adds a distinct mechanic with relatively low implementation complexity. Secret Roles and Intimate Journey are potential subsequent candidates; Between Us and Five Senses can be evaluated independently. Intimate Guide requires a separate editorial process. Silent Sexting remains subject to concept review. No implementation order is approved yet.

---

## 6. Project Structure
### 6.1 Kotlin Multiplatform Source (`shared/src/commonMain/kotlin/com/onlysex/app/`)
* `navigation/AppNavigation.kt` — Central navigation between `HUB`, `OnlySex` party game flow, `DESIRES` flow, and the Intimate Signals flow.
* `hub/HubScreen.kt` — Main tabletop hub with three illustrated mode cards; including Intimate Signals.
* `games/secretdesires/ui/DesiresScreen.kt` — Complete flow for *Secret Desires* (Welcome, Players, Categories, Pass Device, Swipe Deck, Results).
* `games/onlysex/ui/welcome/`, `game/`, `players/`, `totems/`, `toys/`, `intensity/`, `penalty/`, `summary/` — *OnlySex* party game screens.
* `games/secretdesires/model/DesireCard.kt` — 60 bilingual desire cards across 6 categories.
* `games/intimatesignals/` — Home, Before, During, After, session state, advice, settings and shared result components.
* `core/theme/OnlySexTheme.kt` — Dark color scheme and custom typography.

### 6.2 Resources & Database
* `shared/src/commonMain/composeResources/drawable/` — Optimized `.webp` card artworks (`card_onlysex.webp`, `card_secret_desires.webp`, and the third-card asset, currently named `card_edging_duel.webp`).
* `shared/src/commonMain/composeResources/font/` — Bundled `.ttf` fonts (`app_regular.ttf`, `app_semibold.ttf`, `app_bold.ttf`).
* `shared/src/commonMain/composeResources/values/` & `values-ru/` — Full UI localization (`strings.xml`).
* `shared/src/commonMain/composeResources/files/content.json` — Compiled database for the *OnlySex* party game.
* `database/` — Source CSV tables (`tasks.csv`, `penalties.csv`, `totems.csv`, `toys.csv`, `categories.csv`) and `build_db.py`.

* `shared/src/androidMain/res/raw/` — Bundled EN/RU signal voice recordings.
* `tools/validate_content.py` — Content validation updated for the 600-task / 80-penalty database and Solo mode.

---

## 7. Current development checkpoint

Documentation baseline: 23 December 2026, through Patch 050. Three modules are implemented. Future concepts are a backlog, not part of the current release. The latest language review was deliberately stopped; do not treat it as a completed literary audit. Before a new release, run the full regression suite and verify device behavior, privacy, STOP, orientation and offline voice. Remote GitHub state and current Google Play release contents have not been independently checked for this update.
