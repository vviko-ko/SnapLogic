# Snap Logic Web Studio

This directory contains the standalone web application for the **Python Logic Visualizer Studio**.

## Files

- `index.html`: Main HTML layout containing the palette, workspace canvas, code generator, variable inspector, and console.
- `styles.css`: CSS design system featuring `#fffffc` background and `#a0c4ff` pastel accent styling.
- `app.js`: Client-side logic engine for block rendering, drag-and-drop management, Python code synthesis, and step-by-step program execution.
- `favicon.svg`: Vector SVG logo and tab favicon.

## Running Locally

To serve the web studio locally:

```bash
python -m http.server 8080
```

Then visit `http://localhost:8080` in your web browser.
