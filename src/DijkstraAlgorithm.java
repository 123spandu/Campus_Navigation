import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class DijkstraAlgorithm {

    public static PathResult shortestPath(Graph graph, int source, int destination) {
        long start = System.nanoTime();

        Map<Integer, Integer> distance = new HashMap<Integer, Integer>();
        Map<Integer, Integer> previous = new HashMap<Integer, Integer>();
        List<String> steps = new ArrayList<String>();

        for (Integer node : graph.getAdjacencyList().keySet()) {
            distance.put(node, Integer.MAX_VALUE);
        }

        distance.put(source, 0);

        PriorityQueue<int[]> queue = new PriorityQueue<int[]>(Comparator.comparingInt(a -> a[1]));
        queue.offer(new int[] { source, 0 });

        Set<Integer> visited = new HashSet<Integer>();
        steps.add("Start at " + graph.getNode(source).getName() + " with distance 0.");

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int nodeId = current[0];
            int currentDistance = current[1];

            if (visited.contains(nodeId)) {
                continue;
            }
            visited.add(nodeId);

            steps.add("Visit " + graph.getNode(nodeId).getName() + " at distance " + currentDistance + ".");

            if (nodeId == destination) {
                break;
            }

            for (Edge edge : graph.getNeighbors(nodeId)) {
                int candidateDistance = currentDistance + edge.weight;
                String neighborName = graph.getNode(edge.destination).getName();

                if (candidateDistance < distance.get(edge.destination)) {
                    distance.put(edge.destination, candidateDistance);
                    previous.put(edge.destination, nodeId);
                    queue.offer(new int[] { edge.destination, candidateDistance });
                    steps.add("Relax " + graph.getNode(nodeId).getName() + " -> " + neighborName + " = " + candidateDistance + ".");
                }
            }
        }

        long runtime = System.nanoTime() - start;
        Integer finalDistance = distance.get(destination);
        if (finalDistance == null || finalDistance == Integer.MAX_VALUE) {
            steps.add("No route found between the chosen nodes.");
            return new PathResult(new ArrayList<Integer>(), -1, steps, runtime);
        }

        List<Integer> path = new ArrayList<Integer>();
        Integer currentNode = destination;
        while (currentNode != null) {
            path.add(0, currentNode);
            if (currentNode == source) {
                break;
            }
            currentNode = previous.get(currentNode);
            if (currentNode == null) {
                break;
            }
        }

        if (path.isEmpty() || path.get(0) != source) {
            steps.add("The route could not be reconstructed.");
            return new PathResult(new ArrayList<Integer>(), -1, steps, runtime);
        }

        steps.add("Shortest distance: " + finalDistance + ".");
        return new PathResult(path, finalDistance, steps, runtime);
    }
}