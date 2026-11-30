---
name: Injection Tracker
description: A warm, flat Material 3 tracker organized around when the next shot is due.
colors:
  action-violet: "#6750A4"
  on-action-violet: "#FFFFFF"
  violet-wash: "#EADDFF"
  on-violet-wash: "#21005D"
  lilac-indicator: "#E8DEF8"
  on-lilac-indicator: "#1D192B"
  paper: "#FEF7FF"
  ink: "#1D1B20"
  ink-soft: "#49454F"
  card-tint: "#F7F2FA"
  nav-tint: "#F3EDF7"
  outline: "#79747E"
  outline-faint: "#CAC4D0"
  alert-red: "#B3261E"
  alert-wash: "#F9DEDC"
  on-alert-wash: "#410E0B"
  inverse-surface: "#322F35"
  inverse-ink: "#F5EFF7"
  dark-action-violet: "#D0BCFF"
  dark-on-action-violet: "#381E72"
  dark-violet-wash: "#4F378B"
  dark-on-violet-wash: "#EADDFF"
  dark-lilac-indicator: "#4A4458"
  dark-on-lilac-indicator: "#E8DEF8"
  dark-paper: "#141218"
  dark-ink: "#E6E0E9"
  dark-ink-soft: "#CAC4D0"
  dark-card-tint: "#1D1B20"
  dark-nav-tint: "#211F26"
  dark-outline: "#938F99"
  dark-outline-faint: "#49454F"
  dark-alert-red: "#F2B8B5"
  dark-alert-wash: "#8C1D18"
  dark-on-alert-wash: "#F9DEDC"
  dark-inverse-surface: "#E6E0E9"
  dark-inverse-ink: "#322F35"
  figure-line: "#79747E"
typography:
  headline:
    fontFamily: "Roboto, sans-serif"
    fontSize: "28px"
    fontWeight: 600
    lineHeight: "36px"
  title-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "22px"
    fontWeight: 600
    lineHeight: "28px"
  title-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16px"
    fontWeight: 500
    lineHeight: "24px"
    letterSpacing: "0.15px"
  title-small:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14px"
    fontWeight: 500
    lineHeight: "20px"
    letterSpacing: "0.1px"
  body-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16px"
    fontWeight: 400
    lineHeight: "24px"
  body-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: "20px"
  body-small:
    fontFamily: "Roboto, sans-serif"
    fontSize: "12px"
    fontWeight: 400
    lineHeight: "16px"
    letterSpacing: "0.4px"
  label-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14px"
    fontWeight: 500
    lineHeight: "20px"
  label-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "12px"
    fontWeight: 500
    lineHeight: "16px"
    letterSpacing: "0.5px"
rounded:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "28px"
  full: "9999px"
spacing:
  xxs: "4px"
  xs: "8px"
  sm: "12px"
  md: "16px"
  card: "20px"
  lg: "24px"
components:
  button-primary:
    backgroundColor: "{colors.action-violet}"
    textColor: "{colors.on-action-violet}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "8px 24px"
    height: "40px"
  button-outlined:
    textColor: "{colors.action-violet}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "8px 24px"
    height: "40px"
  button-text:
    textColor: "{colors.action-violet}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "8px 12px"
    height: "40px"
  card-next-shot:
    backgroundColor: "{colors.card-tint}"
    textColor: "{colors.ink}"
    rounded: "{rounded.md}"
    padding: "20px"
  card-notifications-off:
    backgroundColor: "{colors.alert-wash}"
    textColor: "{colors.on-alert-wash}"
    rounded: "{rounded.md}"
    padding: "16px"
  field-outlined:
    textColor: "{colors.ink}"
    typography: "{typography.body-large}"
    rounded: "{rounded.xs}"
    height: "56px"
  nav-indicator:
    backgroundColor: "{colors.lilac-indicator}"
    textColor: "{colors.on-lilac-indicator}"
    rounded: "{rounded.full}"
    width: "64px"
    height: "32px"
  calendar-day-selected:
    backgroundColor: "{colors.violet-wash}"
    textColor: "{colors.on-violet-wash}"
    rounded: "{rounded.full}"
    size: "40px"
  zone-selected:
    backgroundColor: "{colors.action-violet}"
    textColor: "{colors.on-action-violet}"
    rounded: "{rounded.full}"
    size: "20px"
  snackbar:
    backgroundColor: "{colors.inverse-surface}"
    textColor: "{colors.inverse-ink}"
    typography: "{typography.body-medium}"
    rounded: "{rounded.xs}"
---

# Design System: Injection Tracker

## Overview

**Creative North Star: "The Dose Clock"**

