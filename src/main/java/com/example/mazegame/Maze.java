package com.example.mazegame;

import java.util.*;

public class Maze {
    public enum Tile { WALL, FLOOR, DOOR, TRAP, TREASURE, EXIT }
    public record Position(int row, int col) {}

    private final Tile[][] cells;
    private final int rows;
    private final int cols;

    public Maze(Tile[][] cells) {
        this.cells = cells;
        this.rows = cells.length;
        this.cols = cells[0].length;
    }

    public int rows() { return rows; }
    public int cols() { return cols; }
    public Tile tileAt(int r, int c) { return cells[r][c]; }

    public boolean isWalkable(int r, int c) {
        return r >= 0 && c >= 0 && r < rows && c < cols && cells[r][c] != Tile.WALL;
    }

    public int movementCost(Position p) {
        Tile t = cells[p.row()][p.col()];
        if (t == Tile.TRAP) return 6;
        if (t == Tile.DOOR) return 2;
        return 1;
    }

    public void collect(Position p) {
        collect(p.row(), p.col());
    }

    public void collect(int r, int c) {
        if (cells[r][c] == Tile.TREASURE) {
            cells[r][c] = Tile.FLOOR;
        }
    }

    public static Maze sample() {
        return randomMaze(11, 13);
    }

    public static Maze randomMaze(int rows, int cols) {
        if (rows % 2 == 0) rows++;
        if (cols % 2 == 0) cols++;

        Tile[][] grid = new Tile[rows][cols];
        for (int r = 0; r < rows; r++) {
            Arrays.fill(grid[r], Tile.WALL);
        }

        Random rand = new Random();
        carve(grid, 1, 1, rand);

        // Add extra loops so algorithms have multiple paths to compare
        for (int i = 0; i < (rows * cols) / 15; i++) {
            int r = 1 + rand.nextInt(rows - 2);
            int c = 1 + rand.nextInt(cols - 2);
            if (grid[r][c] == Tile.WALL) {
                grid[r][c] = Tile.FLOOR;
            }
        }

        // Gather all open floor tiles except start (1, 1)
        List<Position> openTiles = new ArrayList<>();
        for (int r = 1; r < rows - 1; r++) {
            for (int c = 1; c < cols - 1; c++) {
                if (grid[r][c] == Tile.FLOOR && !(r == 1 && c == 1)) {
                    openTiles.add(new Position(r, c));
                }
            }
        }

        Collections.shuffle(openTiles, rand);

        // Place Exit at the furthest open tile toward bottom-right
        Position exitPos = openTiles.stream()
                .max(Comparator.comparingInt(p -> p.row() + p.col()))
                .orElse(openTiles.get(0));
        grid[exitPos.row()][exitPos.col()] = Tile.EXIT;
        openTiles.remove(exitPos);

        // Place Treasures, Traps, and Doors
        int idx = 0;
        for (int i = 0; i < 3 && idx < openTiles.size(); i++, idx++) {
            Position p = openTiles.get(idx);
            grid[p.row()][p.col()] = Tile.TREASURE;
        }
        for (int i = 0; i < 3 && idx < openTiles.size(); i++, idx++) {
            Position p = openTiles.get(idx);
            grid[p.row()][p.col()] = Tile.TRAP;
        }
        for (int i = 0; i < 4 && idx < openTiles.size(); i++, idx++) {
            Position p = openTiles.get(idx);
            grid[p.row()][p.col()] = Tile.DOOR;
        }

        return new Maze(grid);
    }

    private static void carve(Tile[][] grid, int r, int c, Random rand) {
        grid[r][c] = Tile.FLOOR;

        List<Position> steps = new ArrayList<>(List.of(
            new Position(-2, 0),
            new Position(2, 0),
            new Position(0, -2),
            new Position(0, 2)
        ));
        Collections.shuffle(steps, rand);

        for (Position step : steps) {
            int nr = r + step.row();
            int nc = c + step.col();
            if (nr > 0 && nr < grid.length - 1 && nc > 0 && nc < grid[0].length - 1 && grid[nr][nc] == Tile.WALL) {
                grid[r + step.row() / 2][c + step.col() / 2] = Tile.FLOOR;
                carve(grid, nr, nc, rand);
            }
        }
    }
}