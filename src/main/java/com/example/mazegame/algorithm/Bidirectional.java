package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

public class Bidirectional implements SearchAlgorithm {
    public String name() {
        return "Bidirectional BFS";
    }

    public String description() {
        return "Expands BFS frontiers from the player and exit until they meet.";
    }

    public SearchResult search(Maze maze, int sr, int sc, int gr, int gc) {
        var start = new Maze.Position(sr, sc);
        var goal = new Maze.Position(gr, gc);
        if (start.equals(goal)) {
            return new SearchResult(List.of(start), 1, true, List.of(start));
        }

        Set<Maze.Position> a = new LinkedHashSet<>();
        Set<Maze.Position> b = new LinkedHashSet<>();
        Set<Maze.Position> seenA = new HashSet<>();
        Set<Maze.Position> seenB = new HashSet<>();
        Map<Maze.Position, Maze.Position> pa = new HashMap<>();
        Map<Maze.Position, Maze.Position> pb = new HashMap<>();
        List<Maze.Position> explored = new ArrayList<>();

        a.add(start);
        seenA.add(start);
        explored.add(start);

        b.add(goal);
        seenB.add(goal);
        explored.add(goal);

        while (!a.isEmpty() && !b.isEmpty()) {
            boolean fromStart = a.size() <= b.size();
            Set<Maze.Position> frontier = fromStart ? a : b;
            Set<Maze.Position> seenThis = fromStart ? seenA : seenB;
            Set<Maze.Position> seenOther = fromStart ? seenB : seenA;
            Map<Maze.Position, Maze.Position> parentThis = fromStart ? pa : pb;
            Set<Maze.Position> next = new LinkedHashSet<>();

            for (var p : frontier) {
                for (var n : PathSupport.neighbors(maze, p)) {
                    if (!seenThis.add(n)) {
                        continue;
                    }
                    parentThis.put(n, p);
                    explored.add(n);

                    if (seenOther.contains(n)) {
                        // Build path from start -> meeting point n
                        List<Maze.Position> path = new ArrayList<>(PathSupport.reconstruct(pa, n));
                        // Append path from n -> goal using pb
                        Maze.Position cur = pb.get(n);
                        while (cur != null) {
                            path.add(cur);
                            cur = pb.get(cur);
                        }
                        return new SearchResult(path, explored.size(), true, explored);
                    }
                    next.add(n);
                }
            }

            if (fromStart) {
                a = next;
            } else {
                b = next;
            }
        }

        return new SearchResult(List.of(), explored.size(), false, explored);
    }
}