# Game of Craps

A desktop Craps dice game built in Java with Swing and JUnit 5.

## Features
- Full Craps rules (come-out roll, point tracking, and win/loss states)
- Bankroll management and quick bet buttons (+$1 to +$500)
- Custom dice graphics drawn with Java `Graphics2D`
- Sound effects for rolling dice, winning, and losing (can be toggled on/off)
- Unit tests for the game logic using JUnit 5

## How to Run
1. Open the project folder in IntelliJ IDEA (or another Java IDE).
2. Make sure the working directory is set to the main project folder so the `sounds` folder loads properly.
3. Run `CrapsMain.java` inside `src/controller`.

## Project Folders
- `src/` - Main source code (`controller`, `model`, and `view` packages)
- `test/` - JUnit tests for `CrapsModel`
- `sounds/` - `.wav` sound files used in the game
