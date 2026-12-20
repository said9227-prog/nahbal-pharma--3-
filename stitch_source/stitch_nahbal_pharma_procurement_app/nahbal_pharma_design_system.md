---
name: "NAHBAL PHARMA Design System"
description: "Arabic-first RTL pharmaceutical enterprise procurement and tender management design system in refined teal/emerald and clinical neutrals."
---

## Overview

NAHBAL PHARMA (نهبل فارما) is an enterprise-grade, Arabic-first RTL Android application for medical product catalog management, supplier directories, international tenders, supplier price comparison, and database-aware AI queries. The visual language balances clinical precision with calm authority: deep teal/emerald hero headers establish brand trust and hierarchy, while clean cool-gray and white surfaces keep dense pharmaceutical data (scientific names, strengths, shelf-life months, tender deadlines, and currency figures) effortlessly scannable on compact 720×1504 px Android phones. Light mode is primary, paired with a deliberate deep-navy dark mode.

## Colors

The palette preserves NAHBAL PHARMA's Material 3 emerald and navy identity while enforcing WCAG AA contrast across light and dark surfaces.

- **Emerald & Dark Emerald:** Anchor brand headers, primary actions, active navigation states, and key pharmaceutical badges.
- **Light Emerald:** Highlights positive deltas, active statuses, and dark-mode primary accents.
- **Clinical Neutrals:** `#F8FAFC` cool-gray canvas with `#FFFFFF` elevated cards in light mode; `#090D16` deep slate canvas with `#131D31` cards in dark mode.
- **Semantic Status:** `#10B981` (Success), `#F59E0B` (Warning), and `#EF4444` (Error) are reserved strictly for status indicators, tender states, and validation feedback.

```yaml
colors:
  emerald: "#0A7E55"
  light-emerald: "#34D399"
  dark-emerald: "#064E3B"
  navy: "#0F172A"
  success: "#10B981"
  warning: "#F59E0B"
  light:
    primary: "#006341"
    on-primary: "#FFFFFF"
    primary-container: "#0A7E55"
    on-primary-container: "#C6FFDE"
    secondary: "#2B6954"
    on-secondary: "#FFFFFF"
    secondary-container: "#D9F5EA"
    on-secondary-container: "#064E3B"
    tertiary: "#006344"
    on-tertiary: "#FFFFFF"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F8FAFC"
    on-background: "#0F172A"
    surface: "#F8FAFC"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F1F5F9"
    surface-container: "#E2E8F0"
    surface-container-high: "#CBD5E1"
    on-surface: "#0F172A"
    on-surface-variant: "#475569"
    outline: "#64748B"
    outline-variant: "#CBD5E1"
  dark:
    primary: "#34D399"
    on-primary: "#003823"
    primary-container: "#0A7E55"
    on-primary-container: "#C6FFDE"
    secondary: "#95D3BA"
    on-secondary: "#003829"
    secondary-container: "#064E3B"
    on-secondary-container: "#C6FFDE"
    tertiary: "#45DFA4"
    on-tertiary: "#003825"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#090D16"
    on-background: "#F1F5F9"
    surface: "#090D16"
    surface-container-lowest: "#060911"
    surface-container-low: "#131D31"
    surface-container: "#1A263E"
    surface-container-high: "#24324E"
    on-surface: "#F1F5F9"
    on-surface-variant: "#94A3B8"
    outline: "#64748B"
    outline-variant: "#24324E"
```

## Typography

Arabic-first RTL typography pairs **Cairo** for crisp geometric Arabic/Latin headlines and KPI figures with **IBM Plex Sans Arabic** for highly legible body copy, form labels, and bilingual medical nomenclature. **Fragment Mono** renders registration numbers, API URLs, model IDs, and technical codes in LTR order. All numerical metrics, prices, quantities, and dates use `tabular-nums`.

```yaml
typography:
  display-md:
    fontFamily: "Cairo"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.25px
  display-md-mobile:
    fontFamily: "Cairo"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: 0px
  headline-lg:
    fontFamily: "Cairo"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 32px
    letterSpacing: 0px
  headline-md:
    fontFamily: "Cairo"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Cairo"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: 0px
  title-md:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 21px
    letterSpacing: 0px
  body-sm:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 18px
    letterSpacing: 0px
  label-lg:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0px
  label-sm:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0px
  mono-sm:
    fontFamily: "Fragment Mono"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 18px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile-first single-column **Fluid Grid** targeting compact Android phones (390px logical width, ~720×1504 px physical), with `dir="rtl"` on `<html>`. A strict 4px/8px spacing rhythm ensures comfortable touch targets (minimum 44px height) and generous breathing room around cards. Primary destinations share a persistent 5-item bottom navigation bar; secondary forms, details, authorization, and confirmations use full-screen task-flow layouts with a contextual back header and reachable bottom action bar.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 24px
  page-margin: 16px
```

## Elevation & Depth

Surfaces rely on tonal layering (`surface` `#F8FAFC` canvas beneath `surface-container-lowest` `#FFFFFF` cards) paired with subtle 1px `outline-variant` borders and ultra-soft ambient shadows (`0 2px 10px rgba(15, 23, 42, 0.04)`). Hero headers use a restrained deep teal-to-emerald gradient (`from-dark-emerald to-emerald`) to anchor top-level context without decorative clutter.

## Shapes

Cards and containers use clean, friendly rounded corners that feel modern and clinical without looking playful.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 14px
  lg: 16px
  xl: 20px
  2xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Motion is crisp and purposeful. Interactive state changes (button presses, tab switches, filter chips) complete within 120ms; full-screen task flows and sheets decelerate smoothly over 220ms. Nothing loops decoratively, and `prefers-reduced-motion` is respected.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Calm, authoritative, and practical pharmaceutical enterprise Arabic. No marketing fluff, no exclamation marks, no buzzwords.
- **Bilingual & LTR Discipline:** Arabic-first labels and navigation (`الرئيسية`, `الأصناف`, `الموردون`, `المناقصات`, `الإعدادات`), while English drug/scientific names, API Base URLs, Model IDs, and technical codes stay strictly LTR (`dir="ltr"`).
- **Action Labels:** Clear verb-noun phrases (`حفظ الصنف`, `إضافة مورد`, `تحقق واسمح بالتعديل`, `تأكيد الحذف`).
- **Empty & Error States:** Explain the state plainly and offer the immediate next action (e.g., `لا توجد عروض أسعار مسجلة لهذا الصنف`).
- **Numbers & Dates:** Use Western Arabic numerals (`0-9`) with `tabular-nums` for prices, quantities, shelf-life months, and ISO/calendar dates (`2026-05-18`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
