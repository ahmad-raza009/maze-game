package com.example.mazegame;

import com.example.mazegame.algorithm.*;
import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.*;

public class Main extends Application {
    private static final int CELL = 38;
    private Maze maze;
    private int playerR = 1, playerC = 1, score = 0, moves = 0;
    private long startedAt;
    private boolean running = false, finished = false;
    private final GridPane board = new GridPane();
    private final Label scoreLabel = new Label();
    private final Label timeLabel = new Label();
    private final Label statusLabel = new Label("Collect treasure, avoid traps, reach the exit.");
    private final Label statsLabel = new Label("Moves: 0   Nodes: —");
    private final ComboBox<String> algorithmBox = new ComboBox<>();
    private final Map<String, SearchAlgorithm> algorithms = new LinkedHashMap<>();
    private final Set<Maze.Position> exploredCells = new HashSet<>();
    private final Set<Maze.Position> pathCells = new HashSet<>();
    private Timeline clock;

    @Override
    public void start(Stage stage) {
        algorithms.put("DFS", new DFS());
        algorithms.put("BFS", new BFS());
        algorithms.put("A*", new AStar());
        algorithms.put("Bidirectional BFS", new Bidirectional());
        algorithms.put("Greedy Best-First", new Greedy());

        maze = Maze.sample();
        startedAt = System.currentTimeMillis();

        board.setHgap(2);
        board.setVgap(2);
        board.setAlignment(Pos.CENTER);

        algorithmBox.getItems().addAll(algorithms.keySet());
        algorithmBox.getItems().add("Best Algorithm (A*)");
        algorithmBox.setValue("Best Algorithm (A*)");

        Button solve = new Button("▶ Solve maze");
        Button reset = new Button("↻ New game");
        solve.setOnAction(e -> solve());
        reset.setOnAction(e -> reset());

        Button up = new Button("↑");
        Button left = new Button("←");
        Button down = new Button("↓");
        Button right = new Button("→");
        Button reverse = new Button("Reverse");
        up.setOnAction(e -> move(-1, 0));
        left.setOnAction(e -> move(0, -1));
        down.setOnAction(e -> move(1, 0));
        right.setOnAction(e -> move(0, 1));
        reverse.setOnAction(e -> move(0, 0));

        HBox controls = new HBox(8, left, up, down, right, reverse);
        controls.setAlignment(Pos.CENTER);

        HBox actions = new HBox(10, new Label("Algorithm:"), algorithmBox, solve, reset);
        actions.setAlignment(Pos.CENTER);

        scoreLabel.setStyle("-fx-font-size:16px;-fx-font-weight:bold;");
        timeLabel.setStyle("-fx-font-size:16px;-fx-font-weight:bold;");
        HBox metrics = new HBox(28, scoreLabel, timeLabel, statsLabel);
        metrics.setAlignment(Pos.CENTER);

        Label title = new Label("MAZE / RUNNER");
        title.setStyle("-fx-font-size:24px;-fx-font-weight:800;-fx-text-fill:#172033;");
        Label legend = new Label("🟦 You   ⬛ Wall   🟨 Door   🟥 Trap   💎 Treasure   🟩 Exit   🟧 Explored");

        VBox top = new VBox(12, title, new Label("Find the exit. Maximize treasure points. Minimize your time."), actions, metrics);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(18));

