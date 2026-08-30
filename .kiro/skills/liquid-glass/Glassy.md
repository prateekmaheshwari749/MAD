# Liquid Glass — Frontend Design Skill

Convert frontend UI elements into Apple's **Liquid Glass** design language, introduced with iOS 26 / macOS Tahoe / visionOS 26 (WWDC 2025).

---

## What Is Liquid Glass?

Liquid Glass is Apple's unified dynamic material. It is translucent and behaves like real glass:
- **Refracts and reflects** content behind it
- **Adapts its tint** from surrounding colors
- **Responds to light and dark** environments automatically
- **Morphs and flows** on interaction (touch, hover, focus)

On the web, we approximate it with `backdrop-filter`, SVG displacement filters, layered `box-shadow`, and carefully tuned gradients.

---

## Core CSS Design Tokens

Use these as variables in any project:

```css
:root {
  /* Blur & saturation */
  --lg-blur: 24px;
  --lg-saturate: 160%;

  /* Surface tint */
  --lg-surface-light: rgba(255, 255, 255, 0.28);
  --lg-surface-dark:  rgba(30,  30,  40,  0.35);

  /* Border */
  --lg-border-light: rgba(255, 255, 255, 0.70);
  --lg-border-dark:  rgba(255, 255, 255, 0.12);

  /* Specular highlight (top edge shine) */
  --lg-specular-light: rgba(255, 255, 255, 0.90);
  --lg-specular-dark:  rgba(255, 255, 255, 0.18);

  /* Elevation shadows */
  --lg-shadow-sm:  0 2px 8px rgba(0,0,0,0.10), 0 1px 2px rgba(0,0,0,0.08);
  --lg-shadow-md:  0 8px 32px rgba(0,0,0,0.18), 0 2px 8px  rgba(0,0,0,0.10);
  --lg-shadow-lg:  0 20px 60px rgba(0,0,0,0.22), 0 4px 16px rgba(0,0,0,0.12);

  /* Corner radii */
  --lg-radius-sm:  12px;
  --lg-radius-md:  20px;
  --lg-radius-lg:  32px;
  --lg-radius-pill: 9999px;

  /* Motion */
  --lg-ease:     cubic-bezier(0.25, 0.46, 0.45, 0.94);
  --lg-duration: 320ms;
}
```

---

## Base Liquid Glass Mixin (CSS)

The fundamental recipe every component builds on:

```css
.liquid-glass {
  /* Translucent surface */
  background: var(--lg-surface-light);

  /* The glass blur — most critical property */
  backdrop-filter: blur(var(--lg-blur)) saturate(var(--lg-saturate)) brightness(1.05);
  -webkit-backdrop-filter: blur(var(--lg-blur)) saturate(var(--lg-saturate)) brightness(1.05);

  /* Thin bright border simulates glass edge */
  border: 1px solid var(--lg-border-light);

  /* Elevation */
  box-shadow:
    var(--lg-shadow-md),
    inset 0 1px 0 var(--lg-specular-light),  /* top specular */
    inset 0 -1px 0 rgba(0,0,0,0.06);          /* subtle bottom shadow */

  border-radius: var(--lg-radius-md);

  /* Smooth transitions */
  transition:
    backdrop-filter var(--lg-duration) var(--lg-ease),
    background      var(--lg-duration) var(--lg-ease),
    box-shadow      var(--lg-duration) var(--lg-ease),
    transform       var(--lg-duration) var(--lg-ease);
}

/* Dark mode */
@media (prefers-color-scheme: dark) {
  .liquid-glass {
    background: var(--lg-surface-dark);
    border-color: var(--lg-border-dark);
    box-shadow:
      var(--lg-shadow-md),
      inset 0 1px 0 var(--lg-specular-dark),
      inset 0 -1px 0 rgba(0,0,0,0.20);
  }
}

/* Respect reduced motion */
@media (prefers-reduced-motion: reduce) {
  .liquid-glass {
    transition: none;
  }
}
```

---

## Component Patterns

### Card

```html
<div class="lg-card">
  <h2>Title</h2>
  <p>Content goes here.</p>
</div>
```

```css
.lg-card {
  composes: liquid-glass; /* or extend the base class */
  padding: 24px 28px;
  border-radius: var(--lg-radius-lg);
  max-width: 400px;
}

.lg-card:hover {
  transform: translateY(-2px) scale(1.005);
  box-shadow: var(--lg-shadow-lg), inset 0 1px 0 var(--lg-specular-light);
}
```

