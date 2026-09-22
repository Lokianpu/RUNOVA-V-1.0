# DESIGN — Design & Output Conventions (Android)

> **Purpose:** Define visual/brand identity, design tokens, Component structure, layout primitives, and accessibility conventions for this app. Grounded in `shared/SHARED_RULES.md` and agent-spec brand presets.

> **Note:** If this file contains placeholder token values, the agent MUST ask the user for the actual values before generating Android resources (`res/values/colors.xml`, `res/values/strings.xml`, `res/values/dimens.xml`).

_Last updated: 2026_

---

## 1. Brand Identity & Art Direction

- **Brand Voice:** Approachable, energetic, health-focused.
- **Visual Aesthetic:** Clean, modern, accessible mobile UI with Material Design foundations and token-based styling.
- **Design Philosophy:** Task-first, high contrast, smooth micro-interactions. Prioritize readability and clarity over decorative elements.

---

## 2. Color Palette & Semantic Tokens

- **Design Tokens:** Always use `color` resource references (`@color/...`) rather than hardcoded hex values in layout XML.
- **Implementation Example (`res/values/colors.xml`):**

  ```xml
  <resources>
    /* Base Surfaces */
    <color name="bg_base">#FFFFFF</color>
    <color name="bg_surface_1">#F3F4F6</color>
    <color name="bg_surface_2">#E5E7EB</color>
    
    /* Text */
    <color name="text_main">#111827</color>
    <color name="text_muted">#6B7280</color>
    
    /* Brand Accents - customize when project starts */
    <color name="color_primary">#0F172A</color>        /* Near-black, primary CTA */
    <color name="color_primary_hover">#1E293B</color>  /* Pressed state */
    <color name="color_secondary">#3B82F6</color>     /* Secondary accent */
    <color name="color_success">#10B981</color>        /* Success state */
    <color name="color_warning">#F59E0B</color>       /* Warning state */
    <color name="color_error">#EF4444</color>         /* Error state */
    
    /* Semantic States */
    <color name="color_on-primary">#FFFFFF</color>      /* Text on primary surfaces */
    <color name="color_inverse-on-primary">#F8FAFC</color> /* Inverted text */
  ```
  ```

---

## 3. Typography Scale & Font Stack

- **Font Family (Body & UI):** `Inter, system-ui, sans-serif` — customize when project starts.
- **Font Family (Monospace / Code):** `Fira Code, JetBrains Mono, monospace`.
- **Type Scale (sp sizes):**
  - `Display / H1`: 36sp / 1.2 line-height (Bold, leading-none)
  - `H2`: 28sp / 1.3 line-height (SemiBold, leading-relaxed)
  - `H3`: 22sp / 1.35 line-height (SemiBold, leading-relaxed)
  - `H4`: 18sp / 1.125 line-height (Medium, line-height-normal)
  - `Body Base`: 16sp / 1.5 line-height (Regular, line-height-relaxed)
  - `Body Small / Caption`: 14sp / 1.4 line-height (Regular, line-height-relaxed)
- **Heading Hierarchy (`<TextView>`):** Maintain strict linear hierarchy. Exactly one primary headline per screen.
- **Text & Inline Semantics:** Use `<Text>` for blocks of prose text. Use `<a>` with descriptive anchor text for hyperlinks. Use `<ol>` for sequential steps, `<ul>` for bulleted lists. Use `<em>` for stress emphasis, `<strong>` for strong importance.

---

## 4. Spacing, Grid & Layout System

- **Spacing Scale (4pt Base):** `4px`, `8px`, `12px`, `16px`, `24px`, `32px`, `48px`, `64px`.
  - *Android mapping:* `4px` = `1dp` at 160dpi, `8px` = `2dp`, `12px` = `3dp`, `16px` = `4dp`, `24px` = `6dp`, `32px` = `8dp`, `48px` = `12dp`, `64px` = `16dp`.
- **Grid Breakpoints (rough mobile equivalents):**
  - `xs`: 320px (extra-small mobile)
  - `sm`: 375px (small mobile)
  - `md`: 425px (medium mobile) 
  - `lg`: 768px (tablet)
  - `xl`: 1024px (desktop/tablet)
- **Layout Containers:** Use `ConstraintLayout` as primary layout wrapper. Avoid nested `LinearLayout` for complex UIs.
- **Structural Containers (Semantic XML):**
  - `<LinearLayout>`: Linear arrangement of views (use orientation="horizontal" or "vertical").
  - `<ConstraintLayout>`: Flexible positioning — preferred over nested layouts.
  - `<FrameLayout>`: Container for single child (e.g., floating action, overlay).
  - `<RecyclerView>`: Adaptive list/grid display with `LayoutManager` (GridLayoutManager, LinearLayoutManager).
  - `<ScrollView>`: Single-axis scrolling container (vertical by default).
- **CSS Layout Primitives:** Grid and Flexbox layouts wrapped inside semantic layout containers (`<LinearLayout>`, `<ConstraintLayout>`, `<FrameLayout>`, `<RecyclerView>`).

---

## 5. Border Radius, Elevation & Borders

- **Border Radius Tokens:** `radius-sm` (4dp), `radius-md` (8dp), `radius-lg` (16dp), `radius-full` (9999dp for circular).
- **Borders & Dividers:** `1dp` solid `var(--border-color)` or `@color/border_default`.
- **Elevation Tokens:** 
  - `shadow-sm`: `dp` elevation 1, flat appearance
  - `shadow-md`: `dp` elevation 4, card lift
  - `shadow-lg`: `dp` elevation 8, modal/dialog lift

---

## 6. Shadows, Motion & Animations

- **Shadow Tokens:** `shadow-sm` (subtle card lift), `shadow-md` (dropdown/popover), `shadow-lg` (modal/dialog).
- **Transition Speed:** Fast (150ms), Medium (300ms), Slow (500ms) with `cubic-bezier(0.4, 0, 0.2, 1)` easing.
- **Reduced Motion:** Respect Android `android:disableViewTransition` and `android:animateLayoutChanges` by suppressing non-essential animations.
- **Hardware Acceleration:** All animations use `android:layerType="software"` or GPU-accelerated `transform`/`opacity` only. Ban `alpha` + `translation` combined on same view without `android:hardwareAccelerated="false"`.

---

## 7. Accessibility Guidelines

- **Conformance Target:** WCAG 2.2 AA adapted for mobile.
- **Contrast Minimums:** 4.5:1 for normal text, 3:1 for large text and UI components.
- **Screen Reader Navigation:** Semantic XML tags enable TalkBack to parse and navigate screen landmarks accurately.
- **Touch Targets:** Explicit, visible focus states on all interactive elements. Minimum 48×48dp touch target size.
- **Keyboard/Voice Navigation:** Ensure unique, descriptive contentDescription attributes for all UI elements (`android:contentDescription="..."`).
- **Testing:** Automated testing with Espresso + AccessibilityTestFramework, paired with manual TalkBack screen reader testing.

---

## 8. Component Style Rules

- **Separation of Structure and Style:** XML tags define structure and meaning; styles/Tint attributes handle visual presentation. Never use `android:textColor` for structural purposes alone.
- **Styling Conventions:** Centralize color references via `@color/...`. Avoid inline `android:background="#FFF"` — use `@color/canvas` instead.
- **Buttons:** Clear primary/secondary variants with distinct hover, focus, active, and disabled states.
- **Form Inputs:** Consistent label placement, helper text, and error states with red border + error message pattern.
- **Modals & Cards:** Backdrop blur (if supported), click-to-dismiss handlers, and focus trapping within modal content (focus stays within modal boundaries while open).

---

## 9. Product Tour & Interaction Patterns

- **Toast Notifications:** Fixed position top-center or bottom-center with auto-dismiss (3–5s). Include close button for manual dismissal.
- **Modal Focus Trapping:** Standardized modal focus trapping so keyboard/voice Tab stays within the modal while open.
- **Onboarding / Product Tour:** Step-by-step modal tooltips highlighting key features.

---

## 10. Product-Specific Conventions (Runova)

- **Color System:** Primary CTA = `color_primary` (#0F172A, near-black), secondary = `color_secondary` (assigned per brand preset: Airbnb Rausch `#FF385C`, Vercel cyan `#3B82F6`, Stripe indigo `#533AFD`).
- **Typographic Hierarchy:** Display headlines (`display-xl` = 36sp weight 700) → section headers (`display-lg` = 28sp weight 600) → body (`body-md` = 16sp weight 400).
- **Calendar Grid:** 7-column `GridLayoutManager`, today highlight with `radius-full` (9999dp) circular background, day numbers in `body-sm` (14sp).
- **Progress Bar:** BarChart (MPAndroidChart) with GPU-accelerated bar transitions only. No `translate` + `alpha` combined animations.
- **Bottom Navigation:** 5 primary destinations (Home / Analytics / Targets / Profile / Settings). Active item indicated by color swap (`color_primary` ↔ `color_on-primary`) and slight scale transform (1.0 ↔ 0.98).
- **Touch Targets:** All interactive elements minimum 48×48dp. Calendar day cells: 40×40dp with 8dp padding surrounding tappable area.
- **Motion System:** 3-dial tuning adapted from `anti-slop-aesthetic-tuning-engine.md`:
  - `DESIGN_VARIANCE`: 1-10 (controls visual density of card grids)
  - `MOTION_INTENSITY`: 1-10 (controls animation aggressiveness)
  - `VISUAL_DENSITY`: 1-10 (controls information per screen)
