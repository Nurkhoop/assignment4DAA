import graph.util.*;
import graph.dagsp.*;
import graph.topo.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;


public class DagShortestPathTest {

    @Test
    public void testShortestPathSimple() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,2);
        g.addEdge(1,2,3);
        g.addEdge(0,2,10);
        g.addEdge(2,3,1);


        SimpleMetrics mTopo = new SimpleMetrics();
        mTopo.start();
        List<Integer> topo = new KahnTopoSorter().topologicalSort(g, mTopo);
        mTopo.stop();

        DagShortestPath dsp = new DagShortestPath();
        SimpleMetrics mSp = new SimpleMetrics();
        DagShortestPath.PathResult res = dsp.shortestPath(g, 0, topo, mSp);

        assertEquals(0, res.dist[0]);
        assertEquals(2, res.dist[1]);
        assertEquals(5, res.dist[2]);
        assertEquals(6, res.dist[3]);

        List<Integer> path = dsp.reconstructPath(res.parent, 0, 3);
        assertEquals(Arrays.asList(0,1,2,3), path);
    }

    @Test
    public void testLongestPathSimple() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,2);
        g.addEdge(1,2,3);
        g.addEdge(2,3,4);

        SimpleMetrics mTopo = new SimpleMetrics();
        mTopo.start();
        List<Integer> topo = new KahnTopoSorter().topologicalSort(g, mTopo);
        mTopo.stop();

        DagShortestPath dsp = new DagShortestPath();
        SimpleMetrics mLp = new SimpleMetrics();
        DagShortestPath.PathResult res = dsp.longestPath(g, 0, topo, mLp);

        assertEquals(9, res.dist[3], "Longest path 0->3 should be 2+3+4=9");
    }

    @Test
    public void testUnreachableNodes() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,1);

        SimpleMetrics mTopo = new SimpleMetrics();
        mTopo.start();
        List<Integer> topo = new KahnTopoSorter().topologicalSort(g, mTopo);
        mTopo.stop();

        DagShortestPath dsp = new DagShortestPath();
        SimpleMetrics mSp = new SimpleMetrics();
        DagShortestPath.PathResult res = dsp.shortestPath(g, 0, topo, mSp);

        int INF = 1_000_000_000;
        assertEquals(0, res.dist[0]);
        assertEquals(1, res.dist[1]);
        assertEquals(INF, res.dist[2], "Unreachable node should have INF distance");
        assertEquals(INF, res.dist[3], "Unreachable node should have INF distance");
    }
}
