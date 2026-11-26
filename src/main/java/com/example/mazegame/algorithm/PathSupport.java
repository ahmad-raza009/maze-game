package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

final class PathSupport {
    private PathSupport() {}
    static List<Maze.Position> neighbors(Maze maze, Maze.Position p) {
        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};
        List<Maze.Position> out = new ArrayList<>();
        for (int[] d : dirs) {
            int r = p.row() + d[0], c = p.col() + d[1];
            if (maze.isWalkable(r,c)) out.add(new Maze.Position(r,c));
        }
        return out;
    }
    static List<Maze.Position> reconstruct(Map<Maze.Position,Maze.Position> parent, Maze.Position end) {
        LinkedList<Maze.Position> path = new LinkedList<>();
        Maze.Position cur = end;
        while (cur != null) { path.addFirst(cur); cur = parent.get(cur); }
        return path;
    }
    static int heuristic(Maze.Position a, Maze.Position b) {
        return Math.abs(a.row()-b.row()) + Math.abs(a.col()-b.col());
    }
}
