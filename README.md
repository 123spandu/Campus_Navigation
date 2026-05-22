# RVCE Campus Navigation System

A Java Swing-based desktop application for visualizing shortest paths across the RVCE campus map. The project implements both Dijkstra and Floyd-Warshall algorithms, provides runtime comparison, displays step-by-step calculations, and highlights routes on an interactive campus map.

---

# Features

- Interactive RVCE campus map visualization
- Shortest path computation using:
  - Dijkstra Algorithm
  - Floyd-Warshall Algorithm
- Multi-source path selection
- Best route selection from multiple sources
- Step-by-step shortest path calculation
- Runtime comparison between algorithms
- Floyd-Warshall matrix visualization
- Current result summary panel
- Route animation support
- Expand/Collapse result section
- Export support
- Tooltips and clean Swing UI controls

---

# Algorithms Used

## 1. Dijkstra Algorithm

### Definition
Dijkstra Algorithm finds the shortest path from one source node to all other nodes in a weighted graph.

### Time Complexity

Using Adjacency Matrix:

```text
O(V²)
```

Using Priority Queue + Min Heap:

```text
O((V + E) log V)
```

Where:
- V = Number of vertices
- E = Number of edges

---

## 2. Floyd-Warshall Algorithm

### Definition
Floyd-Warshall Algorithm finds shortest paths between all pairs of vertices using Dynamic Programming.

### Formula

```text
dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j])
```

### Time Complexity

```text
O(V³)
```

### Space Complexity

```text
O(V²)
```

---

# Algorithm Comparison

| Feature | Dijkstra | Floyd-Warshall |
|---|---|---|
| Type | Greedy Algorithm | Dynamic Programming |
| Path Finding | Single Source → All Nodes | All Pairs Shortest Path |
| Time Complexity | O(V²) or O((V+E)logV) | O(V³) |
| Space Complexity | O(V) / O(V²) | O(V²) |
| Negative Weights | Not Supported | Supported |
| Speed | Faster | Slower |

---

# Best Algorithm for Campus Navigation

## Recommended: Dijkstra Algorithm

Reason:
- Faster execution
- Real-time shortest path calculation
- Efficient for sparse campus graphs
- Suitable for navigation systems

---

# Technologies Used

| Component | Technology |
|---|---|
| Programming Language | Java |
| GUI Framework | Java Swing |
| Algorithms | Dijkstra & Floyd-Warshall |
| Visualization | Java Graphics API |

---

# Requirements

- Java Development Kit (JDK) 8 or newer
- Terminal / Command Prompt

---

# Project Structure

```text
src/
  CampusGUI.java
  CampusMapPanel.java
  CampusNode.java
  ComparisonChartPanel.java
  DijkstraAlgorithm.java
  Edge.java
  FloydResult.java
  FloydWarshall.java
  Graph.java
  Main.java
  PathResult.java
  SampleRun.java
```

---

# Build Project

Compile all Java source files into the `bin` directory:

```bash
javac -d bin src/*.java
```

---

# Run Application

Launch the GUI:

```bash
java -cp bin Main
```

---

# Sample Console Run

To run sample shortest path calculations:

```bash
java -cp bin SampleRun 1 2
```

Where:
- First number = Source Node ID
- Second number = Destination Node ID

---

# How to Use

1. Select one or more locations in `Sources`
2. Select a `Destination`
3. Choose:
   - Dijkstra
   - Floyd-Warshall
4. Click `Find Path`
5. Click `Animate` to visualize the route
6. Click `Compare` to compare runtime
7. Click `Reset` to clear the view

---

# Mathematical Analysis

## Dijkstra

```text
T(V,E) = O((V + E) log V)
```

---

## Floyd-Warshall

```text
T(V) = O(V³)
```

---

# Final Conclusion

The RVCE Campus Navigation System primarily recommends the **Dijkstra Algorithm** because it provides faster and more efficient shortest-path computation for real-time campus navigation.

Floyd-Warshall is included for:
- Algorithm comparison
- Educational visualization
- All-pairs shortest path analysis

---

# Future Improvements

- Indoor navigation support
- Live crowd detection
- Voice navigation
- Accessibility-based routing
- Mobile application integration
- Real-time traffic estimation

---

# Authors

RVCE MCA Department 2026

---
