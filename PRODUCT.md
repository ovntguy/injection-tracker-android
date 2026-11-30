# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

One person using the app on their own phone. They already know how the app works, so it does not need to be designed for strangers.

Their job is to know when the next shot is due, be reminded of it, record that it happened (or that it was missed), and see where the last one went before choosing the next site.

## Product Purpose

A personal, local-first tracker for one recurring injectable taken every week or every other week. Success means the doses keep to the prescribed frequency and each logged shot has an accurate time and site.

## Positioning

Scheduling counts from what actually happened: the next dose is set from the time of the logged injection (or from when a dose is marked missed), not from the original calendar slot.

## Operating Context

- Setup happens once: medicine name, free-text dosage, frequency, start date and time.
- Recurring use: a day-before reminder and an at-time reminder, then logging the shot with its time and a body site.
- Supporting views: a calendar of done and missed logs plus the next upcoming shot, and settings for reminders and the regimen.
- Reminders are local Android alarms and notifications, restored after reboot. Their text names no medicine or dose, because it can show on a locked phone (owner decision).

## Capabilities and Constraints

Must keep (confirmed by the owner):

- **Dose spacing.** The next dose is never due sooner than one full interval after the last logged shot.
  - After a logged shot: next due = log time + interval.
  - Mark as missed: next due = time it was marked + interval, not the original due time. It is offered only once the shot is due (owner decision).
  - Only the newest log drives the schedule. Adding, editing or deleting an older log never makes a dose due sooner. Changing or deleting the newest log recounts from whatever is then newest (from the start date if none is left), and the new date is shown before it is confirmed.
  - Editing the start date can move the shot day, but only to a slot at least one interval after the last log.
  - Reason: anything sooner would go against the prescribed frequency.
- **On-device only.** No account, server or network. Data is stored on the phone (DataStore and Room).
- **One medication.** Weekly or every other week.

Current behavior:

- The Log screen shows a front-facing body figure zoomed from the lower abdomen to the knees. The abdomen has three bands on each side, picked on that view. Tapping a thigh enlarges it, with 15 spots in 5 rows of outer, middle and inner, laid out by the owner (the left mirrors the right). Spots are not drawn until used (owner decision). The 18 original zones remain defined so that earlier entries still display; the six abdomen ones are the only ones still offered. Their ids and positions are pinned in `app/src/main/assets/silhouette_zones.json`, the thigh spots in `InjectionSite.kt`, all with tests. The owner did not list the zones among the design must-keeps, so changing them is a decision to raise with the owner first.
- A shot cannot be logged at a future time.
- From the Calendar a logged shot can be edited (date, time, site) or deleted, and a miss can be deleted.
- Not present: export, heatmap, back-body map, watch or iOS client, multiple medications.

Technical: Kotlin, Jetpack Compose, Material 3. Package `com.deeeelay.injectiontracker`, minSdk 26, targetSdk 35. Version 1.5 (versionCode 6) as of 2026-11-30.

Open decision: whether Android backup of injection data (`android:allowBackup="true"`, currently on) is wanted. How it fits with "on-device only" has not been decided.

## Brand Commitments

- Name: Injection Tracker.

## Evidence on Hand

- UI copy: `app/src/main/res/values/strings.xml` and `strings_next_shot.xml`.
- Screenshot goldens (Paparazzi): `app/src/test/snapshots/images/`.
- Older screenshots: `docs/boss-proof/`.
- Body figure and launcher icon art: `app/src/main/res/drawable/` (the figure also has `drawable-night/` variants).

## Product Principles

1. The prescribed frequency comes first: no change may make a dose appear due early.
2. Dates, times and sites must reflect what actually happened.
3. Health data stays on the owner's phone.
4. Keep to one person and one medication rather than growing into a general medication manager.

## Accessibility & Inclusion

- Dark mode: the app follows the system light/dark setting. Every design change must work in both.
- No other specific accessibility needs; follow normal Android defaults.