Everything is organized around when the next shot is due. The due date, how far away it is and whether it is overdue should be the easiest things to find. Site history, the calendar and settings support that one question.

The voice is warm and supportive, and still simple. The app is native Material 3 with stock Android controls, generous space and easy tap targets. Depth is flat: soft tints and spacing separate things. It follows the system light or dark setting, and dynamic (wallpaper) color is off.

On Home the due date and time is the largest text, and how far away it is sits one step above supporting text. Most copy is short and factual; make it warmer when an area is next changed, without changing what it says about dosing.

**Key Characteristics:**
- The next shot leads; everything else supports it.
- Stock Material 3 controls, themed from one violet seed.
- Flat surfaces, soft tints, roomy spacing.
- Light and dark are equal; both ship.
- No gamification, no alarm styling.

## Colors

One violet family on quiet violet-tinted neutrals, with red held back for things that need attention. Values are the Material 3 baseline scheme from seed #6750A4, with one override: the card tint. In the frontmatter, unprefixed names are light mode and `dark-` names are their dark mode partners.

### Primary
- **Action Violet** (`action-violet` / `dark-action-violet`): what can be tapped or is selected: filled, outlined and text buttons, switches, settings section labels, today's calendar outline, and the done, upcoming and selected-site markers.
- **Violet Wash** (`violet-wash`): the selected calendar day.

### Secondary
- **Lilac Indicator** (`lilac-indicator`): the pill behind the selected bottom navigation item.

### Neutral
- **Paper** (`paper`): the screen background.
- **Ink** (`ink`): primary text.
- **Soft Ink** (`ink-soft`): supporting text, the next-shot card label, side labels and the last-used site dot on Home and Log.
- **Card Tint** (`card-tint`): the Next shot card. This is the one override of the baseline.
- **Nav Tint** (`nav-tint`): the bottom navigation bar.
- **Outline** (`outline`, `outline-faint`): outlined controls; the faint step is the divider above the Log screen's bottom bar.
- **Figure Line** (`figure-line`): the body outline, the same gray in both modes, with a 6% fill of the same color.

### Alert
- **Alert Red** (`alert-red`): the overdue line on the Next shot card, the Missed calendar marker, form errors and the future-time error.
- **Alert Wash** (`alert-wash`): the notifications-off card on Home.

### Named Rules
**The Held-Back Red Rule.** Red means overdue, missed, an error, or reminders that cannot fire. Nothing else is red.

**The Roles Only Rule.** Screens take color from Material color roles. Raw color values live in the theme and the drawables, so light and dark both resolve.

## Typography

**Display Font:** none
**Body Font:** the Android system sans (Roboto on stock Android)

**Character:** The platform face on the Material type scale, with the headline and large title set semibold. Sizes are in sp so they follow the phone's font size setting; the frontmatter lists the same numbers in px.

### Hierarchy
- **Headline** (600, 28sp / 36sp): the next shot due date and time on Home.
- **Title large** (600, 22sp / 28sp): the medicine name on Home, the calendar month, the Settings title, sheet titles.
- **Title medium** (500, 16sp / 24sp): how far away the next shot is, the last-site name, the Log prompt and zone readout.
- **Title small** (500, 14sp / 20sp): the Next shot label, the Last site heading and the calendar day heading.
- **Body large** (400, 16sp / 24sp): the dose line and list row headlines.
- **Body medium** (400, 14sp / 20sp): supporting lines, empty states.
- **Body small** (400, 12sp / 16sp): inline form errors and the Log screen's "Last time" line.
- **Label large** (500, 14sp / 20sp): buttons, weekday letters, settings section labels.
- **Label medium** (500, 12sp / 16sp): the calendar legend.

The figure's R and L labels are the one exception to the scale: bold 14sp, drawn in code.

### Named Rules
**The Type Role Rule.** Text takes a Material type role. Do not set sizes screen by screen.

## Layout

Single-column phone screens, edge to edge with system insets. Home, Setup, Edit regimen and Log use 24dp side padding. Calendar uses 16dp. Settings uses full-width list rows with 16dp side insets. The usual gap between blocks is 16dp, and 8dp or 4dp groups related lines. The Next shot card has 20dp inside padding.

Three destinations sit in a bottom navigation bar: Home, Calendar and Settings. Setup, Log injection and Edit regimen are full screens.

Home gives the body figure whatever height is left, between 88dp and 336dp, with the figure and the last-site text side by side in equal halves. Under 160dp the R and L labels hide and the last-site dot shrinks to 8dp. Home scrolls only when less than 88dp remains. On Log the figure is zoomed from the lower abdomen to just above the knees and fills the available space, and the zone readout and Save button stay pinned at the bottom.

