package graph.util;

import java.util.*;

/**
 * Simple graph representation using adjacency list.
 */
public class Graph {
    public int n; // number of vertices
    public boolean directed; // is the graph directed
    public Map<Integer, List<Edge>> adj = new HashMap<>(); // adjacency list

    /**
     * Edge representation with target node and weight
     */
    public static class Edge {
        public int to;
        public int weight;
        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    /**
     * Create a graph with n nodes and directed flag
     */
    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        for (int i = 0; i < n; i++) adj.put(i, new ArrayList<Edge>());
    }

    /**
     * Add edge from u to v with weight w
     * If graph is undirected, also add reverse edge
     */
    public void addEdge(int u, int v, int w) {
        adj.get(u).add(new Edge(v, w));
        if (!directed) adj.get(v).add(new Edge(u, w));
    }

    /**
     * Get all neighbors of a node
     */
    public List<Edge> getNeighbors(int u) {
        return adj.get(u);
    }
}
