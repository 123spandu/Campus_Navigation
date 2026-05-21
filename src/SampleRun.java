public class SampleRun {
    public static void main(String[] args) {
        int source = 1;
        int destination = 2;
        if (args.length >= 2) {
            try {
                source = Integer.parseInt(args[0]);
                destination = Integer.parseInt(args[1]);
            } catch (Exception e) {
                // ignore, use defaults
            }
        }

        Graph graph = new Graph();
        // replicate CampusGUI.loadGraph()
        graph.addNode(1, "Main Stage", 120, 250);
        graph.addNode(2, "Civil Dept", 240, 145);
        graph.addNode(3, "Admin Block", 320, 240);
        graph.addNode(4, "IEM Dept", 430, 130);
        graph.addNode(5, "EEE Dept", 535, 215);
        graph.addNode(6, "CSE Dept", 650, 135);
        graph.addNode(7, "ETE Dept", 755, 245);
        graph.addNode(8, "Chemical Dept", 870, 135);
        graph.addNode(9, "Food Court", 535, 385);
        graph.addNode(10, "Boys Hostel", 345, 505);
        graph.addNode(11, "Library", 225, 392);
        graph.addNode(12, "ECE Dept", 720, 402);
        graph.addNode(13, "RV University", 900, 340);
        graph.addNode(14, "Workshops", 990, 210);

        connect(graph,1,2);
        connect(graph,1,3);
        connect(graph,1,11);
        connect(graph,2,3);
        connect(graph,2,11);
        connect(graph,3,4);
        connect(graph,3,5);
        connect(graph,3,9);
        connect(graph,4,5);
        connect(graph,4,6);
        connect(graph,5,6);
        connect(graph,5,7);
        connect(graph,5,9);
        connect(graph,6,7);
        connect(graph,6,8);
        connect(graph,6,12);
        connect(graph,7,8);
        connect(graph,7,12);
        connect(graph,7,14);
        connect(graph,8,13);
        connect(graph,8,14);
        connect(graph,9,10);
        connect(graph,9,11);
        connect(graph,9,12);
        connect(graph,10,11);
        connect(graph,10,12);
        connect(graph,11,12);
        connect(graph,12,13);
        connect(graph,13,14);

        System.out.println("Running sample routes for source=" + source + " destination=" + destination + "\n");

        // Dijkstra
        PathResult dres = DijkstraAlgorithm.shortestPath(graph, source, destination);
        System.out.println("--- Dijkstra ---");
        printResult(graph, dres);

        // Floyd
        FloydResult fres = FloydWarshall.shortestPaths(graph);
        PathResult fpath = new PathResult(fres.reconstructPath(source, destination), fres.getDistanceBetween(source, destination), fres.getSteps(), fres.getRuntimeNanos());
        System.out.println("--- Floyd-Warshall ---");
        printResult(graph, fpath);
    }

    private static void printResult(Graph graph, PathResult r) {
        System.out.println("Distance: " + (r.getDistance() < 0 ? "No path" : r.getDistance()));
        System.out.print("Route: ");
        if (r.getPath() == null || r.getPath().isEmpty()) {
            System.out.println("No path found");
        } else {
            for (int i = 0; i < r.getPath().size(); i++) {
                if (i > 0) System.out.print(" -> ");
                System.out.print(graph.getNode(r.getPath().get(i)).getName());
            }
            System.out.println();
        }
        System.out.println("Runtime: " + (r.getRuntimeNanos() / 1_000_000.0) + " ms");
        System.out.println("Steps:");
        for (String s : r.getSteps()) {
            System.out.println(" - " + s);
        }
        System.out.println();
    }

    private static void connect(Graph g, int a, int b) {
        CampusNode na = g.getNode(a);
        CampusNode nb = g.getNode(b);
        int weight = Math.max(4, (int) Math.round(Math.hypot(na.getX() - nb.getX(), na.getY() - nb.getY()) / 18.0));
        g.addUndirectedEdge(a, b, weight);
    }
}
