package graph.scc;

import graph.util.*;
import java.util.*;

/**
 * Find Strongly Connected Components using Tarjan's algorithm
 */
public class TarjanSCC {
    private Graph g;
    private int time; // timestamp for DFS
    private int[] disc, low, comp;
    private boolean[] stackMember;
    private Stack<Integer> st;
    private List<List<Integer>> components;
    private SimpleMetrics metrics;

    public TarjanSCC(Graph g, SimpleMetrics metrics) {
        this.g = g;
        this.metrics = metrics;
        int n = g.n;
        disc = new int[n];
        low = new int[n];
        stackMember = new boolean[n];
        comp = new int[n];
        st = new Stack<>();
        components = new ArrayList<>();
        Arrays.fill(disc, -1);
        Arrays.fill(comp, -1);
    }

    /** Run Tarjan algorithm and return list of components */
    public List<List<Integer>> run() {
        for (int i = 0; i < g.n; i++) {
            if (disc[i] == -1) dfs(i);
        }
        return components;
    }

    /** DFS helper for Tarjan */
    private void dfs(int u) {
        metrics.inc("DFS_calls"); //count DFS calls
        disc[u] = low[u] = ++time;
        st.push(u);
        stackMember[u] = true;

        for (Graph.Edge e : g.getNeighbors(u)) {
            int v = e.to;
            metrics.inc("DFS_edges"); //count edges visited
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (stackMember[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        // if root of SCC
        if (low[u] == disc[u]) {
            List<Integer> compList = new ArrayList<>();
            while (true) {
                int v = st.pop();
                stackMember[v] = false;
                comp[v] = components.size(); //assign component ID
                compList.add(v);
                if (v == u) break;
            }
            components.add(compList);
        }
    }

    public int[] getCompIds() { return comp; }

    public int[] getCompSizes() {
        int k = components.size();
        int[] sizes = new int[k];
        for (int i = 0; i < k; i++) sizes[i] = components.get(i).size();
        return sizes;
    }
}
