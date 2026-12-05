---
name: "RouteSync — Urban Motion"
description: "Swiss editorial urban mobility design system for RouteSync institutional transport, pairing Warm Ivory, Graphite, and Electric Lime with Sora and DM Sans."
---

## Overview

RouteSync is a smart institutional transportation platform connecting students, faculty, employees, and drivers through a unified mobile experience. Its **Urban Motion** design language draws from Swiss editorial graphic design, modern architectural minimalism, and contemporary navigation interfaces—confident, calm, and structured rather than generic blue-and-white transit software.

Warm Ivory (`#F5F3EB`) forms the calm daytime canvas, Graphite (`#171A19`) anchors primary typography and high-focus journey panels, and Electric Lime (`#D4F36A`) is reserved strictly for primary calls to action, live tracking indicators, and active navigation states.

## Colors

The palette preserves the exact RouteSync brand colors while pairing every surface with WCAG AA compliant foreground tones. Electric Lime is used selectively—never flood every button or card with lime. Coral (`#E76B58`) is reserved exclusively for emergency actions, errors, and warnings.

```yaml
colors:
  graphite: "#171A19"
  electric-lime: "#D4F36A"
  warm-ivory: "#F5F3EB"
  pure-white: "#FFFFFF"
  muted-sage: "#777F78"
  light-sage: "#E7EAE2"
  coral: "#E76B58"
  border-grey: "#E4E5DE"
  primary: "#171A19"
  on-primary: "#FFFFFF"
  accent: "#D4F36A"
  on-accent: "#171A19"
  surface: "#F5F3EB"
  on-surface: "#171A19"
  surface-card: "#FFFFFF"
  on-surface-card: "#171A19"
  surface-muted: "#E7EAE2"
  on-surface-muted: "#444746"
  surface-dark-elevated: "#2E3130"
  on-surface-dark-elevated: "#F5F3EB"
  outline: "#E4E5DE"
  on-coral: "#171A19"
  coral-text: "#A53A2C"
  coral-soft: "#FFEDEA"
  lime-soft: "#FAFFE4"
```

## Typography

A disciplined two-font system pairs **Sora** for architectural headings, ETA displays, and editorial numbers with **DM Sans** for body copy, form controls, navigation labels, and notifications. All arrival times, ETAs, trip durations, and counts use `tabular-nums`.

```yaml
typography:
  display-xl:
    fontFamily: "Sora"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 52px
    letterSpacing: -1.4px
  display-xl-mobile:
    fontFamily: "Sora"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: -0.8px
  display-lg:
    fontFamily: "Sora"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -1px
  display-lg-mobile:
    fontFamily: "Sora"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 32px
    letterSpacing: -0.6px
  headline-lg:
    fontFamily: "Sora"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: -0.5px
  headline-md:
    fontFamily: "Sora"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: -0.3px
  headline-sm:
    fontFamily: "Sora"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: -0.2px
  title-md:
    fontFamily: "DM Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "DM Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "DM Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "DM Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0px
  label-lg:
    fontFamily: "DM Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "DM Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "DM Sans"
    fontSize: 11px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.4px
```

## Layout & Spacing

Mobile-first fluid layout (`390px` standard viewport) with `20px` horizontal page margins and a strict `4px`/`8px` spacing rhythm. Generous vertical breathing room separates the primary Graphite journey panel from secondary cards.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
  page-margin: 20px
```

## Elevation & Depth

RouteSync relies on **tonal contrast and crisp 1px borders (`#E4E5DE`)** rather than heavy drop shadows. Dark Graphite panels (`#171A19`) sit directly on Warm Ivory (`#F5F3EB`) to create immediate focal hierarchy without floating clutter. Interactive map sheets use a subtle upward border and light ambient shadow only where a sheet overlays live map geometry.

## Shapes

Controlled architectural radii: `10px–12px` for buttons and form inputs, `14px–16px` for cards and dark journey panels, and `9999px` for status pills and avatars. Avoid overly bubbly or pill-shaped cards.

```yaml
rounded:
  sm: 8px
  DEFAULT: 10px
  md: 12px
  lg: 16px
  xl: 18px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are crisp and mechanical, reflecting live transit precision. State changes resolve in `120ms`, while bottom sheets and route panels decelerate smoothly over `240ms`. Only `transform`, `opacity`, and color properties animate.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Direct, calm, and operational—never chatty or filled with marketing buzzwords.
- **Capitalisation:** Sentence case for headings, labels, and notifications; concise verb phrases for buttons (`Start Trip`, `Mark Present`, `Track Bus`).
- **Terminology:** Always distinguish passenger-reported *Attendance* (`Present` / `Absent`) from driver-verified *Boarding* (`Boarded` / `Not Boarded`).
- **Numbers & Time:** Use 12-hour clock with leading zero (`08:45 AM`, `08:53 AM`) and `tabular-nums` for all ETAs, distances, and counts.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
