package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

public class BFS implements SearchAlgorithm {
    public String name() {
        return "BFS";
    }

    public String description() {
        return "Breadth-First Search: finds a path with the fewest moves on an unweighted grid.";
    }

    public SearchResult search(Maze maze, int sr, int sc, int gr, int gc) {
        var start = new Maze.Position(sr, sc);
        var goal = new Maze.Position(gr, gc);
        Queue<Maze.Position> q = new ArrayDeque<>();
        Set<Maze.Position> seen = new HashSet<>();
        List<Maze.Position> explored = new ArrayList<>();
        Map<Maze.Position, Maze.Position> parent = new HashMap<>();
        q.add(start);
        seen.add(start);
        while (!q.isEmpty()) {
            var p = q.remove();
            explored.add(p);
            if (p.equals(goal))
                return new SearchResult(PathSupport.reconstruct(parent, goal), explored.size(), true, explored);
            for (var n : PathSupport.neighbors(maze, p))
                if (seen.add(n)) {
                    parent.put(n, p);
                    q.add(n);
                }
        }
        return new SearchResult(List.of(), explored.size(), false, explored);
    }
}