The calendar is a Sunday-first seven-column grid with 40dp day circles in 52dp-tall cells. Layouts are checked on Pixel 5 and 360 by 640dp snapshots. There is no tablet layout.

## Elevation & Depth

Flat with tints. The app adds no shadows of its own. Separation comes from spacing and tonal color: the card tint, the navigation tint and the washes. Bottom sheets, menus, dialogs and snackbars keep their standard Material elevation. The one drawn depth cue is a 1dp faint divider above the Log screen's bottom bar, shown only while content scrolls under it.

### Named Rules
**The No Added Shadow Rule.** Do not add shadows to cards or buttons. Use tint and space.

## Shapes

Material 3 default shapes. Buttons, the navigation indicator, day circles and zone markers are fully round. Cards use 12dp corners, outlined fields and snackbars 4dp, and sheets and dialogs 28dp.

Calendar status never relies on color alone: Done is a filled circle, Missed is a diamond and Upcoming is a hollow ring, in the grid, the legend and the day rows.

## Components

Familiar and roomy: stock Android controls with generous space and easy tap targets.

### Buttons
- **Shape:** full pill, 40dp tall, full width on Home and the forms.
- **Primary:** filled Action Violet. Log injection, Save log, Save and continue, Save changes, Mark missed.
- **Outlined:** Mark as missed on Home, shown only once the shot is due.
- **Text:** Edit regimen, Cancel, Enable, Turn on.
- **States:** Material state layers. Save log stays disabled until a zone is picked and while the chosen time is in the future.

### Cards / Containers
- **Next shot card:** Card Tint, 12dp corners, 20dp padding, three lines 8dp apart: label, due date and time, relative time. The year shows only when it is not the current year, and a long date wraps only after the dot. Only the relative line turns red when overdue.
- **Notifications-off card:** directly under the next-shot card. Alert Wash, 16dp side padding, a sentence and a Turn on button.

### Inputs / Fields
- **Style:** outlined, 4dp corners, floating label. Frequency is a read-only exposed dropdown. Date and time are side-by-side fields that open the Material date and time pickers; the time picker follows the phone's 12 or 24 hour setting.
- **Error:** the red outline with "Required" below the field. A future log time shows a red line under the date and time fields.

### Navigation
- Bottom navigation bar with filled icons and always-visible labels. The selected item has the Lilac Indicator pill and an Ink label; the others use Soft Ink.
- Settings uses a small top app bar with no back button. Log and Edit regimen have a back arrow.

### Lists and switches
- Settings rows are Material list items with trailing switches or a chevron. Switches show off and disabled while notifications are blocked.

### Feedback
- Snackbars confirm "Regimen updated" and "Marked missed". Mark as missed asks first, in a bottom sheet that shows the new next-shot date; "Marked missed" appears only after the save succeeds, and a failure says so. Deleting an entry, or an edit that moves the next shot, asks first in the same kind of sheet and shows the date change.
- A failed save shows a long snackbar on the form, kept above the keyboard.

### Body Figure
- A front-facing outline. Log shows it zoomed, without the arms. The six abdomen zones are picked on that overview; tapping a thigh replaces it with that thigh enlarged, with its name, a Full view button and 15 spots, and hides the date and time fields. System back returns to the overview. Spot centers are at least 48dp apart in either view; short screens scroll instead of shrinking. Zones are not drawn until used, so no rings clutter the figure: the last-used zone is a 10dp solid dot, a tap within 52dp selects the nearest zone, and the selection is a 20dp violet disc with a check and a surface-colored halo. Home shows the whole body and only the last site, as the same plain 10dp dot Log uses. The upper-arm zones and the old three-band thigh zones are no longer offered, but entries saved with them still display.
- Night drawables exist alongside the day ones with the same line color. R is the screen's left side and L is its right.

### Calendar Day
- Selected: Violet Wash circle. Today: 1dp Action Violet outline with a bold violet number. Status shapes sit inside the circle, under the number, so each belongs clearly to its day. Each day speaks its full date and status to screen readers. In the day list, a logged shot has an edit icon and a miss a delete icon.

## Do's and Don'ts

### Do:
- **Do** keep the next shot the easiest thing to find on any screen that shows it.
- **Do** write warm, simple copy that says what happens next.
- **Do** use stock Material 3 components with touch targets of at least 48dp.
- **Do** check every visual change in both light and dark.
- **Do** pair status color with a shape or words.
- **Do** separate content with spacing and tint.

### Don't:
- **Don't** add streaks, badges, confetti or scores.
- **Don't** use alarming styling: no heavy red or urgent warnings beyond overdue and errors.
- **Don't** add shadows to cards or buttons.
- **Don't** put raw color values in screen code.
- **Don't** change zone positions or left and right naming without asking first.