        VBox bottom = new VBox(10, statusLabel, controls, legend);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(15));

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(board);
        root.setBottom(bottom);
        root.setStyle("-fx-background-color:#f4f6fb;");

        draw();

        Scene scene = new Scene(root, 820, 760);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.UP || e.getCode() == KeyCode.W) move(-1, 0);
            if (e.getCode() == KeyCode.DOWN || e.getCode() == KeyCode.S) move(1, 0);
            if (e.getCode() == KeyCode.LEFT || e.getCode() == KeyCode.A) move(0, -1);
            if (e.getCode() == KeyCode.RIGHT || e.getCode() == KeyCode.D) move(0, 1);
            if (e.getCode() == KeyCode.BACK_SPACE) move(0, 0);
        });

        stage.setTitle("JavaFX Maze Game");
        stage.setScene(scene);
        stage.setMinWidth(760);
        stage.setMinHeight(700);
        stage.show();

        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateMetrics()));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
        root.requestFocus();
    }

    private void draw() {
        board.getChildren().clear();
        for (int r = 0; r < maze.rows(); r++) {
            for (int c = 0; c < maze.cols(); c++) {
                Maze.Tile t = maze.tileAt(r, c);
                Maze.Position pos = new Maze.Position(r, c);
                StackPane cell = new StackPane();
                Rectangle bg = new Rectangle(CELL, CELL);
                bg.setArcWidth(7);
                bg.setArcHeight(7);

                String color = switch (t) {
                    case WALL -> "#202a3b";
                    case DOOR -> "#f3c969";
                    case TRAP -> "#ef7777";
                    case TREASURE -> "#d8c8ff";
                    case EXIT -> "#b8e6c7";
                    default -> "#ffffff";
                };

                // Highlight explored cells first, then override with final path cells
                if (t != Maze.Tile.WALL && t != Maze.Tile.EXIT) {
                    if (pathCells.contains(pos)) {
                        color = "#93c5fd"; // Blue for final route
                    } else if (exploredCells.contains(pos)) {
                        color = "#fde68a"; // Soft amber for algorithm exploration
                    }
                }

                bg.setFill(Color.web(color));
                bg.setStroke(Color.web("#dce2ec"));
                cell.getChildren().add(bg);

                String symbol = switch (t) {
                    case DOOR -> "▣";
                    case TRAP -> "▲";
                    case TREASURE -> "◆";
                    case EXIT -> "⚑";
                    default -> "";
                };
                if (r == playerR && c == playerC) {
                    symbol = "●";
                }

                Label label = new Label(symbol);
                label.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:#243047;");
                cell.getChildren().add(label);
                board.add(cell, c, r);
            }
        }
        updateMetrics();
    }

    private void move(int dr, int dc) {
        if (finished || running) return;
        int nr = playerR, nc = playerC;
        if (dr == 0 && dc == 0) {
            nr = 1;
            nc = 1;
        } else {
            nr += dr;
            nc += dc;
        }
        if (!maze.isWalkable(nr, nc)) {
            statusLabel.setText("Blocked! Choose an open neighboring cell.");
            return;
        }
        playerR = nr;
        playerC = nc;
        moves++;
        landOnTile();
        draw();
        if (maze.tileAt(playerR, playerC) == Maze.Tile.EXIT) {
            finish();
        }
    }

    private void landOnTile() {
        Maze.Tile t = maze.tileAt(playerR, playerC);
        if (t == Maze.Tile.TREASURE) {
            score += 50;
            maze.collect(playerR, playerC);
            statusLabel.setText("Treasure collected: +50 points!");
        } else if (t == Maze.Tile.TRAP) {
            score = Math.max(0, score - 20);
            statusLabel.setText("Trap! −20 points.");
        } else if (t == Maze.Tile.DOOR) {
            score = Math.max(0, score - 2);
            statusLabel.setText("Door crossed: −2 points (extra effort).");
        }
    }

    private Maze.Position findExit() {
        for (int r = 0; r < maze.rows(); r++) {
            for (int c = 0; c < maze.cols(); c++) {
                if (maze.tileAt(r, c) == Maze.Tile.EXIT) {
                    return new Maze.Position(r, c);
                }
            }
        }
        return new Maze.Position(maze.rows() - 2, maze.cols() - 2);
    }

    private void solve() {
        if (finished || running) return;
        SearchAlgorithm algorithm = algorithmBox.getValue().startsWith("Best")
                ? new AStar()
                : algorithms.get(algorithmBox.getValue());

        Maze.Position exitPos = findExit();
        SearchResult result = algorithm.search(maze, playerR, playerC, exitPos.row(), exitPos.col());

        if (!result.found()) {
            statusLabel.setText("No route found. Start a new game.");
            return;
        }

        exploredCells.clear();
        pathCells.clear();
        running = true;

        List<Maze.Position> explored = result.explored();
        List<Maze.Position> route = result.path();

        statusLabel.setText(algorithm.name() + " is exploring the maze...");

        // Stage 1: Animate the algorithm exploring nodes step-by-step
        Timeline exploreTimeline = new Timeline();
        int exploreDelayMs = 60; // Speed of exploration animation per node

        for (int i = 0; i < explored.size(); i++) {
            final Maze.Position p = explored.get(i);
            final int count = i + 1;
            exploreTimeline.getKeyFrames().add(new KeyFrame(Duration.millis((i + 1) * exploreDelayMs), e -> {
                exploredCells.add(p);
                statsLabel.setText("Moves: " + moves + "   Nodes: " + count);
                draw();
            }));
        }

        // Stage 2: Once exploration finishes, highlight the final path and move the agent
        exploreTimeline.setOnFinished(ev -> {
            pathCells.addAll(route);
statsLabel.setText("Moves: " + moves + "   Nodes: " + result.visitedNodes());
statusLabel.setText(algorithm.name() + " found the path! Moving agent to goal...");
draw();
Timeline moveTimeline = new Timeline();
for (int i = 1; i < route.size(); i++) {
final Maze.Position p = route.get(i);
moveTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(i * 200), e -> {
playerR = p.row();
playerC = p.col();
moves++;
landOnTile();
draw();
}));
}
moveTimeline.setOnFinished(e -> {
running = false;
if (maze.tileAt(playerR, playerC) == Maze.Tile.EXIT) {
finish();
} else {
statusLabel.setText("Route playback complete.");
}
});
moveTimeline.play();
});
exploreTimeline.play();
}
private void finish() {
finished = true;
long seconds = (System.currentTimeMillis() - startedAt) / 1000;
statusLabel.setText("🎉 Maze completed! Final score: " + score + " points in " + seconds + " seconds.");
updateMetrics();
}
private void reset() {
maze = Maze.sample();
playerR = 1;
playerC = 1;
score = 0;
moves = 0;
finished = false;
running = false;
exploredCells.clear();
pathCells.clear();
startedAt = System.currentTimeMillis();
statusLabel.setText("New maze ready. Collect treasure, avoid traps, reach the exit.");
draw();
}
private void updateMetrics() {
long sec = (System.currentTimeMillis() - startedAt) / 1000;
scoreLabel.setText("Score: " + score);
timeLabel.setText("Time: " + String.format("%02d:%02d", sec / 60, sec % 60));
if (statsLabel.getText().startsWith("Moves:")) {
statsLabel.setText("Moves: " + moves + "   Nodes: " +
(statsLabel.getText().contains("Nodes: —")
? "—"
: statsLabel.getText().substring(statsLabel.getText().lastIndexOf("Nodes: ") + 7)));
}
}
public static void main(String[] args) {
launch(args);
}
}