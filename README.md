# MedMinder

A medication reminder app for Android, built with Kotlin and Jetpack Compose.

**Problem:** missed or doubled doses are common, especially for people on several medicines and for the carers who help them. MedMinder gives one clear daily view of what to take, tracks stock, and warns when a refill is due.

**Target audience:** adults managing regular medication, older adults, and family carers.

## Features built so far
- Today screen: daily doses in time order with one-tap Taken / Skip and a progress summary
- Medications screen: list, add (with input validation), delete with confirmation
- Low-stock warning when pills remaining drops to the refill threshold
- History screen: taken / skipped / missed counts and adherence percentage
- Material 3 theme with light and dark mode, bottom navigation
- Status shown with an icon and a word, not colour alone (accessibility)

## Architecture
MVVM. Screens -> MedViewModel -> MedicationRepository (interface).
The repository is currently an in-memory implementation with sample data, so the whole UI could be built and tested first. Swapping in Firebase means writing one new class and changing one line in MedViewModel.

## Next steps
1. Cloud Firestore database and Firebase Authentication
2. Dose reminders (AlarmManager and notifications)
3. Weekly history chart and refill alerts
4. Carer view

## Tech stack
Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel and StateFlow, Cloud Firestore (planned)
