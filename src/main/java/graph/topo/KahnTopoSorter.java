package graph.topo;

import graph.util.*;
import java.util.*;

/**
 * Topological sorting using Kahn's algorithm
 */
public class KahnTopoSorter {

    /** Return topological order of DAG */
    public List<Integer> topologicalSort(Graph g, SimpleMetrics metrics) {
        int[] indeg = new int[g.n];
        for (int u = 0; u < g.n; u++)
            for (Graph.Edge e : g.getNeighbors(u))
                indeg[e.to]++; // calculate in-degree

        Queue<Integer> q = new LinkedList<>();
        for (int i = 0; i < g.n; i++)
            if (indeg[i] == 0) q.add(i); // push nodes with zero indegree

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            metrics.inc("pops"); // count pops
            for (Graph.Edge e : g.getNeighbors(u)) {
                indeg[e.to]--;
                if (indeg[e.to] == 0) {
                    q.add(e.to);
                    metrics.inc("pushes"); // count pushes
                }
            }
        }
        return order;
    }
}
