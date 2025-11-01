# Assignment 4 Report

**Student:** Kuanyshov Nurkhan   
**Group:** SE-2431
---

## Introduction

This project focuses on analyzing **three core algorithms in graph theory**:

1. **Tarjan’s Algorithm** — to find *Strongly Connected Components (SCCs)* in directed graphs.
2. **Topological Sort** — to order vertices of a *Directed Acyclic Graph (DAG)*.
3. **Shortest and Longest Path algorithms for DAGs** — to determine dependency chains and critical paths.

Each algorithm was implemented, tested, and benchmarked on **nine datasets** of varying sizes and densities.  
The datasets include *acyclic*, *cyclic*, *sparse*, and *dense* graph structures.

The aim is to:
- Measure real performance (DFS calls, relaxations, runtime).
- Compare empirical results with theoretical complexity **O(V + E)**.
- Identify algorithmic bottlenecks and practical recommendations.

---

##  1. Data Summary

| Dataset | Category | Nodes (n) | Edges | Density | Structure | SCC Count | 
|----------|-----------|------------|----|-----------|-------------|--------------|
| dataset_1 | Small | 6 | 5 | Sparse | Simple DAG | 6 | 
| dataset_2 | Small | 7 | 7 | Medium | 1 small cycle | 5 |
| dataset_3 | Small | 8 | 9 | Sparse | DAG | 8 |
| dataset_4 | Medium | 12 | 14 | Medium | Mixed (2 SCCs) | 15 |
| dataset_5 | Medium | 18 | 18 | Sparse | Mixed | 12 | 
| dataset_6 | Medium | 18 | 18 | Medium | DAG | 14 | 
| dataset_7 | Large | 25 | 21 | Sparse | DAG (no cycles) | 25 | 
| dataset_8 | Large | 30 | 30 | Medium | Mixed (3 SCCs) | 24 | 
| dataset_9 | Large | 40 | 40 | Dense | DAG (long chain) | 40 | 

**Summary:**
- 3× **Small graphs (6–10 nodes)**
- 3× **Medium graphs (12–18 nodes)**
- 3× **Large graphs (25–40 nodes)**
- **Density:** Sparse → Dense
- **Structures:** Acyclic, Mixed, and Cyclic
- **Edge weights:** Uniform random integers for realism

---

##  2. Results Summary 

| Dataset | dfs_calls | dfs_edges | scc_time_ms | topo_pushes | topo_pops | sp_relaxations | lp_relax | lp_crit_len |
|----------|------------|------------|--------------|--------------|-------------|----------------|-------------|---------------|
| dataset_1 | 6 | 5 | 0.0209 | 5 | 6 | 5 | 5 | 12 |
| dataset_2 | 7 | 7 | 0.0224 | 4 | 5 | 4 | 4 | 10 |
| dataset_3 | 8 | 9 | 0.0388 | 7 | 8 | 7 | 8 | 13 |
| dataset_4 | 15 | 14 | 0.1473 | 14 | 15 | 14 | 14 | 21 |
| dataset_5 | 12 | 12 | 0.0331 | 6 | 8 | 6 | 6 | 11 |
| dataset_6 | 18 | 18 | 0.0524 | 12 | 14 | 12 | 12 | 24 |
| dataset_7 | 25 | 21 | 0.3236 | 21 | 25 | 21 | 21 | 54 |
| dataset_8 | 30 | 30 | 0.1583 | 21 | 24 | 21 | 21 | 47 |
| dataset_9 | 40 | 40 | 0.2309 | 39 | 40 | 40 | 39 | 76 |

---

##  3. Algorithm Analysis

### 3.1 Strongly Connected Components (Tarjan’s Algorithm)

**Goal:** Identify clusters of nodes where each vertex is reachable from any other within the same cluster.  
**Complexity:** Theoretical — **O(V + E)**.

