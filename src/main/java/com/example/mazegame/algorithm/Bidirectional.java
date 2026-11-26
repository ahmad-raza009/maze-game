package com.example.mazegame.algorithm;

import com.example.mazegame.Maze;
import java.util.*;

public class Bidirectional implements SearchAlgorithm {
    public String name() { return "Bidirectional BFS"; }
    public String description() { return "Expands BFS frontiers from the player and exit until they meet."; }
    public SearchResult search(Maze maze,int sr,int sc,int gr,int gc){
        var start=new Maze.Position(sr,sc); var goal=new Maze.Position(gr,gc);
        if(start.equals(goal)) return new SearchResult(List.of(start),1,true);
        Set<Maze.Position> a=new LinkedHashSet<>(), b=new LinkedHashSet<>();
        Map<Maze.Position,Maze.Position> pa=new HashMap<>(), pb=new HashMap<>();
        a.add(start); b.add(goal); int visited=2;
        while(!a.isEmpty()&&!b.isEmpty()){
            boolean fromStart=a.size()<=b.size();
            Set<Maze.Position> frontier=fromStart?a:b, other=fromStart?b:a;
            Set<Maze.Position> next=new LinkedHashSet<>();
            for(var p:frontier){
                for(var n:PathSupport.neighbors(maze,p)){
                    if((fromStart?pa:pb).containsKey(n) || (fromStart?a:b).contains(n)) continue;
                    (fromStart?pa:pb).put(n,p); visited++;
                    if(other.contains(n)){
                        // pa always links discovered cells back toward the start;
                        // pb always links discovered cells back toward the goal.
                        List<Maze.Position> path = PathSupport.reconstruct(pa, n);
                        Maze.Position cur = pb.get(n);
                        while (cur != null) {
                            path.add(cur);
                            cur = pb.get(cur);
                        }
                        return new SearchResult(path, visited, true);
                    }
                    next.add(n);
                }
            }
            if(fromStart)a=next; else b=next;
        }
        return new SearchResult(List.of(),visited,false);
    }
}
