---
name: Road Safety Guardian AI
colors:
  surface: '#faf8ff'
  surface-dim: '#d2d9f4'
  surface-bright: '#faf8ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f2f3ff'
  surface-container: '#eaedff'
  surface-container-high: '#e2e7ff'
  surface-container-highest: '#dae2fd'
  on-surface: '#131b2e'
  on-surface-variant: '#44474e'
  inverse-surface: '#283044'
  inverse-on-surface: '#eef0ff'
  outline: '#75777f'
  outline-variant: '#c5c6cf'
  surface-tint: '#4e5e82'
  primary: '#031636'
  on-primary: '#ffffff'
  primary-container: '#1a2b4c'
  on-primary-container: '#8293ba'
  inverse-primary: '#b6c6f0'
  secondary: '#bb0112'
  on-secondary: '#ffffff'
  secondary-container: '#e02928'
  on-secondary-container: '#fffbff'
  tertiary: '#300b00'
  on-tertiary: '#ffffff'
  tertiary-container: '#521800'
  on-tertiary-container: '#f9621a'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d8e2ff'
  primary-fixed-dim: '#b6c6f0'
  on-primary-fixed: '#071b3b'
  on-primary-fixed-variant: '#364669'
  secondary-fixed: '#ffdad6'
  secondary-fixed-dim: '#ffb4ab'
  on-secondary-fixed: '#410002'
  on-secondary-fixed-variant: '#93000b'
  tertiary-fixed: '#ffdbce'
  tertiary-fixed-dim: '#ffb599'
  on-tertiary-fixed: '#370e00'
  on-tertiary-fixed-variant: '#7f2b00'
  background: '#faf8ff'
  on-background: '#131b2e'
  surface-variant: '#dae2fd'
typography:
  headline-xl:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '600'
    lineHeight: 20px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
  emergency-callout:
    fontFamily: Inter
    fontSize: 40px
    fontWeight: '800'
    lineHeight: 48px
    letterSpacing: -0.03em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  touch-target-min: 48px
  emergency-button-height: 72px
  margin-page: 1.25rem
  gutter: 1rem
  stack-sm: 0.5rem
  stack-md: 1rem
  stack-lg: 1.5rem
---

## Brand & Style
The design system is engineered for high-stakes, high-stress environments where speed of comprehension is the primary metric of success. The brand personality is **authoritative, dependable, and urgent**, designed to instill confidence in users during roadside emergencies. 

The aesthetic follows a **Corporate / Modern** approach with a heavy emphasis on utility and "one-handed operation" ergonomics. It avoids decorative flourishes like glassmorphism or vibrant gradients in favor of a clean, structured interface that prioritizes information density and accessibility. Every visual element is functional, ensuring that the interface remains legible under direct sunlight or high-stress navigation scenarios.

## Colors
The palette is built on a foundation of high-contrast functional colors. **Deep Navy (#1A2B4C)** serves as the primary anchor for professional reliability, while **Strong Red (#DC2626)** is reserved strictly for critical emergency actions and life-threatening alerts. 

Semantic colors follow standard emergency protocols:
- **Primary Navy:** Navigation, primary UI headers, and standard interactions.
- **Critical Red:** "Report Emergency" triggers and severe alerts.
- **Vivid Orange:** High-severity warnings that require immediate attention but are not life-critical.
- **Amber:** Medium-priority updates or cautionary information.
- **Professional Green:** Confirmation of safety, resolved tickets, or system readiness.
- **Text:** High-contrast Charcoal (#0F172A) is used for all body and headline text to ensure WCAG AAA compliance on light surfaces.

## Typography
This design system utilizes **Inter** for its systematic, utilitarian qualities and exceptional legibility at small sizes. 

- **Scale:** Type sizes are intentionally oversized to accommodate users who may be shaking or in motion.
- **Hierarchy:** Use `headline-xl` for screen titles and `emergency-callout` specifically for critical numerical data or primary emergency buttons. 
- **Readability:** All labels use a slightly increased letter-spacing to prevent character blurring on lower-quality mobile displays. Body text uses `18px` as the default for mobile to reduce eye strain.

## Layout & Spacing
The layout follows a **fluid grid** model optimized for one-handed vertical operation.
- **Margins:** A standard 20px (1.25rem) margin is applied to the left and right of the viewport.
- **Safe Zones:** All critical actions are placed within the "Natural Zone" (bottom 2/3rds of the screen) to ensure they are reachable by a thumb while holding a phone with one hand.
- **Touch Targets:** No interactive element should be smaller than 48px. Emergency reporting buttons utilize a full-width 72px height to maximize "slop" tolerance during stressful input.
- **Breakpoints:** The system is mobile-first, but expands to a maximum container width of 600px for tablet devices, centering the content to maintain thumb-reachability.

## Elevation & Depth
The design system uses **Tonal Layers** combined with **Low-contrast outlines** to define hierarchy.

- **Level 0 (Surface):** The background (#F8FAFC), flat and non-interactive.
- **Level 1 (Cards):** Status cards use a 1px border (#E2E8F0) and a very subtle, large-radius shadow (Y: 4, Blur: 12, Opacity: 0.05) to appear slightly lifted.
- **Level 2 (Active/Floating):** Primary action buttons and bottom sheets use a more pronounced shadow (Y: 8, Blur: 24, Opacity: 0.1) to indicate they are the top-most interactive layer.
- **Emergency State:** Critical alerts bypass standard elevation and use a high-contrast solid color fill (Red-600) to demand immediate attention.

## Shapes
The design system employs **Rounded (0.5rem base)** shapes to convey a modern yet approachable professional feel.

- **Standard Elements:** Inputs and small buttons use the 0.5rem (8px) radius.
- **Large Components:** Status cards and primary action buttons use **rounded-2xl (1.5rem / 24px)** to create a friendly, "squishy" target that is visually distinct from the sharp edges of map markers or status icons.
- **Pill Shapes:** Used exclusively for badges (e.g., Severity Badges) to differentiate them from interactive buttons.

## Components
- **Report Emergency Button:** The most dominant element on the Home screen. It is a full-width button with a `2xl` corner radius, a Red-600 fill, and white `headline-lg` text. It should include a high-contrast icon (e.g., a siren or exclamation mark).
- **Severity Badges:** Pill-shaped indicators. `[!] CRITICAL` uses Red background/White text; `[!] HIGH` uses Orange background/White text. Icons must be included to support color-blind accessibility.
- **Status Cards:** Content containers with white backgrounds and `1px` light gray borders. They feature clear headers and secondary metadata in `label-sm`.
- **Bottom Navigation:** A 56px high bar featuring HOME, MAP, RESPONSES, HISTORY, and PROFILE. Icons are 24px with active states highlighted in Primary Navy.
- **Reporting Stepper:** A horizontal progress bar at the top of the reporting flow. Completed steps use Success Green; the active step uses Primary Navy with a pulsing ring animation.
- **Map UI:** Minimalist style (light gray/silver). Markers for Police, Fire, and Medical are color-coded (Navy, Red, Red) and utilize a "pin" shape with a white interior icon.
- **Input Fields:** Large 56px height for easy tapping. Focused state uses a 2px Primary Navy border. Labels are always visible (never placeholder-only) for clarity.