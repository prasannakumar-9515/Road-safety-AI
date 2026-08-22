---
name: Guardian Response Protocol
colors:
  surface: '#131316'
  surface-dim: '#131316'
  surface-bright: '#39393c'
  surface-container-lowest: '#0d0e10'
  surface-container-low: '#1b1b1e'
  surface-container: '#1f1f22'
  surface-container-high: '#292a2c'
  surface-container-highest: '#343537'
  on-surface: '#e4e2e5'
  on-surface-variant: '#c5c6cf'
  inverse-surface: '#e4e2e5'
  inverse-on-surface: '#303033'
  outline: '#8f9099'
  outline-variant: '#44474e'
  surface-tint: '#b6c6ef'
  primary: '#b6c6ef'
  on-primary: '#1f3051'
  primary-container: '#031636'
  on-primary-container: '#7080a6'
  inverse-primary: '#4e5e82'
  secondary: '#4ae176'
  on-secondary: '#003915'
  secondary-container: '#00b954'
  on-secondary-container: '#004119'
  tertiary: '#f7b999'
  on-tertiary: '#4c2611'
  tertiary-container: '#2d0e00'
  on-tertiary-container: '#a97459'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#d8e2ff'
  primary-fixed-dim: '#b6c6ef'
  on-primary-fixed: '#081b3b'
  on-primary-fixed-variant: '#364669'
  secondary-fixed: '#6bff8f'
  secondary-fixed-dim: '#4ae176'
  on-secondary-fixed: '#002109'
  on-secondary-fixed-variant: '#005321'
  tertiary-fixed: '#ffdbca'
  tertiary-fixed-dim: '#f7b999'
  on-tertiary-fixed: '#321201'
  on-tertiary-fixed-variant: '#673c24'
  background: '#131316'
  on-background: '#e4e2e5'
  surface-variant: '#343537'
  action-accept: '#22C55E'
  action-enroute: '#3B82F6'
  status-critical: '#BB0112'
  status-warning: '#F9621A'
  responder-navy: '#031636'
  field-gray: '#1E293B'
typography:
  headline-xl:
    fontFamily: JetBrains Mono
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: JetBrains Mono
    fontSize: 24px
    fontWeight: '700'
    lineHeight: 32px
  headline-md:
    fontFamily: JetBrains Mono
    fontSize: 20px
    fontWeight: '700'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '500'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-caps:
    fontFamily: JetBrains Mono
    fontSize: 14px
    fontWeight: '800'
    lineHeight: 16px
    letterSpacing: 0.05em
  data-display:
    fontFamily: JetBrains Mono
    fontSize: 48px
    fontWeight: '800'
    lineHeight: 52px
    letterSpacing: -0.04em
  headline-lg-mobile:
    fontFamily: JetBrains Mono
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 28px
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  touch-target: 56px
  tactical-gap: 12px
  container-padding: 20px
  section-stack: 24px
  grid-gutter: 16px
---

## Brand & Style

This design system is a high-utility extension of the core safety framework, specifically re-engineered for **Emergency Authorities and First Responders**. The brand personality is **mission-critical, resilient, and precise**. It prioritizes "cognitive offloading"—reducing the mental effort required to process complex data during high-stress field operations.

The aesthetic follows an **Industrial / Modern** movement. It strips away all decorative artifacts in favor of ultra-high information density and tactical functionality. The visual language utilizes heavy, high-contrast structural elements to ensure readability in extreme environments, such as high-glare sunlight or low-light vehicle cabins. The interface feels like a professional tool: robust, reliable, and unyielding.

## Colors

The palette is optimized for a **Dark Mode default** to reduce eye fatigue during night shifts and minimize screen glare. 

