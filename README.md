# Java Chess

A simple desktop chess game for two people sharing a computer. Select a piece,
choose one of its highlighted legal destinations, and take turns playing on a
classic green-and-cream board.

![Java Chess desktop interface](docs/screenshot.png)

The project uses **Java and Swing**, with no external libraries, game engine,
or online services. Its small structure is designed to be understandable at
high-school programming level: a two-dimensional array represents the board,
one class handles the rules, and another handles the window.

## Features

- Local two-player chess with alternating turns.
- Legal-move highlighting and protection against leaving your king in check.
- Check, checkmate, and stalemate detection.
- Castling, en passant, and a choice of piece for pawn promotion.
- Coordinate labels, move history, and a new-game button.

This is a casual learning project. It does not include a computer opponent,
online play, clocks, saved games, or automatic draws for repetition, the
fifty-move rule, or insufficient material. Move history uses simple coordinate
pairs rather than standard algebraic notation.

## Run

Install **JDK 17 or newer** with `java` and `javac` on your PATH.
On Windows, double-click `run.bat`.

Alternatively, run these commands from the project directory:

```sh
mkdir out
javac -encoding UTF-8 -d out src/ChessGame.java src/ChessWindow.java
java -cp out ChessWindow
```

White moves first. Click a piece to select it, then click a highlighted square.
Click the selected piece again to cancel. Promotion opens a piece chooser.

## Project structure

```text
src/
  ChessGame.java       Board state and chess rules
  ChessWindow.java     Swing interface and application entry point
test/
  ChessGameTest.java   Standalone rule checks (no test library needed)
run.bat               Compile and launch on Windows
docs/screenshot.png   Screenshot of the running game
out/                  Generated class files, ignored by Git
```

## Check the rules

```sh
javac -encoding UTF-8 -d out src/ChessGame.java test/ChessGameTest.java
java -cp out ChessGameTest
```

## Project background

This is a new reconstruction inspired by an abandoned high-school Java chess
project. The old local folders retained only empty directories and zero-byte
files, so this implementation was rebuilt in December 2026 rather than
recovered from the original source. It preserves the educational scope of the
idea without claiming to be the original implementation.
