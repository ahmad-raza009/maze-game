package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.List;

public interface SearchAlgorithm {
    String name();
    SearchResult search(Maze maze, int startRow, int startCol, int goalRow, int goalCol);
    default String description() { return name(); }
}
