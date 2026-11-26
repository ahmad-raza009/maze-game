# JavaFX Maze Game

A small JavaFX grid maze with manual keyboard/button movement and animated pathfinding.

## Features
- DFS, BFS, A*, Bidirectional BFS, and Greedy Best-First Search in a separate `algorithm` package.
- Walls, doors, traps, treasure, and exit.
- Score, elapsed time, move count, and explored-node count.
- Manual controls: arrow keys / WASD, on-screen arrows, and Reverse (returns to start).
- Select an algorithm and press **Solve maze** to animate its route. Best Algorithm currently selects A*.

## Requirements
- JDK 21 (or newer)
- Apache Maven 3.9+
- VS Code with the **Extension Pack for Java**

## Run in VS Code (Windows)
1. Install JDK 21. Download a JDK distribution such as Eclipse Temurin from https://adoptium.net/.
2. Install Apache Maven from https://maven.apache.org/download.cgi and add its `bin` directory to your Windows `PATH`.
3. Install Visual Studio Code from https://code.visualstudio.com/.
4. In VS Code, open Extensions (`Ctrl+Shift+X`) and install **Extension Pack for Java**.
5. Extract this project ZIP, then choose **File → Open Folder** and select `maze-game-javafx`.
6. Open VS Code's terminal (`Terminal → New Terminal`) and check:
   ```powershell
   java -version
   mvn -version
   ```
   Both commands should show installed versions. If not, restart VS Code after updating PATH.
7. From the project root (the folder containing `pom.xml`), run:
   ```powershell
   mvn clean javafx:run
   ```
8. To build without launching:
   ```powershell
   mvn clean package
   ```

## Run on macOS / Linux
Install JDK 21, Maven, VS Code, and the Extension Pack for Java. Open the project root in VS Code and run:
```bash
java -version
mvn -version
mvn clean javafx:run
```

## Controls and rules
- Move with arrow keys or WASD, or use the on-screen arrow buttons.
- Reverse returns the player to the starting tile.
- Treasure: +50 points; trap: −20 points; door: −2 points.
- Reach the green exit to finish. The timer starts when the app opens or when New game is pressed.

## Notes / extension ideas
- The sample maze is defined in `Maze.sample()` in `Maze.java`; `S` is the start, `E` the exit, `#` a wall, `D` a door, `T` a trap, and `X` treasure.
- The current Best Algorithm choice is A*. The search implementations return a route and explored-node count.
- The algorithms use four-directional movement. The manual Reverse control is a convenience action that returns to the start, not an extra graph edge.
