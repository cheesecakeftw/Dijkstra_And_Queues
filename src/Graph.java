package dijkstrasmap;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

/**
 * A directed graph with weighted edges and vertices with unique names
 */
public class Graph {

    private static final double INFINITY = Double.MAX_VALUE;
    private Map<String, Vertex> vertices = new TreeMap<>();

    /*
    pre: startName != null, endName != null, cost > 0
    post: adds edge from startName to endName or changes cost if it exists
     */
    public void addEdge(String startName, String endName, double cost) {
        if (startName == null || endName == null || cost <= 0) {
            throw new IllegalArgumentException("Names can't be null and cost must be positive");
        }
        Vertex startVert = getVert(startName);
        Vertex endVert = getVert(endName);
        Edge curEdge = startVert.findEdge(endName);
        if (curEdge != null) {
            curEdge.cost = cost;
        } else {
            startVert.adjacent.add(new Edge(endVert, cost));
        }
    }

    /*
    pre: startName's a vertex, endName != null
    post: returns true if it removes edge and false if it doesn't exist
     */
    public boolean removeEdge(String startName, String endName) {
        if (!containsVert(startName) || endName == null) {
            throw new IllegalArgumentException("Vertex startName must exist and endName must not " +
                    "be null.");
        }
        Vertex startVert = vertices.get(startName);
        Edge curEdge = startVert.findEdge(endName);
        if (curEdge == null) {
            return false;
        }
        startVert.adjacent.remove(curEdge);
        return true;
    }