- **Accessibility Override:** respect `android:requestFilterTouchesWhenObscured="true"` for obscured elements.

---

## 11. Do's and Don'ts

### Do
- Reserve `color_primary` for primary CTA backgrounds, every heading, and every wordmark.
- Use `@color/bg_base` (`#FFFFFF`) as the default canvas, `@color/bg_surface_1` (`#F3F4F6`) for secondary surfaces.
- Set every headline in `display-*` weight 600 or 700, with negative tracking where specified.
- Use `@color/text_main` (`#111827`) for dominant text color on light surfaces.
- Apply the 4pt spacing scale absolutely: `4px`/`8px`/`12px`/`16px`/`24px`/`32px`/`48px`/`64px` → Android `dp` equivalents at 160dpi.
- Respect WCAG AA contrast: 4.5:1 normal text, 3:1 large text (18sp+ bold or 24sp+ regular).
- Use `rounded.md` (8dp) for card corners, `rounded.sm` (4dp) for button corners, `rounded.full` (9999dp) for circular avatars/badges.
- Keep primary CTA color scarce — at most one primary CTA per screen. Multiple primary CTAs flatten the visual hierarchy.

### Don't
- Promote button-medium weight to 700+. The display ceiling is 600 for body, 700 only for display headlines.
- Use chromatic accents as button backgrounds. They're surface fills, not actions.
- Render CTAs as full-width pills unless the design explicitly requires it — prefer button geometry that matches the design system's radius token.
- Set body paragraphs in the mono face. The mono is for code + technical labels only.
- Introduce a sixth accent colour. The system operates with primary + gray + one secondary accent; new accents flatten the voice.
- Render headlines in all-caps. Sentence-case + negative tracking is non-negotiable.
- Drop a single heavy drop-shadow on cards. The brand's elevation is built from stacked small offsets + inset hairline rings.
- Set body paragraphs in the mono face. The mono is for code + technical labels only.
- Promote the geometric sans to weight 700. The brand's display ceiling is 600.
- Pair the marketing 100-px pill CTA shape with the 6-px nav radius on the same screen — pick a scale and stay there.
- Set body paragraphs in the mono face. The mono is for code + technical labels only.
- Set body paragraphs in the mono face. The mono is for code + technical labels only.

(These rules repeat for emphasis — the system's strength is almost never needing new tokens.)