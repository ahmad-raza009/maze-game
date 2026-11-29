package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

public class Greedy implements SearchAlgorithm {
    public String name() {
        return "Greedy Best-First";
    }

    public String description() {
        return "Greedy Best-First: prioritizes the cell closest to the exit by Manhattan distance.";
    }

    public SearchResult search(Maze maze, int sr, int sc, int gr, int gc) {
        var start = new Maze.Position(sr, sc);
        var goal = new Maze.Position(gr, gc);
        PriorityQueue<Maze.Position> open = new PriorityQueue<>(
                Comparator.comparingInt(p -> PathSupport.heuristic(p, goal)));
        Set<Maze.Position> seen = new HashSet<>();
        Map<Maze.Position, Maze.Position> parent = new HashMap<>();
         List<Maze.Position> explored = new ArrayList<>();
        open.add(start);
        seen.add(start);
        while (!open.isEmpty()) {
            var p = open.poll();
            explored.add(p);
            if (p.equals(goal))
                return new SearchResult(PathSupport.reconstruct(parent, goal), explored.size(), true, explored);
            for (var n : PathSupport.neighbors(maze, p))
                if (seen.add(n)) {
                    parent.put(n, p);
                    open.add(n);
                }
        }
        return new SearchResult(List.of(), explored.size(), false, explored);
    }
}
