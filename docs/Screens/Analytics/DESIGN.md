# Design System Document: The Precision Ledger

## 1. Overview & Creative North Star
**Creative North Star: "The Architectural Sanctuary"**

Most financial applications feel like spreadsheets—cold, rigid, and anxiety-inducing. This design system moves away from the "data-entry" trope to create a "Sanctuary." By leveraging Material Design 3 (M3) as a functional foundation and layering it with high-end editorial sensibilities, we create an experience that feels like a premium physical ledger.

We break the "template" look through **Intentional Asymmetry** and **Tonal Depth**. Instead of centering everything, we use a strong left-aligned axis for headlines to create a sense of professional authority. We reject the "box-in-a-box" layout, opting instead for organic flow where data breathes within expansive whitespace.

---

## 2. Colors: Tonal Architecture
The palette is rooted in deep botanical teals (`primary: #036b61`) and soft minty neutrals. It is designed to evoke growth and stability.

### The "No-Line" Rule
**Prohibition:** 1px solid borders are strictly forbidden for sectioning content. 
**Implementation:** Boundaries must be defined solely through background color shifts. A transaction list section should sit on `surface-container-low` (#f0f5f3) while the main dashboard background remains `surface` (#f7faf8). This creates a seamless, "infinite" feel that reduces visual noise.

### Surface Hierarchy & Nesting
Treat the UI as a series of stacked sheets of fine paper. 
- **Base Layer:** `surface` (#f7faf8)
- **Primary Content Blocks:** `surface-container` (#e9efed)
- **Interactive Elevated Elements:** `surface-container-lowest` (#ffffff)
- **Nesting:** When placing a card inside a section, use a "Lower to Higher" transition (e.g., a white card on a light grey section) to define importance without structural lines.

### Signature Textures
- **The Financial Glow:** For hero components (like the "Total Balance" card), use a subtle linear gradient: `primary` (#036b61) to `primary_dim` (#005e55) at a 135-degree angle.
- **Glassmorphism:** For floating action buttons or bottom navigation, use `surface_container_lowest` at 85% opacity with a `12px` backdrop blur to allow the transaction colors to bleed through softly.

---

## 3. Typography: Editorial Authority
We utilize a dual-typeface system to balance character with readability.

- **Display & Headlines (Manrope):** The "Voice." Manrope provides a modern, geometric clarity. Use `display-lg` (3.5rem) for high-impact numbers (e.g., total monthly spend) to treat data as art.
- **Title, Body, & Labels (Inter):** The "Utility." Inter is chosen for its exceptional legibility at small scales. 
- **Editorial Contrast:** Always pair a `headline-sm` in Manrope with a `label-md` in Inter to create a clear "Subject vs. Metadata" hierarchy.

---

## 4. Elevation & Depth
In this system, depth is a feeling, not a shadow.

- **Tonal Layering:** Avoid shadows for static cards. Instead, use the **Rounding Scale** `lg` (1rem) on a `surface-container-highest` (#dbe4e2) background to create a "sunken" or "embedded" look.
- **Ambient Shadows:** For floating elements (Modals/FABs), use a custom shadow: `Y: 8px, Blur: 24px, Color: on_surface @ 6%`. Never use pure black shadows; always tint them with the surface color for a natural, atmospheric lift.
- **The "Ghost Border" Fallback:** If a border is required for accessibility (e.g., high-contrast mode), use `outline_variant` (#abb4b2) at **15% opacity**. It should be felt, not seen.

---

## 5. Components: Styled for the Ledger

### Buttons
- **Primary:** Filled with `primary` (#036b61), `on_primary` text, and a `DEFAULT` (0.5rem) radius. Use a subtle inner glow on hover.
- **Secondary:** Use `secondary_container` (#cee8df) with no border.
- **Tertiary:** Text-only, using `primary` color. Ensure the touch target remains 48dp.

### Input Fields
- **The "Editorial" Input:** Forbid the standard M3 "Filled" or "Outlined" look. Use a "Minimalist Ledger" style: no border, no background fill, just a 2px `outline_variant` line only at the bottom that expands to `primary` on focus.
- **Error States:** Use `error` (#a83836) text with `error_container` (#fa746f) as a soft background highlight behind the input.

### Cards & Lists
- **No Dividers:** Forbid horizontal lines between transactions. 
- **Spaced Grouping:** Use `Spacing Scale 4` (1rem) to separate list items. 
- **Dynamic Color Coding:** Transaction amounts use `on_surface` for neutral, `primary` for income, and `error` for expenses, but at `headline-sm` scale to ensure the "money" is the hero.

### Custom Component: The "Trend Micro-Chart"
A small, non-interactive sparkline integrated into the `surface-container-low` cards, using `tertiary` (#426377) to show spending trends without cluttering the screen.

---

## 6. Do's and Don'ts

### Do
- **Do** use `Spacing Scale 8` (2rem) for page margins to create a high-end editorial feel.
- **Do** use `Material Symbols` with a 'Light' weight (200) and 'Optical Size' (24) to match the thin strokes of Manrope.
- **Do** use `surface_bright` for page headers to pull the user's eye upward.

### Don't
- **Don't** use standard "Shadow 1, 2, 3" from M3. Use Tonal Layering first.
- **Don't** use 100% black (#000000). Use `on_surface` (#2c3433) for all text to maintain a soft, premium contrast.
- **Don't** overcrowd the screen. If you have more than 5 items in a list, use a "View All" link to preserve whitespace.

---

## 7. Technical Specs Reference

| Role | Token / Value | Usage |
| :--- | :--- | :--- |
| **Corner Radius** | `DEFAULT` (0.5rem / 12dp) | Standard for all cards and buttons. |
| **Secondary Radius** | `xl` (1.5rem / 24dp) | For bottom sheets and top-level containers. |
| **Typography (H1)** | Manrope / `headline-lg` | Page titles and primary balances. |
| **Typography (Body)**| Inter / `body-md` | Transaction descriptions and notes. |
| **Spacing (Gutter)** | `6` (1.5rem) | Horizontal padding for all mobile screens. |