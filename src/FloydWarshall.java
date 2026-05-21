import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FloydWarshall {

    private static final int INF = 1_000_000_000;

    public static FloydResult shortestPaths(Graph graph) {
        long start = System.nanoTime();

        List<Integer> nodeOrder = graph.getNodeOrder();
        int size = nodeOrder.size();
        int[][] distance = new int[size][size];
        int[][] next = new int[size][size];
        List<String> steps = new ArrayList<String>();

        for (int row = 0; row < size; row++) {
            Arrays.fill(distance[row], INF);
            Arrays.fill(next[row], -1);
            distance[row][row] = 0;
            next[row][row] = row;
        }

        for (int sourceIndex = 0; sourceIndex < size; sourceIndex++) {
            int sourceId = nodeOrder.get(sourceIndex);
            for (Edge edge : graph.getNeighbors(sourceId)) {
                Integer destinationIndex = indexOf(nodeOrder, edge.destination);
                if (destinationIndex != null && edge.weight < distance[sourceIndex][destinationIndex]) {
                    distance[sourceIndex][destinationIndex] = edge.weight;
                    next[sourceIndex][destinationIndex] = destinationIndex;
                }
            }
        }

        for (int via = 0; via < size; via++) {
            String viaName = graph.getNode(nodeOrder.get(via)).getName();
            steps.add("Intermediate node: " + viaName + ".");

            for (int source = 0; source < size; source++) {
                if (distance[source][via] >= INF) {
                    continue;
                }
                for (int destination = 0; destination < size; destination++) {
                    if (distance[via][destination] >= INF) {
                        continue;
                    }

                    int candidate = distance[source][via] + distance[via][destination];
                    if (candidate < distance[source][destination]) {
                        String sourceName = graph.getNode(nodeOrder.get(source)).getName();
                        String destinationName = graph.getNode(nodeOrder.get(destination)).getName();
                        int previousValue = distance[source][destination];
                        distance[source][destination] = candidate;
                        next[source][destination] = next[source][via];
                        steps.add("Update " + sourceName + " -> " + destinationName + " via " + viaName + ": " + formatDistance(previousValue) + " -> " + candidate + ".");
                    }
                }
            }
        }

        long runtime = System.nanoTime() - start;
        return new FloydResult(nodeOrder, distance, next, steps, runtime);
    }

    private static Integer indexOf(List<Integer> nodeOrder, int nodeId) {
        for (int index = 0; index < nodeOrder.size(); index++) {
            if (nodeOrder.get(index) == nodeId) {
                return index;
            }
        }
        return null;
    }

    private static String formatDistance(int distance) {
        return distance >= INF ? "∞" : String.valueOf(distance);
    }
}