---

### Button

```html
<button class="lg-button">Get Started</button>
```

```css
.lg-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 28px;
  border-radius: var(--lg-radius-pill);
  border: 1px solid var(--lg-border-light);
  background: var(--lg-surface-light);
  backdrop-filter: blur(var(--lg-blur)) saturate(var(--lg-saturate));
  -webkit-backdrop-filter: blur(var(--lg-blur)) saturate(var(--lg-saturate));
  box-shadow:
    var(--lg-shadow-sm),
    inset 0 1px 0 var(--lg-specular-light);
  font-size: 15px;
  font-weight: 590;               /* SF Pro "semibold" weight */
  letter-spacing: -0.01em;
  color: inherit;
  cursor: pointer;
  transition: transform var(--lg-duration) var(--lg-ease),
              box-shadow var(--lg-duration) var(--lg-ease);
}

.lg-button:hover {
  transform: scale(1.04);
  box-shadow: var(--lg-shadow-md), inset 0 1px 0 var(--lg-specular-light);
}

.lg-button:active {
  transform: scale(0.97);
  transition-duration: 100ms;
}
```

---

### Navigation Bar / Tab Bar

```html
<nav class="lg-navbar">
  <a class="lg-nav-item active" href="#">Home</a>
  <a class="lg-nav-item" href="#">Library</a>
  <a class="lg-nav-item" href="#">Search</a>
</nav>
```

```css
.lg-navbar {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 8px;
  border-radius: var(--lg-radius-pill);
  border: 1px solid var(--lg-border-light);
  background: var(--lg-surface-light);
  backdrop-filter: blur(var(--lg-blur)) saturate(var(--lg-saturate));
  -webkit-backdrop-filter: blur(var(--lg-blur)) saturate(var(--lg-saturate));
  box-shadow: var(--lg-shadow-md), inset 0 1px 0 var(--lg-specular-light);
}

.lg-nav-item {
  padding: 8px 18px;
  border-radius: var(--lg-radius-pill);
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  color: inherit;
  transition: background var(--lg-duration) var(--lg-ease);
}

.lg-nav-item.active,
.lg-nav-item:hover {
  background: rgba(255, 255, 255, 0.45);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), 0 1px 4px rgba(0,0,0,0.1);
}
```

---

### Modal / Sheet

```html
<div class="lg-modal" role="dialog" aria-modal="true">
  <div class="lg-modal-header">
    <h2>Sheet Title</h2>
    <button class="lg-close-btn" aria-label="Close">✕</button>
  </div>
  <div class="lg-modal-body">
    <!-- content -->
  </div>
</div>
```

```css
.lg-modal {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: min(480px, 96vw);
  background: var(--lg-surface-light);
  backdrop-filter: blur(40px) saturate(180%) brightness(1.08);
  -webkit-backdrop-filter: blur(40px) saturate(180%) brightness(1.08);
  border: 1px solid var(--lg-border-light);
  border-bottom: none;
  border-radius: var(--lg-radius-lg) var(--lg-radius-lg) 0 0;
  box-shadow: var(--lg-shadow-lg), inset 0 1px 0 var(--lg-specular-light);
  padding: 24px;
  animation: lg-slide-up var(--lg-duration) var(--lg-ease);
}

@keyframes lg-slide-up {
  from { transform: translateX(-50%) translateY(100%); }
  to   { transform: translateX(-50%) translateY(0); }
}
```

---

### Input Field

```html
<input class="lg-input" type="text" placeholder="Search…" />
```

```css
.lg-input {
  width: 100%;
  padding: 12px 16px;
  border-radius: var(--lg-radius-sm);
  border: 1px solid var(--lg-border-light);
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(16px) saturate(140%);
  -webkit-backdrop-filter: blur(16px) saturate(140%);
  box-shadow: inset 0 1px 4px rgba(0,0,0,0.06), inset 0 0 0 1px rgba(255,255,255,0.4);
  font-size: 15px;
  outline: none;
  transition: box-shadow var(--lg-duration) var(--lg-ease);
}

.lg-input:focus {
  box-shadow:
    inset 0 1px 4px rgba(0,0,0,0.08),
    0 0 0 3px rgba(0, 122, 255, 0.30),   /* iOS blue focus ring */
    inset 0 0 0 1px rgba(255,255,255,0.6);
}
```

---

### Badge / Chip / Pill

```html
<span class="lg-badge">New</span>
```

