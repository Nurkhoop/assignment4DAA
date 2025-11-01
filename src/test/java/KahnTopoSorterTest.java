import graph.util.*;
import graph.topo.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class KahnTopoSorterTest {

    @Test
    public void testSimpleChainTopoOrder() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,3,1);

        SimpleMetrics m = new SimpleMetrics();
        m.start();
        KahnTopoSorter topo = new KahnTopoSorter();
        List<Integer> order = topo.topologicalSort(g, m);
        m.stop();

        assertEquals(4, order.size(), "Topo order should include all nodes for DAG");
        assertEquals(Arrays.asList(0,1,2,3), order, "Expected order 0,1,2,3");
    }

    @Test
    public void testTopoRespectsDependencies() {
        Graph g = new Graph(4, true);
        g.addEdge(0,2,1);
        g.addEdge(1,2,1);
        g.addEdge(2,3,1);

        SimpleMetrics m = new SimpleMetrics();
        m.start();
        List<Integer> order = new KahnTopoSorter().topologicalSort(g, m);
        m.stop();

        assertTrue(order.indexOf(0) < order.indexOf(2));
        assertTrue(order.indexOf(1) < order.indexOf(2));
    }

    @Test
    public void testCycleProducesIncompleteOrder() {
        Graph g = new Graph(3, true);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);

        SimpleMetrics m = new SimpleMetrics();
        m.start();
        List<Integer> order = new KahnTopoSorter().topologicalSort(g, m);
        m.stop();

        assertTrue(order.size() < 3, "Cycle should result in incomplete topo order");
    }
}
