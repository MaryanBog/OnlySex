OnlySex

No questions. No truth. Only action.
A private, 100% offline intimate party game for consenting adults (Solo, 2 Players, and 3 Players), built with Kotlin Multiplatform and Compose Multiplatform.

Key Features

• Three Game Modes: Play Solo, as a couple (2 Players), or as a trio (3 Players) on a single device.
• 5 Progressive Intensity Levels: Smoothly escalate from sensual warm-up (Level 1) to maximum intensity (Level 5), with the ability to adjust the level between turns.
• Shake-to-Reveal Gameplay: Shake the phone to randomly select the active player and reveal a timed challenge.
• Temporary Animal Totems: Players choose temporary animal totems and gender preferences for role matching—no real names or accounts required.
• PASS / Penalty & Instant STOP: Voluntary alternative challenges when skipping a turn in multiplayer modes, instant skip in Solo mode, and a one-tap STOP button that immediately ends the session and clears all temporary state.
• Zero Tracking & No Ads: Completely free, ad-free, and works entirely offline with zero network permissions or session history.

Project Structure

• app/ — Kotlin Multiplatform & Compose Multiplatform source code (shared, androidApp, iosApp).
• database/ — CSV content database and build scripts:
	• tasks.csv — 600 challenges across 5 intensity levels and 3 player modes.
	• penalties.csv — 80 voluntary penalty challenges for 2-player and 3-player modes.
	• totems.csv, toys.csv, categories.csv — Reference tables for totems, accessories, and categories.
	• build_db.py — Validates CSV data and compiles app/shared/src/commonMain/composeResources/files/content.json.

Build & Testing


1. Rebuild Content Database

Run the Python build script after modifying any CSV file in database/:
bash
python database/build_db.py
Используйте код с осторожностью.

2. Run Simulation Tests

Verify all modes, intensity levels, gender combinations, and localized strings:
bash
cd app && ./gradlew :shared:testAndroidHostTest
Используйте код с осторожностью.

3. Build Android Release Bundle (.aab)

bash
cd app && ./gradlew :androidApp:bundleRelease
Используйте код с осторожностью.