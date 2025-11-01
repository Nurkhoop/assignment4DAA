import graph.util.*;
import graph.scc.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class TarjanSCCTest {

    @Test
    public void testAcyclicEachNodeOwnSCC() {
        Graph g = new Graph(3, true);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);

        SimpleMetrics m = new SimpleMetrics();
        m.start();
        TarjanSCC tarjan = new TarjanSCC(g, m);
        List<List<Integer>> comps = tarjan.run();
        m.stop();

        // In DAG each vertex should be its own SCC => count == n
        assertEquals(3, comps.size(), "DAG: each node should be its own SCC");
        // checks metrics were incremented (basic sanity)
        assertTrue(m.getCount("DFS_calls") >= 1, "DFS_calls should be counted");
    }

    @Test
    public void testSingleCycleAllNodesOneSCC() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,3,1);
        g.addEdge(3,0,1);

        SimpleMetrics m = new SimpleMetrics();
        m.start();
        TarjanSCC tarjan = new TarjanSCC(g, m);
        List<List<Integer>> comps = tarjan.run();
        m.stop();

        assertEquals(1, comps.size(), "Single cycle should produce 1 SCC");
        assertEquals(4, comps.get(0).size(), "SCC should contain all vertices");
    }

    @Test
    public void testMultipleSCCsDetected() {
        // Two cycles disconnected
        Graph g = new Graph(6, true);
        g.addEdge(0,1,1); g.addEdge(1,0,1); // SCC A (0,1)
        g.addEdge(2,3,1); g.addEdge(3,2,1); // SCC B (2,3)
        g.addEdge(4,5,1); // edge, singletons

        SimpleMetrics m = new SimpleMetrics();
        m.start();
        TarjanSCC tarjan = new TarjanSCC(g, m);
        List<List<Integer>> comps = tarjan.run();
        m.stop();

        assertTrue(comps.size() >= 3, "Should detect multiple SCCs");
        boolean same = false;
        for (List<Integer> c : comps) {
            if (c.contains(0) && c.contains(1)) { same = true; break; }
        }
        assertTrue(same, "0 and 1 should be in the same SCC");
    }
}