```css
.lg-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: var(--lg-radius-pill);
  border: 1px solid var(--lg-border-light);
  background: rgba(255, 255, 255, 0.32);
  backdrop-filter: blur(12px) saturate(140%);
  -webkit-backdrop-filter: blur(12px) saturate(140%);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.80);
}
```

---

## SVG Refraction Layer (Advanced)

For a more authentic refraction/distortion effect, layer an SVG displacement filter beneath the CSS blur:

```html
<!-- Put this anywhere in the document once -->
<svg style="display:none" xmlns="http://www.w3.org/2000/svg">
  <defs>
    <filter id="lg-refract">
      <feTurbulence
        type="fractalNoise"
        baseFrequency="0.012 0.018"
        numOctaves="3"
        seed="42"
        result="noise" />
      <feDisplacementMap
        in="SourceGraphic"
        in2="noise"
        scale="8"
        xChannelSelector="R"
        yChannelSelector="G"
        result="displaced" />
      <feGaussianBlur stdDeviation="0.5" />
    </filter>
  </defs>
</svg>
```

Apply it to an element's `::before` pseudo-element:

```css
.lg-refract::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  filter: url(#lg-refract);
  opacity: 0.35;
  pointer-events: none;
  z-index: 0;
}
```

---

## Animation Guidelines

| Interaction | Duration | Easing |
|---|---|---|
| Hover scale | 200–280ms | ease-out |
| Press / tap | 90–120ms | ease-in |
| Entry (slide/fade) | 280–360ms | `cubic-bezier(0.25,0.46,0.45,0.94)` |
| Exit | 200ms | ease-in |
| Blur morph | 320ms | ease-in-out |

Always include `@media (prefers-reduced-motion: reduce)` to disable or reduce animations.

---

## Tailwind CSS Utility Mapping

If the project uses Tailwind, map the design tokens like this:

```js
// tailwind.config.js
module.exports = {
  theme: {
    extend: {
      backdropBlur: { lg: '24px' },
      backdropSaturate: { lg: '160%' },
      borderRadius: {
        'lg-sm':   '12px',
        'lg-md':   '20px',
        'lg-lg':   '32px',
        'lg-pill': '9999px',
      },
      boxShadow: {
        'lg-sm': '0 2px 8px rgba(0,0,0,0.10), 0 1px 2px rgba(0,0,0,0.08)',
        'lg-md': '0 8px 32px rgba(0,0,0,0.18), 0 2px 8px rgba(0,0,0,0.10)',
        'lg-lg': '0 20px 60px rgba(0,0,0,0.22), 0 4px 16px rgba(0,0,0,0.12)',
      },
    },
  },
}
```

---

## Conversion Checklist

When converting an existing component to Liquid Glass:

1. **Background** — Replace solid colors with `rgba` + `backdrop-filter: blur()`
2. **Border** — Swap to `1px solid rgba(255,255,255,0.6–0.8)` (light) or `0.12–0.18` (dark)
3. **Shadow** — Use layered `box-shadow` with `inset` specular highlight on top edge
4. **Border radius** — Round up to `--lg-radius-md` (20px) or `--lg-radius-lg` (32px)
5. **Saturation** — Add `saturate(150–180%)` in `backdrop-filter` to pull ambient color
6. **Brightness** — Add `brightness(1.04–1.08)` for subtle light transmission effect
7. **Transitions** — Add smooth transitions for hover/focus states
8. **Dark mode** — Adjust surface opacity and specular intensity for dark backgrounds
9. **Fallback** — Provide a frosted `background: rgba(…)` for browsers without `backdrop-filter`
10. **Reduced motion** — Disable transforms/blur transitions when `prefers-reduced-motion: reduce`

---

## Browser Support Notes

- `backdrop-filter` requires `-webkit-backdrop-filter` prefix for Safari
- Firefox has limited `backdrop-filter` support — provide a solid semi-transparent fallback:

```css
@supports not (backdrop-filter: blur(1px)) {
  .liquid-glass {
    background: rgba(240, 240, 245, 0.85);
  }
}
```

---

## Typography on Glass

- Use system fonts: `-apple-system, BlinkMacSystemFont, "SF Pro Display", "Segoe UI", sans-serif`
- Font weight `590` (SF Pro semibold) for headings, `400–450` for body
- Add `text-shadow: 0 1px 2px rgba(0,0,0,0.08)` on dark glass for legibility
- Maintain WCAG AA contrast — glass layers must not drop text contrast below 4.5:1
