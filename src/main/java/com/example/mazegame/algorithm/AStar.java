package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

public class AStar implements SearchAlgorithm {
    public String name() {
        return "A*";
    }

    public String description() {
        return "A*: uses path cost plus Manhattan distance; generally a strong choice for this grid.";
    }

    public SearchResult search(Maze maze, int sr, int sc, int gr, int gc) {
        var start = new Maze.Position(sr, sc);
        var goal = new Maze.Position(gr, gc);
        Map<Maze.Position, Integer> g = new HashMap<>();
        Map<Maze.Position, Maze.Position> parent = new HashMap<>();
        Set<Maze.Position> closed = new HashSet<>();
         List<Maze.Position> explored = new ArrayList<>();
        PriorityQueue<Maze.Position> open = new PriorityQueue<>(
                Comparator.comparingInt(p -> g.getOrDefault(p, Integer.MAX_VALUE) + PathSupport.heuristic(p, goal)));
        g.put(start, 0);
        open.add(start);
        while (!open.isEmpty()) {
            var p = open.poll();
            if (!closed.add(p))
                continue;
            if (p.equals(goal))
                return new SearchResult(PathSupport.reconstruct(parent, goal), explored.size(), true , explored);
            for (var n : PathSupport.neighbors(maze, p)) {
                int tentative = g.get(p) + maze.movementCost(n);
                if (tentative < g.getOrDefault(n, Integer.MAX_VALUE)) {
                    g.put(n, tentative);
                    parent.put(n, p);
                    closed.remove(n);
                    open.add(n);
                }
            }
        }
        return new SearchResult(List.of(), explored.size(), false, explored);
    }
}
