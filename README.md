# RVCE Campus Navigation System

A Java Swing application for visualizing shortest paths across the RVCE campus map. The project supports both Dijkstra and Floyd-Warshall, shows step-by-step calculations, compares runtime, and highlights routes on an interactive map.

## Features

- Interactive campus map with highlighted shortest paths
- Shortest path computation using:
  - Dijkstra
  - Floyd-Warshall
- Multi-select `Sources` input for running routes from multiple starting points
- Best-path selection across selected sources
- Step-by-step result trace in the `Steps` tab
- Runtime comparison chart
- Floyd matrix view and algorithm details tab
- `Current Result` summary with truncation, expand/collapse, and export support
- Tooltips and cleaner UI controls

## Requirements

- Java Development Kit (JDK) 8 or newer
- A terminal or shell available in the project folder

## Project Structure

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

## Build

From the project root, compile all sources into `bin`:

```bash
javac -d bin src/*.java
```

## Run

Launch the GUI:

```bash
java -cp bin Main
```

## Sample Console Run

To print sample Dijkstra and Floyd-Warshall results in the terminal:

```bash
java -cp bin SampleRun 1 2
```

The two numbers are the source and destination node IDs.

## How to Use the GUI

1. Select one or more locations in `Sources`.
2. Choose a `Destination`.
3. Select an algorithm: `Dijkstra` or `Floyd-Warshall`.
4. Click `Find Path` to compute the best route.
5. Click `Animate` to show the route animation.
6. Use `Compare` to compare average runtime between algorithms.
7. Use `Reset` to clear the current view.

## Notes

- The project uses the default Java package.
- The GUI is a desktop Swing application, so it does not print much to the console when launched normally.
- If no source is selected, the app prompts you to select at least one source before running a route.