    /*
    pre: vertName != null
    post: adds vertex vertName if it doesn't exist
     */
    public void addVert(String vertName) {
        if (vertName == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        getVert(vertName);
    }

    /*
    pre: vertName != null
    post: returns vertex vertName and creates it if it doesn't exist
     */
    private Vertex getVert(String vertName) {
        if (vertName == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        Vertex curVert = vertices.get(vertName);
        if (curVert == null) {
            curVert = new Vertex(vertName);
            vertices.put(vertName, curVert);
        }
        return curVert;
    }

    /*
    pre: vertName != null
    post: returns true if vertex vertName exists
     */
    public boolean containsVert(String vertName) {
        if (vertName == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        return vertices.containsKey(vertName);
    }

    /*
    pre: startName's a vertex, endName != null
    post: returns the cost of the edge from startName to endName and -1 if a path doesn't exist
     */
    public double getEdgeCost(String startName, String endName) {
        if (!containsVert(startName) || endName == null) {
            throw new IllegalArgumentException("Vertex startName must exist and endName must not " +
                    "be null.");
        }
        Edge curEdge = vertices.get(startName).findEdge(endName);
        if (curEdge == null) {
            return -1;
        }
        return curEdge.cost;
    }

    /*
    pre: none
    post: returns the names of all vertices in order
     */
    public List<String> getVertNames() {
        return new ArrayList<>(vertices.keySet());
    }

    /*
    pre: startName is a vertex
    post: resets info for all vertices and makes vertex startName the starting Vertex
     */
    private void searchPreCons(String startName) {
        if (!containsVert(startName)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        for (Vertex curVert : vertices.values()) {
            curVert.clearPathInfo();
        }
        Vertex startVert = vertices.get(startName);
        startVert.cost = 0;
        startVert.numEdges = 0;
    }

    /*
    pre: startName is a vertex
    post: finds the path with the fewest edges from startName to every vertex it can reach, stores
    distance as INFINITY for vertices it cant reach
     */
    public void findUnweightedShortestPath(String startName) {
        if (!containsVert(startName)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        Queue<Vertex> queue = new ArrayDeque<>();
        searchPreCons(startName);
        queue.add(vertices.get(startName));

        while (!queue.isEmpty()) {
            Vertex curVert = queue.remove();
            for (Edge curEdge : curVert.adjacent) {
                Vertex nextVert = curEdge.dest;
                if (nextVert.cost == INFINITY) {
                    nextVert.cost = curVert.cost + 1;
                    nextVert.numEdges = curVert.numEdges + 1;
                    nextVert.prev = curVert;
                    queue.add(nextVert);
                }
            }
        }
    }

    /*
    pre: startName is a vertex
    post: finds the shortest path from startName to every vertex
     */
    public void dijkstra(String startName) {
        if (!containsVert(startName)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        PriorityQueue<Path> pq = new PriorityQueue<>();
        searchPreCons(startName);
        Vertex curVertex = vertices.get(startName);
        Path startPath = new Path(curVertex, 0);
        pq.add(startPath);

        while (!pq.isEmpty()) {
            Vertex curVert = pq.remove().dest;
            if (!curVert.vis) {
                curVert.vis = true;
                for (Edge curEdge : curVert.adjacent) {
                    Vertex nextVert = curEdge.dest;
                    double curCost = curVert.cost + curEdge.cost;
                    if (curCost < nextVert.cost) {
                        nextVert.cost = curCost;
                        nextVert.numEdges = curVert.numEdges + 1;
                        nextVert.prev = curVert;
                        Path curPath = new Path(nextVert, curCost);
                        pq.add(curPath);
                    }
                }
            }
        }
    }

    /*
    pre: endName is a vertex
    post: returns number of edges in the path to endName or -1 if there's no path
     */
    public int getNumEdgesFromStart(String endName) {
        if (!containsVert(endName)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        return vertices.get(endName).numEdges;
    }

    /*
    pre: endName is a vertex
    post: returns cost of path to endName or -1 if there's no path
     */
    public double getWeightedCostFromStart(String endName) {
        if (!containsVert(endName)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        double cost = vertices.get(endName).cost;
        if (cost == INFINITY) {
            return -1;
        }
        return cost;
    }

    /*
    pre: endName is a vertex
    post: returns names on path from start to endName or is empty if there is no path
     */
    List<String> getPath(String endName) {
        if (!containsVert(endName)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        List<String> path = new ArrayList<>();
        Vertex curVert = vertices.get(endName);
        if (curVert.cost != INFINITY) {
            while (curVert != null) {
                path.add(0, curVert.name);
                curVert = curVert.prev;
            }
        }
        return path;
    }

    /**
     * A vertex, its adjacent edges and information from a search
     */
    private static class Vertex {
        private String name;
        private List<Edge> adjacent = new ArrayList<>();

        private double cost;
        private int numEdges;
        private Vertex prev;
        private boolean vis;

        /*
        pre: name != null
        post: constructs vertex with no edges
         */
        private Vertex(String name) {
            if (name == null) {
                throw new IllegalArgumentException("Param can't be null");
            }
            this.name = name;
            clearPathInfo();
        }

        /*
        pre: none
        post: resets info
         */
        private void clearPathInfo() {
            cost = INFINITY;
            numEdges = -1;
            prev = null;
            vis = false;
        }

        /*
        pre: none
        post: returns edge to endName and null if there is none
         */
        private Edge findEdge(String endName) {
            for (Edge curEdge : adjacent) {
                if (curEdge.dest.name.equals(endName)) {
                    return curEdge;
                }
            }
            return null;
        }
    }

    /**
     * An edge storing destination vertex
     */
    private static class Edge {
        private Vertex dest;
        private double cost;

        /*
        pre: none
        post: constructs edge to dest with a given cost
         */
        private Edge(Vertex dest, double cost) {
            this.dest = dest;
            this.cost = cost;
        }
    }

    /**
     * A vertex and the cost and path to reach it for pq's
     */
    private static class Path implements Comparable<Path> {
        private Vertex dest;
        private double cost;

        /*
        pre: none
        post: constructs a path to dest with cost
         */
        private Path(Vertex dest, double cost) {
            this.dest = dest;
            this.cost = cost;
        }

        /*
        pre: other != null
        post: returns <0 if path is cheaper than other, 0 if equal and >0 if more expensive
         */
        @Override
        public int compareTo(Path other) {
            if (other == null) {
                throw new IllegalArgumentException("Param can't be null");
            }
            return Double.compare(cost, other.cost);
        }
    }
}
