import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Graph {

    private final LinkedHashMap<Integer, CampusNode> nodes;
    private final Map<Integer, List<Edge>> adjacencyList;

    public Graph() {
        nodes = new LinkedHashMap<Integer, CampusNode>();
        adjacencyList = new LinkedHashMap<Integer, List<Edge>>();
    }

    public void addNode(int id, String name, int x, int y) {
        nodes.put(id, new CampusNode(id, name, x, y));
        adjacencyList.putIfAbsent(id, new ArrayList<Edge>());
    }

    public void addUndirectedEdge(int source, int destination, int weight) {
        adjacencyList.putIfAbsent(source, new ArrayList<Edge>());
        adjacencyList.putIfAbsent(destination, new ArrayList<Edge>());

        adjacencyList.get(source).add(new Edge(destination, weight));
        adjacencyList.get(destination).add(new Edge(source, weight));
    }

    public CampusNode getNode(int id) {
        return nodes.get(id);
    }

    public List<Integer> getNodeOrder() {
        return new ArrayList<Integer>(nodes.keySet());
    }

    public List<CampusNode> getNodes() {
        return new ArrayList<CampusNode>(nodes.values());
    }

    public Map<Integer, List<Edge>> getAdjacencyList() {
        return adjacencyList;
    }

    public List<Edge> getNeighbors(int nodeId) {
        List<Edge> neighbors = adjacencyList.get(nodeId);
        if (neighbors == null) {
            return Collections.emptyList();
        }
        return neighbors;
    }

    public int size() {
        return nodes.size();
    }
}