- **Primary Navy (#031636):** The foundational color for professional authority and structure.
- **High-Visibility Action Colors:** Unlike the civilian system, we introduce **Vivid Green (#22C55E)** for 'Accept/Secure' and **Tactical Blue (#3B82F6)** for 'En Route' status. These are saturated to ensure they stand out against the dark UI.
- **Safety-Critical Red (#BB0112):** Reserved strictly for active life-safety threats and emergency triggers.
- **Neutral Foundation:** We use a palette of "Field Grays" (ranging from #0F172A to #334155) for container backgrounds to maintain high contrast with white text while avoiding the harshness of pure black.

## Typography

This system uses a hybrid approach: **JetBrains Mono** for data-heavy displays and **Inter** for standard communication.

- **JetBrains Mono:** Used for headlines, status labels, and tactical data (coordinates, timestamps, unit IDs). The monospaced nature prevents "text jumping" when values update rapidly and provides a distinct industrial feel.
- **Inter:** Used for body text and incident descriptions where reading flow is essential.
- **Tactical Scaling:** All font weights are slightly heavier than standard (minimum 400 for body) to ensure legibility on vibrating screens or low-resolution ruggedized tablets.
- **Data Display:** The `data-display` level is used for ETAs and distance markers, demanding immediate focus.

## Layout & Spacing

The layout utilizes a **fixed-density grid** designed for rapid interaction.

- **Grid Model:** A 12-column grid for desktop/tablet dashboard views, collapsing to a single-column stack on mobile. 
- **Industrial Density:** Information is packed tightly but separated by high-contrast "Field Gray" dividers to maximize the amount of data visible without scrolling.
- **Field Ergonomics:** A "Dead Zone" margin of 20px is maintained around all edges to account for ruggedized case bezels.
- **Touch Hierarchy:** Primary responders actions (Accept/En Route) are pinned to the bottom 15% of the screen in a "Tactical Dock" for thumb-only operation.

## Elevation & Depth

To maintain high visibility in high-glare environments, the design system avoids subtle shadows in favor of **Tonal Layers** and **Bold Outlines**.

- **Surface Tiers:** The main background is the darkest tier. Cards and containers use a lighter gray (#1E293B) to appear physically closer to the user.
- **Tactical Borders:** Active or selected states do not use glows; they use a **2px solid border** in the action color (e.g., Action-Accept Green).
- **Physicality:** Components use high-contrast edge-lighting (a 1px top border at 10% opacity white) to give buttons a slightly extruded, "tactile" feel, mimicking physical hardware buttons found in emergency vehicles.

## Shapes

The shape language is **Soft (0.25rem base)**. 

While the civilian system uses friendly rounded corners, this system utilizes tighter, more disciplined radii to maximize screen real estate and convey a sense of professional precision. 
- **Standard Corners:** 4px (0.25rem) for most inputs and cards.
- **Action Buttons:** 8px (0.5rem) to provide a slightly larger visual hit-area.
- **Status Indicators:** Sharp, square corners are used for map markers and data badges to distinguish them from interactive UI elements.

## Components

- **Tactical Action Buttons:** These are the largest components in the system (min 64px height). "ACCEPT" uses Action-Accept Green; "EN ROUTE" uses Tactical Blue. They must include a clear, heavy-weight icon.
- **Incident Cards:** High-density containers featuring a color-coded "Severity Strip" on the left edge (Red for Critical, Orange for Warning). They display the incident type in `headline-md` and the timestamp in `label-caps`.
- **Data Grid:** Used for victim info or vehicle telemetry. It uses `body-md` for labels and `headline-sm` for values, arranged in a two-column compact layout.
- **Map Interface:** Uses a "Dark Tactical" skin. Markers for emergency units are larger (40px) with a directional "heading" indicator.
- **Input Fields:** Ruggedized for field use. 56px height with high-contrast `outline-variant` borders. The virtual keyboard should default to the numeric keypad for coordinate or ID entry.
- **Status Chips:** Small, rectangular badges with `label-caps` text. They use a solid fill color to indicate the current status of a dispatched unit (e.g., STAGING, ON-SCENE).