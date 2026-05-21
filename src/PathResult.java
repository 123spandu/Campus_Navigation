import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PathResult {
    private final List<Integer> path;
    private final int distance;
    private final List<String> steps;
    private final long runtimeNanos;

    public PathResult(List<Integer> path, int distance, List<String> steps, long runtimeNanos) {
        this.path = Collections.unmodifiableList(new ArrayList<Integer>(path));
        this.distance = distance;
        this.steps = Collections.unmodifiableList(new ArrayList<String>(steps));
        this.runtimeNanos = runtimeNanos;
    }

    public List<Integer> getPath() {
        return path;
    }

    public int getDistance() {
        return distance;
    }

    public List<String> getSteps() {
        return steps;
    }

    public long getRuntimeNanos() {
        return runtimeNanos;
    }
}