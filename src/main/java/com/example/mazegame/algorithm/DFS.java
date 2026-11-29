package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

public class DFS implements SearchAlgorithm {
    public String name() {
        return "DFS";
    }

    public String description() {
        return "Depth-First Search: explores one branch deeply before backtracking.";
    }

    public SearchResult search(Maze maze, int sr, int sc, int gr, int gc) {
        var start = new Maze.Position(sr, sc);
        var goal = new Maze.Position(gr, gc);
        Deque<Maze.Position> stack = new ArrayDeque<>();
        Set<Maze.Position> seen = new HashSet<>();
        Map<Maze.Position, Maze.Position> parent = new HashMap<>();
         List<Maze.Position> explored = new ArrayList<>();
        stack.push(start);
        seen.add(start);
        while (!stack.isEmpty()) {
            var p = stack.pop();
            explored.add(p);
            if (p.equals(goal))
                return new SearchResult(PathSupport.reconstruct(parent, goal), explored.size(), true, explored);
            for (var n : PathSupport.neighbors(maze, p))
                if (seen.add(n)) {
                    parent.put(n, p);
                    stack.push(n);
                }
        }
        return new SearchResult(List.of(), explored.size(), false, explored);
    }
}
