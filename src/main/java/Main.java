import graph.util.*;
import graph.scc.*;
import graph.topo.*;
import graph.dagsp.*;

import java.io.*;
import java.util.*;
import org.json.*;

public class Main {
    public static void main(String[] args) throws Exception {

        File folder = new File("data");
        if (!folder.exists()) folder.mkdirs();

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            System.out.println("No input files in data/");
            return;
        }

        int fileIndex = 1;
        for (File f : files) {
            System.out.println(" Processing file: " + f.getName());

            String json = new String(java.nio.file.Files.readAllBytes(f.toPath()));
            JSONObject obj = new JSONObject(json);
            int n = obj.getInt("n");
            boolean directed = obj.getBoolean("directed");
            int src = obj.getInt("source");

            //build the graph
            Graph g = new Graph(n, directed);
            JSONArray edges = obj.getJSONArray("edges");
            for (int i = 0; i < edges.length(); i++) {
                JSONObject e = edges.getJSONObject(i);
                g.addEdge(e.getInt("u"), e.getInt("v"), e.getInt("w"));
            }

            //compute scc (Tarjan)
            SimpleMetrics m1 = new SimpleMetrics();
            TarjanSCC scc = new TarjanSCC(g, m1);
            m1.start();
            List<List<Integer>> comps = scc.run();
            m1.stop();

            //build condensation DAG from SCC
            Graph dag = new Graph(comps.size(), true);
            int[] cid = scc.getCompIds();
            Set<String> seenEdges = new HashSet<>();
            for (int u = 0; u < n; u++) {
                for (Graph.Edge e : g.getNeighbors(u)) {
                    if (cid[u] != cid[e.to]) { // only between different SCCs
                        String key = cid[u] + "->" + cid[e.to];
                        if (!seenEdges.contains(key)) {
                            dag.addEdge(cid[u], cid[e.to], e.weight);
                            seenEdges.add(key);
                        }
                    }
                }
            }

            //find DAG source node corresponding to original source
            int dagSource = -1;
            for (int i = 0; i < comps.size(); i++) {
                if (comps.get(i).contains(src)) {
                    dagSource = i;
                    break;
                }
            }
            if (dagSource == -1) dagSource = 0;

            //topological sort on DAG (Kahn)
            SimpleMetrics m2 = new SimpleMetrics();
            KahnTopoSorter topo = new KahnTopoSorter();
            m2.start();
            List<Integer> order = topo.topologicalSort(dag, m2);
            m2.stop();

            //expand DAG order to original vertices (derived order)
            List<Integer> derivedOrder = new ArrayList<>();
            for (int compId : order) {
                List<Integer> compList = comps.get(compId);
                for (int v : compList) derivedOrder.add(v);
            }

            //compute shortest and longest paths in DAG
            SimpleMetrics m3 = new SimpleMetrics();
            SimpleMetrics m4 = new SimpleMetrics();
            DagShortestPath dsp = new DagShortestPath();

            DagShortestPath.PathResult shortRes;
            DagShortestPath.PathResult longRes;

            if (dag.n > 0 && order != null && !order.isEmpty()) {
                shortRes = dsp.shortestPath(dag, dagSource, order, m3);
                longRes = dsp.longestPath(dag, dagSource, order, m4);
            } else {
                shortRes = new DagShortestPath.PathResult(new int[dag.n], new int[dag.n]);
                longRes = new DagShortestPath.PathResult(new int[dag.n], new int[dag.n]);
            }

            //reconstruct critical path from the longest path
            int criticalNode = -1;
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < longRes.dist.length; i++) {
                if (longRes.dist[i] > best) { best = longRes.dist[i]; criticalNode = i; }
            }
            List<Integer> criticalPathComponents = new ArrayList<>();
            List<Integer> criticalPathVertices = new ArrayList<>();
            if (criticalNode != -1 && best > Integer.MIN_VALUE/4) {
                criticalPathComponents = dsp.reconstructPath(longRes.parent, dagSource, criticalNode);
                for (int compId : criticalPathComponents) {
                    List<Integer> compList = comps.get(compId);
                    for (int v : compList) criticalPathVertices.add(v);
                }
            }

            JSONObject output = new JSONObject();

            JSONObject sccObj = new JSONObject();
            JSONArray compsArr = new JSONArray();
            for (List<Integer> c : comps) {
                JSONArray a = new JSONArray();
                for (Integer v : c) a.put(v);
                compsArr.put(a);
            }
            sccObj.put("components", compsArr);

            JSONArray sizes = new JSONArray();
            int[] compSizes = scc.getCompSizes();
            for (int sz : compSizes) sizes.put(sz);
            sccObj.put("sizes", sizes);

            JSONObject m1obj = new JSONObject();
            m1obj.put("DFS_calls", m1.getCount("DFS_calls"));
            m1obj.put("DFS_edges", m1.getCount("DFS_edges"));
            m1obj.put("time_ms", (m1.endTime - m1.startTime)/1_000_000.0);
            sccObj.put("metrics", m1obj);
            output.put("scc", sccObj);

            JSONObject topoObj = new JSONObject();
            JSONArray orderArr = new JSONArray();
            for (Integer x : order) orderArr.put(x);
            topoObj.put("order", orderArr);
            topoObj.put("derived_order", new JSONArray(derivedOrder));
            JSONObject m2obj = new JSONObject();
            m2obj.put("pops", m2.getCount("pops"));
            m2obj.put("pushes", m2.getCount("pushes"));
            m2obj.put("time_ms", (m2.endTime - m2.startTime)/1_000_000.0);
            topoObj.put("metrics", m2obj);
            output.put("topological_sort", topoObj);

            JSONObject spObj = new JSONObject();
            JSONArray distSp = new JSONArray();
            for (int d : shortRes.dist) distSp.put(d);
            spObj.put("dist", distSp);
            spObj.put("source_component", dagSource);
            JSONObject spMetrics = new JSONObject();
            spMetrics.put("relaxations", m3.getCount("relaxations"));
            spMetrics.put("time_ms", (m3.endTime - m3.startTime)/1_000_000.0);
            spObj.put("metrics", spMetrics);
            output.put("shortest_path", spObj);

            JSONObject lpObj = new JSONObject();
            JSONArray distLp = new JSONArray();
            for (int d : longRes.dist) distLp.put(d);
            lpObj.put("dist", distLp);
            JSONObject lpMetrics = new JSONObject();
            lpMetrics.put("relaxations", m4.getCount("relaxations"));
            lpMetrics.put("time_ms", (m4.endTime - m4.startTime)/1_000_000.0);
            lpObj.put("metrics", lpMetrics);
            lpObj.put("critical_path_components", new JSONArray(criticalPathComponents));
            lpObj.put("critical_path_vertices", new JSONArray(criticalPathVertices));
            lpObj.put("critical_path_length", best == Integer.MIN_VALUE ? JSONObject.NULL : best);
            output.put("longest_path", lpObj);

            String outName = "output/output_" + fileIndex + ".json";
            try (FileWriter fw = new FileWriter(outName)) {
                fw.write(output.toString(2));
            }

            System.out.println(" Saved result: " + outName);
            fileIndex++;
        }

        System.out.println(" All files processed successfully!");
    }
}
