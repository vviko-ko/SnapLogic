# Snap Logic - Python Visualizer Studio

A modern, drag-and-drop educational interpreter that lets learners snap together visual logic blocks (`Variable`, `Print`, `If/Else`, `For Loop`) representing foundational Python programming concepts, view generated Python code in real time, and execute programs step-by-step with live variable inspection.

---

## Features

- 🧩 **Interactive Drag & Drop Canvas**: Intuitive block placement with nested loop/branch drop zones.
- 🐍 **Real-time Python Code Exporter**: Translates visual block arrangements into clean Python source code as you build.
- ⚡ **Step-by-Step Execution Engine**: Highlights actively executing blocks while outputting to the console.
- 📊 **Live Variable State Inspector**: Real-time table tracking all active variable values and types during runtime.
- 🎨 **Custom Soft Aesthetic**: Designed with an off-white `#fffffc` background and `#a0c4ff` pastel periwinkle accent styling.
- 🖼️ **Vector SVG Favicon & Branding**: Built-in visual identity ([web/favicon.svg](web/favicon.svg)).

---

## Quick Start

### 1. Web Interactive Studio (Recommended)

Run the lightweight Web Studio server from the project directory:

```bash
python -m http.server 8080 --directory web
```

Open your browser and navigate to:
[http://localhost:8080](http://localhost:8080)

### 2. JavaFX Desktop Application

```bash
# Compile and run the modular JavaFX application:
mvn javafx:run

# Run pure-Java unit tests:
mvn test
```

---

## Project Architecture

```
snaplogic/
├── pom.xml                               Maven build configuration
├── README.md                             Project documentation
├── src/                                  Java source code
│   ├── main/java/com/eduvis/blocks/
│   │   ├── Main.java                     JavaFX Application entry point
│   │   ├── model/                        Pure-Java block data models (UI-decoupled)
│   │   ├── engine/                       Pure-Java execution engine & evaluator
│   │   ├── ui/                           JavaFX views, controllers & DnD handlers
│   │   └── util/                         Block templates & factory utilities
│   └── test/java/com/eduvis/blocks/
│       └── engine/                       JUnit 5 engine tests
└── web/                                  Web Visualizer Studio
    ├── index.html                        Studio interface structure
    ├── styles.css                        Custom #fffffc / #a0c4ff design system
    ├── app.js                            JavaScript block runner & code generator
    └── favicon.svg                       Vector brand icon & logo
```

---

## Engine Design Principles

- **UI Decoupling**: The core `ExecutionEngine` and `BlockModel` data structures have zero dependencies on any UI framework. Output is streamed via a generic `Consumer<String>` callback interface.
- **Multi-Platform Support**: The clean engine architecture allows both the JavaFX desktop frontend and the HTML5/JS Web Studio frontend to share the same structural model representation.