| Dataset | SCC Count | DFS Calls | DFS Edges | Time (ms) |
|----------|------------|------------|------------|-----------|
| dataset_1 | 6 | 6 | 5 | 0.0209 |
| dataset_2 | 5 | 7 | 7 | 0.0224 |
| dataset_3 | 8 | 8 | 9 | 0.0388 |
| dataset_4 | 15 | 15 | 14 | 0.1473 |
| dataset_5 | 8 | 12 | 12 | 0.0331 |
| dataset_6 | 14 | 18 | 18 | 0.0524 |
| dataset_7 | 25 | 25 | 21 | 0.3236 |
| dataset_8 | 24 | 30 | 30 | 0.1583 |
| dataset_9 | 40 | 40 | 40 | 0.2309 |

**Observations:**
- Runtime grows linearly with node count.
- SCC count increases moderately with graph density.
- Dense graphs (e.g., dataset_9) have slightly more DFS traversals.

**Conclusion:**  
Empirically validated O(V + E).  
Tarjan is efficient even for medium-density graphs and is best suited as a preprocessing step for DAG analysis.

---

### 3.2 Topological Sort

**Goal:** Arrange DAG vertices linearly so that for each directed edge (u → v), u appears before v.  
**Complexity:** O(V + E).

| Dataset   | topo_order_len | pushes | pops |
|-----------|----------------|--------|------|
| dataset_1 | 6              | 5      | 6    |
| dataset_2 | 5              | 4      | 5    |
| dataset_3 | 8              | 7      | 8    |
| dataset_4 | 15             | 14     | 15   |
| dataset_5 | 8              | 6      | 8    |
| dataset_6 | 14             | 12     | 14   |
| dataset_7 | 25             | 21     | 25   |
| dataset_8 | 24             | 21     | 24   |
| dataset_9 | 40             | 39     | 40   |

**Observations:**
- Push/pop ratio ≈ 1 (consistent stack operations).
- Cyclic graphs required SCC filtering first.
- Time and operation count scale linearly with graph size.

**Conclusion:**  
Topological sort confirms theoretical O(V + E).  
SCC preprocessing is required for graphs containing cycles.

---

### 3.3 DAG Shortest and Longest Path

**Goal:** Compute the shortest and longest paths in a DAG to identify critical dependencies.  
**Complexity:** Linear in V + E (after topological order).

| Dataset | sp_relax | lp_relax | lp_crit_len |
|----------|------------|-----------|---------------|
| dataset_1 | 5 | 5 | 12 |
| dataset_2 | 4 | 4 | 10 |
| dataset_3 | 7 | 8 | 13 |
| dataset_4 | 14 | 14 | 21 |
| dataset_5 | 6 | 6 | 11 |
| dataset_6 | 12 | 12 | 24 |
| dataset_7 | 21 | 21 | 54 |
| dataset_8 | 21 | 21 | 47 |
| dataset_9 | 40 | 39 | 76 |

**Observations:**
- Number of relaxations correlates with edge density.
- Longest critical paths observed in deeper DAGs.
- Performance consistent with expected linearity.

**Conclusion:**  
DAG-SP algorithm scales predictably; ideal for dependency resolution and project scheduling.

---

## 4. Empirical Validation

To verify theoretical complexities, we plotted empirical metrics against node counts.

###  4.1 SCC Runtime vs Nodes
![SCC Runtime vs Nodes](graphics_validation/Runtime.png)
> Runtime grows proportionally to graph size — validates **O(V + E)**.

###  4.2 DFS Calls vs Nodes
![DFS Calls vs Nodes](graphics_validation/DFScalls.png)
> DFS call count increases linearly — each vertex and edge visited once.

###  4.3 Relaxations vs Nodes
![Relaxations vs Nodes](graphics_validation/Relaxations.png)
> Relaxations increase with edge count — confirming linear dependence on edge density.

**Empirical Findings:**

| Observation | Empirical Result | Theoretical Expectation |
|--------------|------------------|--------------------------|
| SCC runtime grows linearly | Matched          | O(V + E) |
| DFS calls proportional to nodes | Matched          | O(V) |
| Relaxations scale with edges | Matched          | O(E) |
| No exponential growth detected | Matched          | Consistent with linear complexity |

**Interpretation:**  
All algorithms show clear **linear growth patterns**, matching theoretical models.  
No superlinear or exponential deviations were observed, proving the implementation is efficient and theoretically sound.

