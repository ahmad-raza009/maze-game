package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;

public interface SearchAlgorithm {
    String name();
    SearchResult search(Maze maze, int startR, int startC, int goalR, int goalC);
    default String description() { return ""; }
}