# Design System Documentation: The Geometric Monograph

## 1. Overview & Creative North Star
The Creative North Star for this design system is **"The Geometric Monograph."** 

This system evolves the stark precision of a high-end print publication by introducing a sophisticated, organic geometry. It moves away from rigid angularity toward a "Soft Minimalist" aesthetic. By combining a monochromatic palette with maximum corner roundedness, we create a UI that feels both clinical and approachable. The mobile screen is treated as a modern gallery space where content is defined by perfect circles, pill-shaped interactive elements, and a balanced typographic rhythm.

## 2. Colors & Surface Logic
The palette is strictly monochromatic, leveraging the full spectrum of the Material Design grayscale to create depth without the need for traditional shadows.

*   **Primary Action (The Ink):** `#000000` (Primary) is reserved for the most critical actions and primary text. It represents "the ink" on the page.
*   **The Canvas:** `#FFFFFF` (Neutral/Surface) provides a pure, high-contrast base that maintains a stark, clinical feel.
*   **The "Structural Line" Protocol:** We use lines to define space with high-end editorial standards. Use the **1px Hairline Rule**: Section dividers must use `outline_variant`. Lines should feel like architectural drafting marks—thin, precise, and unobtrusive.
*   **Tonal Layering (No-Shadow Depth):** Depth is achieved through "Surface Stacking" rather than elevation. 
    *   **Level 0:** `surface` (#FFFFFF) for the main background.
    *   **Level 1:** `surface_container_low` for subtle section differentiation.
    *   **Level 2:** `surface_container` for persistent navigation or utility bars.
*   **Prohibition on Gradients:** To maintain the "stark and functional" requirement, all gradients are strictly forbidden.

## 3. Typography: The Editorial Voice
We utilize **Inter** across all scales to maintain a neutral, modernist tone.

*   **Impact Headers:** Use `display-lg` and `headline-lg` with tight letter-spacing to create a "poster" effect. 
*   **The Hierarchy of Gray:** 
    *   Primary content: `#000000` (on_surface).
    *   Secondary/Metadata: `#424242` (on_surface_variant).
    *   Tertiary/Disabled: `#757575` (outline).
*   **Labeling:** `label-md` should always be uppercase with increased letter-spacing to distinguish navigation from body copy.

## 4. Elevation & Structural Integrity
In "The Geometric Monograph," we embrace maximum roundedness. Every interactive element and container utilizes pill-shaped geometry to soften the starkness of the black-and-white palette.

*   **The Pill-Shape Mandate:** All buttons, chips, and input fields must use a **maximum border radius (Level 3)**. This creates a signature, modern look that feels fluid and intentional.
*   **The "Floating Content" Approach:** Avoid heavy containers. Use the roundedness of the elements themselves to define the boundaries of the UI. 
*   **Functional Spacing:** Use a standard grid (`spacing: 2`). Whitespace is used to create a "Normal" density that balances information with aesthetic breathing room.

## 5. Components

### Buttons
*   **Primary:** Solid `#000000` background with white text. **Pill-shaped (Maximum roundedness).** No shadow.
*   **Secondary:** 1px border of `#000000` with transparent background. Pill-shaped.
*   **Tertiary:** Plain text with a 1px underline or an icon trailing.

### Input Fields
*   **Structure:** Fully enclosed containers with **maximum roundedness**. A 1px line of `outline` that shifts to `primary` (#000000) on focus.
*   **Labels:** Positioned clearly above or integrated within the rounded container.

### Lists & Navigation
*   **Rounded Selection:** Active states in lists or navigation bars should use a solid black or light gray pill-shaped background to highlight the selection.
*   **Icons:** Use thin-stroke black icons. Avoid filled icons unless they represent an active, selected state.

### Selection Controls
*   **Checkboxes/Radios:** Pure black and white. Use circles (Radios) or highly rounded squares (Checkboxes). The "Selected" state is a solid black fill.

## 6. Do’s and Don’ts

### Do
*   **Do** use maximum roundedness (pill shapes) for all interactive components.
*   **Do** align all text to a rigorous grid. 
*   **Do** use high-contrast monochromatic shifts to indicate hierarchy.
*   **Do** treat the 1px hairline as a high-value asset for separation.

### Don’t
*   **Don't** use sharp, 0px corners. This breaks the "Geometric" aesthetic.
*   **Don't** use drop shadows. Rely on solid fills and outlines for definition.
*   **Don't** introduce chromatic colors. Stay within the grayscale spectrum.
*   **Don't** use cards with sharp edges. If a container is needed, it must be fully rounded.