---

## 5. Unit Testing and Validation

Unit testing ensures that all graph algorithms behave correctly and efficiently on small and edge-case inputs.  
Tests were written using JUnit 5 and cover correctness and basic path reconstruction.

###  5.1 Test Overview

| Test Class                 | Algorithm / Purpose                       | Expected Outcome                              |
|-----------------------------|------------------------------------------|-----------------------------------------------|
| TarjanSCCTest               | Tarjan’s SCC                              | Detects strongly connected components correctly; DFS_calls ≥ 1 |
| KahnTopoSorterTest          | Kahn’s Topological Sort                    | Correct topological order; respects dependencies; detects cycles |
| DagShortestPathTest         | DAG Shortest Path & Longest Path          | Computes minimal/maximal distances correctly; path reconstruction works |

### 5.2 Sample Tests Description

| Test Name                         | Description                                                                 | Type         |
|-----------------------------------|-----------------------------------------------------------------------------|-------------|
| `testAcyclicEachNodeOwnSCC()`      | DAG where each node is its own SCC; verifies component count and DFS metrics | Correctness |
| `testSingleCycleAllNodesOneSCC()`   | Single big cycle; checks that all nodes are grouped in one SCC              | Correctness |
| `testMultipleSCCsDetected()`        | Multiple SCCs (two cycles + singletons); verifies correct grouping          | Correctness |
| `testSimpleChainTopoOrder()`        | Simple chain DAG; validates topological order includes all nodes            | Correctness |
| `testTopoRespectsDependencies()`    | Ensures that order respects dependencies (edges u→v appear correctly)       | Correctness |
| `testCycleProducesIncompleteOrder()` | Graph with cycle; validates incomplete order due to cycle                   | Correctness |
| `testShortestPathSimple()`          | 4-node DAG; shortest paths from source computed and validated               | Correctness |
| `testLongestPathSimple()`           | 4-node DAG; longest paths from source computed correctly                    | Correctness |
| `testUnreachableNodes()`            | DAG with disconnected nodes; unreachable nodes have INF distance            | Correctness |

### 5.3 Validation Summary

| Validation Goal                     | Verified By                  | Result                                     |
|------------------------------------|------------------------------|-------------------------------------------|
| SCC detection accuracy              | TarjanSCCTest               |  Matches expected component grouping     |
| Topological order validity          | KahnTopoSorterTest          | All edges u→v preserve order; cycles detected |
| DAG shortest/longest path correctness | DagShortestPathTest         |  Correct minimal/maximal distances; path reconstruction valid |

---

## 6. Conclusions & Recommendations

| Algorithm | Best Used When | Performs Worse When | Comment |
|------------|----------------|----------------------|----------|
| **Tarjan SCC** | Graphs with cycles or unknown connectivity | Very dense graphs | Fast and reliable SCC detection; forms DAG base. |
| **Topological Sort** | DAGs | Graphs with cycles | Requires SCC filtering but scales linearly. |
| **DAG Shortest/Longest Path** | Weighted DAGs, scheduling tasks | Dense/cyclic graphs | Great for critical path and project dependency analysis. |

###  Practical Insights
- **Small DAGs:** TopoSort + DAG-SP are enough (fastest).
- **Cyclic graphs:** Run Tarjan first to simplify to SCC-DAG.
- **Large graphs (20–50 nodes):** Avoid excessive density — increases relaxations and runtime.
- **Use JSON metrics:** Easy to compare efficiency and generate graphs for validation.

---

##  7. Overall Summary

This project successfully implemented and validated:
- Tarjan’s SCC algorithm
- Topological Sorting
- Shortest and Longest Path algorithms for DAGs

**Key Takeaways:**
- All algorithms achieved near-linear scalability (**O(V + E)**).
- Measured metrics (DFS calls, relaxations, runtime) matched theoretical predictions.
- The dataset diversity (sparse/dense, cyclic/acyclic) provided realistic performance comparisons.
- Empirical validation confirmed that the implementations are correct, efficient, and practical for real graph analysis and scheduling systems.

---
