# Design

TVSRide follows Material 3 Expressive. This file records the choices; the
values live in code and are not repeated here.

## Where things live

| What | Where |
| :--- | :--- |
| Colour, type and corner scales, the switch | `app/src/main/java/dev/tvsopen/ui/theme/Theme.kt` |
| Ntorq colourways and scheme generation | `app/src/main/java/dev/tvsopen/ui/theme/NtorqPalette.kt` |
| Wallpaper fallback for Android 8 to 11 | `app/src/main/java/dev/tvsopen/ui/theme/FallbackColors.kt` |
| Cards, groups, rows, stat tiles, status chip, large titles | `app/src/main/java/dev/tvsopen/ui/components/` |
| Start-up window colour | `window_canvas` in `app/src/main/res/values*/colors.xml` |

Screens take colours from `MaterialTheme.colorScheme`, corners from
`MaterialTheme.shapes` and text from `MaterialTheme.typography`. They declare
no colour or radius of their own.

## Colour

- **Modes:** Auto, Light, Dark and Deep Black (true `#000000` AMOLED canvas
  and system bars), chosen in More → Appearance.
- **Colourways:** the rider picks a TVS Ntorq colour combination (2018–2026),
  Classic Blue, or Wallpaper. A chosen colourway is never overridden by the
  wallpaper. Wallpaper is Material You: the rider's wallpaper colours on
  Android 12 and later, and a tonal scheme generated from the seed `#0052FF`
  on Android 8 to 11. The screenshot tests pin that fallback.
- **Canvas and cards:** outside Deep Black the canvas is `surfaceContainer`
  and cards are `surfaceBright`. They separate by tone, with no borders or
  shadows. Cards over the map are the exception: tiles can be any colour, so
  they get a shadow.
- **Accent** (`primaryContainer`) marks the one thing to look at: Connect while
  there is no link, the pair-mode steps, the next turn.
- **No `tertiaryContainer` fills.** Some phones make it a bright pastel in dark
  mode, which outshines the accent.
- **Always pair a container with its `on` colour.** Wallpaper colours vary, and
  only the matching pair is guaranteed to be readable.
- **Connected green is fixed**, so the link state looks the same on every
  phone. It is a dot, never a background for text.

## Layout

- **Font:** Figtree everywhere, set once in `AppFont.kt`. Raw log lines stay in
  the system monospace so hex columns align.
- **Groups:** related settings are cards 2 dp apart, with large outer corners
  and small inner ones (`CardGroup`).
- **Section headings** are sentence case, in `primary`, and carry their own
  spacing (`SectionLabel`).
- **Icons in circles** (`IconBadge`) are decorative. The text beside them
  carries the meaning.
- **Readings:** the figure is the largest thing in its tile and uses
  equal-width digits. A missing reading is `—`, never `0`.

## Launcher icon

A speedometer in white on blue. The master is `design/icon.svg`; Android needs a
vector drawable, so `ic_launcher_foreground.xml` repeats its paths. Change both
together. The same mark is the monochrome layer, which Android 13+ tints from
the wallpaper when the rider turns on themed icons.

## What the UI must not do

- Use any TVS or Jupiter logo, mark or wordmark, or present a colourway as
  the app's brand identity. Colourways are the rider's own scooter colours,
  chosen by them; this project is unaffiliated and must not look endorsed.
- Download fonts, or bundle a second one. The font is Figtree (see Layout).

## Changing the look

Re-record the screenshots in the same commit (see "Screenshots" under Tests in
`AGENTS.md`) and look at both the light and the dark image.
