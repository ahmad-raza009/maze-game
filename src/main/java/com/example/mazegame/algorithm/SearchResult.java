package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.List;

public record SearchResult(
    List<Maze.Position> path,
    int visitedNodes,
    boolean found,
    List<Maze.Position> explored
) {
    // Keeps existing 3-argument algorithm calls working
    public SearchResult(List<Maze.Position> path, int visitedNodes, boolean found) {
        this(path, visitedNodes, found, List.of());
    }
}