package dijkstrasmap;

import java.util.Arrays;
import java.util.Random;
import dijkstrasmap.queues.BinaryHeap;
import dijkstrasmap.queues.DHeap;
import dijkstrasmap.queues.DijkstraQueue;
import dijkstrasmap.queues.FibonacciHeap;
import dijkstrasmap.queues.RadixHeap;

/**
 * Runs Dijkstra with all 4 queues and compares them on a path grid based on time
 */
public class PqComparor {

    private static final long UNREACHABLE = -1;
    public static final int NUM_QUEUES = 4;
    private static final int NUM_SEARCHES = 10;

    /**
     * Graph with numbered nodes. to[u][i] is neighbor i of u
     * and weight[u][i] is the cost to get there
     */
    public static class Graph {
        public int[][] to;
        public int[][] weight;

        /*
        pre: to != null, weight != null
        post: constructs Graph
         */
        public Graph(int[][] to, int[][] weight) {
            if (to == null || weight == null) {
                throw new IllegalArgumentException("to and weight can't be null");
            }
            this.to = to;
            this.weight = weight;
        }

        /*
        pre: none
        post: returns number of nodes
         */
        public int numNodes() {
            return to.length;
        }
    }

    /*
    pre: 0 <= type < NUM_QUEUES, numNodes > 0
    post: returns new empty queue based on type
     */
    public static DijkstraQueue getQueue(int type, int numNodes) {
        if (type < 0 || type >= NUM_QUEUES || numNodes <= 0) {
            throw new IllegalArgumentException("Invalid type or wrong numNodes");
        }
        if (type == 0) {
            return new BinaryHeap();
        } else if (type == 1) {
            return new DHeap(numNodes);
        } else if (type == 2) {
            return new FibonacciHeap(numNodes);
        }
        return new RadixHeap();
    }

    /*
    pre: graph != null
    post: returns array with least cost from start to every node or -1 if there's no path
     */
    public static long[] dijkstra(Graph graph, int start, DijkstraQueue queue) {
        if (graph == null || start < 0 || start >= graph.numNodes() || queue == null) {
            throw new IllegalArgumentException("Illegal graph, start or queue");
        }
        int n = graph.numNodes();
        long[] dist = new long[n];
        Arrays.fill(dist, UNREACHABLE);
        boolean[] vis = new boolean[n];
        dist[start] = 0;
        queue.push(start, 0);
        while (!queue.isEmpty()) {
            int curVertex = queue.pop();
            if (!vis[curVertex]) {
                vis[curVertex] = true;
                int[] to = graph.to[curVertex];
                int[] curWeight = graph.weight[curVertex];
                for (int i = 0; i < to.length; i++) {
                    int next = to[i];
                    long newDist = dist[curVertex] + curWeight[i];
                    if (dist[next] == UNREACHABLE || newDist < dist[next]) {
                        dist[next] = newDist;
                        queue.push(next, newDist);
                    }
                }
            }
        }
        return dist;
    }

    /*
    pre: none
    post: returns 400 x 400 street grid with costs between 100 and 200
     */
    public static Graph getGrid() {
        int side = 400;
        Random rand = new Random(1); //same seed so costs stay same
        int[][] to = new int[side * side][];
        int[][] weight = new int[side * side][];
        for (int i = 0; i < to.length; i++) {
            int r = i / side;
            int c = i % side;
            int[] adjacent = new int[4];
            int cnt = 0;
            if (r > 0) {
                adjacent[cnt] = i - side;
                cnt++;
            }
            if (c > 0) {
                adjacent[cnt] = i - 1;
                cnt++;
            }
            if (c < side - 1) {
                adjacent[cnt] = i + 1;
                cnt++;
            }
            if (r < side - 1) {
                adjacent[cnt] = i + side;
                cnt++;
            }
            to[i] = Arrays.copyOf(adjacent, cnt);
            weight[i] = new int[cnt];
            for (int j = 0; j < cnt; j++) {
                weight[i][j] = rand.nextInt(100, 201);
            }
        }
        return new Graph(to, weight);
    }

    /*
    pre: none
    post: prints search time of each queue
     */
    public static void runBenchmark() {
        Graph curGraph = getGrid();
        int n = curGraph.numNodes();
        System.out.println("Street grid: " + n + " nodes");

        for (int q = 0; q < NUM_QUEUES; q++) {
            DijkstraQueue queue = getQueue(q, n);
            String name = queue.getClass().getSimpleName();
            double curTime = getTime(q, curGraph);
            System.out.println(name + ": " + curTime + " ms");
        }
    }

    /*
    pre: none
    post: returns median time in ms of searches from random nodes
     */
    private static double getTime(int type, Graph graph) {
        Random rand = new Random(1); // same seed for consistency
        double[] times = new double[NUM_SEARCHES];
        int n = graph.numNodes();
        for (int i = 0; i < NUM_SEARCHES; i++) {
            int startV = rand.nextInt(n);
            DijkstraQueue q = getQueue(type, n);
            long start = System.nanoTime();
            dijkstra(graph, startV, q);
            times[i] = (System.nanoTime() - start) / 1e6;
        }
        Arrays.sort(times);
        return times[NUM_SEARCHES / 2];
    }
}
