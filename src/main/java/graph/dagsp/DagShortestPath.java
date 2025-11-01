package graph.dagsp;

import graph.util.*;
import java.util.*;

/**
 * Compute shortest and longest paths in a DAG
 */
public class DagShortestPath {

    /** Result of path calculation */
    public static class PathResult {
        public int[] dist; // distances
        public int[] parent; // parent nodes
        public PathResult(int[] dist, int[] parent) {
            this.dist = dist; this.parent = parent;
        }
    }

    /** Shortest path in DAG using topological order */
    public PathResult shortestPath(Graph g, int src, List<Integer> topo, SimpleMetrics metrics) {
        int INF = 1_000_000_000;
        int[] dist = new int[g.n];
        int[] parent = new int[g.n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[src] = 0;

        metrics.start();
        for (int u : topo) {
            if (dist[u] != INF) {
                for (Graph.Edge e : g.getNeighbors(u)) {
                    int v = e.to;
                    if (dist[v] > dist[u] + e.weight) {
                        dist[v] = dist[u] + e.weight;
                        parent[v] = u;
                        metrics.inc("relaxations");
                    }
                }
            }
        }
        metrics.stop();
        return new PathResult(dist, parent);
    }

    /** Longest path in DAG using topological order */
    public PathResult longestPath(Graph g, int src, List<Integer> topo, SimpleMetrics metrics) {
        int NEG_INF = Integer.MIN_VALUE / 4;
        int[] dist = new int[g.n];
        int[] parent = new int[g.n];
        Arrays.fill(dist, NEG_INF);
        Arrays.fill(parent, -1);
        dist[src] = 0;

        metrics.start();
        for (int u : topo) {
            if (dist[u] != NEG_INF) {
                for (Graph.Edge e : g.getNeighbors(u)) {
                    int v = e.to;
                    if (dist[v] < dist[u] + e.weight) {
                        dist[v] = dist[u] + e.weight;
                        parent[v] = u;
                        metrics.inc("relaxations");
                    }
                }
            }
        }
        metrics.stop();
        return new PathResult(dist, parent);
    }

    /** Reconstruct path from parent array */
    public List<Integer> reconstructPath(int[] parent, int src, int target) {
        LinkedList<Integer> path = new LinkedList<>();
        int cur = target;
        while (cur != -1 && cur != src) {
            path.addFirst(cur);
            cur = parent[cur];
        }
        if (cur == -1) return new ArrayList<>(); // path not found
        path.addFirst(src);
        return path;
    }
}
