import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FloydResult {
    private static final int INF = 1_000_000_000;

    private final List<Integer> nodeOrder;
    private final Map<Integer, Integer> indexByNodeId;
    private final int[][] distanceMatrix;
    private final int[][] nextMatrix;
    private final List<String> steps;
    private final long runtimeNanos;

    public FloydResult(List<Integer> nodeOrder, int[][] distanceMatrix, int[][] nextMatrix, List<String> steps, long runtimeNanos) {
        this.nodeOrder = Collections.unmodifiableList(new ArrayList<Integer>(nodeOrder));
        this.indexByNodeId = new HashMap<Integer, Integer>();
        for (int index = 0; index < nodeOrder.size(); index++) {
            indexByNodeId.put(nodeOrder.get(index), index);
        }
        this.distanceMatrix = copyMatrix(distanceMatrix);
        this.nextMatrix = copyMatrix(nextMatrix);
        this.steps = Collections.unmodifiableList(new ArrayList<String>(steps));
        this.runtimeNanos = runtimeNanos;
    }

    public List<Integer> getNodeOrder() {
        return nodeOrder;
    }

    public int[][] getDistanceMatrix() {
        return copyMatrix(distanceMatrix);
    }

    public int[][] getNextMatrix() {
        return copyMatrix(nextMatrix);
    }

    public List<String> getSteps() {
        return steps;
    }

    public long getRuntimeNanos() {
        return runtimeNanos;
    }

    public int getDistanceBetween(int sourceId, int destinationId) {
        Integer sourceIndex = indexByNodeId.get(sourceId);
        Integer destinationIndex = indexByNodeId.get(destinationId);
        if (sourceIndex == null || destinationIndex == null) {
            return -1;
        }
        int distance = distanceMatrix[sourceIndex][destinationIndex];
        return distance >= INF ? -1 : distance;
    }

    public List<Integer> reconstructPath(int sourceId, int destinationId) {
        Integer sourceIndex = indexByNodeId.get(sourceId);
        Integer destinationIndex = indexByNodeId.get(destinationId);
        if (sourceIndex == null || destinationIndex == null) {
            return Collections.emptyList();
        }

        if (nextMatrix[sourceIndex][destinationIndex] == -1) {
            return Collections.emptyList();
        }

        List<Integer> path = new ArrayList<Integer>();
        int currentIndex = sourceIndex;
        path.add(nodeOrder.get(currentIndex));

        while (currentIndex != destinationIndex) {
            currentIndex = nextMatrix[currentIndex][destinationIndex];
            if (currentIndex == -1) {
                return Collections.emptyList();
            }
            path.add(nodeOrder.get(currentIndex));
        }

        return path;
    }

    private static int[][] copyMatrix(int[][] source) {
        int[][] copy = new int[source.length][];
        for (int row = 0; row < source.length; row++) {
            copy[row] = new int[source[row].length];
            System.arraycopy(source[row], 0, copy[row], 0, source[row].length);
        }
        return copy;
    }
}