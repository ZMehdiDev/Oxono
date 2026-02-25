# Oxono

> A JavaFX implementation of the Oxono board game, built as a showcase of clean software architecture in Java — featuring the Command pattern, pluggable AI strategies, full undo/redo support, and a polished GUI.

---

## Table of Contents

1. [Quick Start](#quick-start)
2. [About](#about)
3. [How to Play](#how-to-play)
4. [Features](#features)
5. [Tech Stack](#tech-stack)
6. [Project Structure](#project-structure)
7. [Run Locally](#run-locally)
8. [Screenshots](#screenshots)
9. [Documentation](#documentation)
10. [Testing](#testing)
11. [Notes](#notes)

---

## Quick Start

> Requires **Java 21** and **Apache Maven 3.8+**.

```bash
cd projects/Oxono/OxonoV2
mvn test        # run unit tests
mvn javafx:run  # launch the JavaFX application
```

See the [Screenshots](#screenshots) section for a quick visual overview.

---

## About

**Oxono** is a two-player strategy board game where the goal is to align four tokens of the same **color** or the same **symbol** (X or O). Each turn, a player moves a totem along a row or column, then places a matching token on an adjacent cell.

**Context:** University project (HE2B ESI) — graded **19/20**.

This project demonstrates:
- Clean **MVC-like architecture** with well-separated model, view, and controller layers
- The **Command pattern** for fully reversible game actions (undo / redo)
- The **Strategy pattern** for pluggable AI opponents
- A responsive **JavaFX GUI** alongside a lightweight **console interface**
- **JUnit 5** unit tests covering the core game facade

---

## How to Play

- The board is a square grid (4×4 to 8×8). Two totems — **X** and **O** — start at the centre.
- On your turn, pick a totem and **slide it** along its current row or column to any reachable free cell.
- Then **place a matching token** (same symbol as the totem you moved) on a free cell adjacent to the totem's new position.
- If the totem is completely surrounded (enclave), you may place the token on **any** free cell on the board.
- **Win** by aligning **four tokens** of the same **color** OR the same **symbol** in a row or column.
- The game ends in a **draw** when both players have no tokens left.

---

## Features

- **JavaFX graphical interface** — styled board with token highlights, info panel, and action log
- **Console interface** — playable from the terminal via `ConsoleMain` / `ConsoleUI`
- **Command pattern** — every game action (`MoveTotemCommand`, `PlaceTokenCommand`, `TurnCommand`) is encapsulated and reversible
- **Undo / Redo** — full multi-step undo and redo powered by `CommandManager` and `UndoToken` tokens
- **AI opponents** — two strategies available: `RandomStrategy` (random legal move) and `Level1Strategy` (detects and plays winning moves)
- **Strategy factory** — `StrategyFactory` + `StrategyLevel` decouple AI selection from game logic
- **Turn phase enforcement** — the model enforces a strict phase machine (`NEED_MOVE → NEED_PLACE → NEED_NEXT_TURN`) to prevent illegal sequences
- **Observer notifications** — `PropertyChangeSupport` keeps the UI in sync without tight coupling
- **Configurable board size** — boards from 4×4 up to 8×8
- **Unit-tested facade** — `OxonoGameTest` covers the full turn cycle, undo, resign, and token-count invariants

---

## Tech Stack

| Layer        | Technology              |
|--------------|-------------------------|
| Language     | Java 21                 |
| GUI          | JavaFX 21               |
| Build tool   | Apache Maven            |
| Unit testing | JUnit Jupiter 5.10.0    |

---

## Project Structure

The Maven project lives under `projects/Oxono/OxonoV2/`.

```
projects/Oxono/OxonoV2/src/main/java/oxonoV2_g62761/
│
├── view/                  # JavaFX views (FXMain, GameView, BoardView, MenuView, …)
├── controller/            # JavaFX controllers + FXRouter for scene navigation
├── command/               # Command pattern (MoveTotemCommand, PlaceTokenCommand,
│                          #   TurnCommand, CommandManager, Command interface)
├── model/
│   ├── api/               # Public interfaces (GamePort, UndoToken)
│   ├── core/              # Domain entities (Board, Token, Totem, Player, Position, …)
│   ├── facade/            # OxonoGame — main game facade wiring all rules together
│   └── ia/                # AI strategies (RandomStrategy, Level1Strategy,
│                          #   StrategyFactory, StrategyLevel, MoveStrategy interface)
├── console/               # Console UI (ConsoleUI, ConsoleColors)
└── ConsoleMain.java       # Console entry point
```

---

## Run Locally

### Requirements

- **Java 21** (as declared in `pom.xml`)
- **Apache Maven 3.8+**

### Option 1 — IntelliJ IDEA (recommended)

1. Open IntelliJ IDEA → **File › Open**
2. Select the folder `projects/Oxono/OxonoV2`
3. IntelliJ will detect `pom.xml` and import the Maven project automatically
4. Run `oxonoV2_g62761.view.FXMain` as the main class

### Option 2 — Terminal (Maven)

```bash
# Navigate to the Maven project root
cd projects/Oxono/OxonoV2

# Compile and run all unit tests
mvn test

# Package the project (produces a JAR in target/)
mvn package

# Launch the JavaFX application (requires javafx-maven-plugin in pom.xml)
mvn javafx:run
```

> The `javafx-maven-plugin` (version 0.0.8) is configured in `pom.xml` with
> `mainClass = oxonoV2_g62761.view.FXMain`, so `mvn javafx:run` should work out of the box.

---

## Screenshots

*UI is intentionally minimal (university project); focus was on architecture, rules engine, and reversibility (undo/redo).*

| Menu | Game board | Victory |
|------|------------|---------|
| ![Menu](screenshots/menu.png) | ![Game](screenshots/game.png) | ![Victory](screenshots/victory.png) |

---

## Documentation

Javadoc has been pre-generated and is available as static HTML:
[Open Javadoc](projects/OxonoJavaDoc/index.html)

To browse it, open that file directly in any web browser:

```bash
# macOS / Linux
open projects/OxonoJavaDoc/index.html

# Windows
start projects/OxonoJavaDoc/index.html
```

An architecture diagram is also available at the repository root: [Architecture diagram](Blank%20diagram.svg).

---

## Testing

Unit tests are located in:

```
projects/Oxono/OxonoV2/src/test/java/oxonoV2_g62761/model/facade/OxonoGameTest.java
```

Run them with:

```bash
cd projects/Oxono/OxonoV2
mvn test
```

**What is covered:**

- Initial game state consistency
- Full turn cycle: `moveTotem → placeToken → nextTurn`
- Phase enforcement (illegal actions throw the correct exceptions)
- Undo / redo: `removeToken`, `undoMoveTotem`, `previousTurn`
- Resign flow and winner assignment
- AI flag (`isVsAI`) and `setBlackAI` guard after game start
- Token-count invariants across place and remove operations
- `PropertyChangeListener` notifications for every model event

---

## Notes

- **IDE files** — avoid committing `.idea/` folders and `*.iml` files in public repositories. Add them to `.gitignore` for a cleaner, IDE-agnostic project.
- **Maven project root** — the buildable project is not at the repository root but under `projects/Oxono/OxonoV2/`. Always `cd` into that directory before running any `mvn` command.
- **Console mode** — run `oxonoV2_g62761.ConsoleMain` directly from your IDE. Packaging a standalone runnable JAR for console mode is not configured by default.
