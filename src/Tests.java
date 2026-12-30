package dijkstrasmap;

import java.util.Arrays;
import java.util.List;

import dijkstrasmap.queues.DijkstraQueue;

/**
 * tests to check Graph and the four queues
 */
public class Tests {

    private static int passed;
    private static int failed;

    /*
    pre: none
    post: runs tests and prints how many passed
     */
    public static void runAll() {
        testGraph();
        testQueues();
        System.out.println("passed:" + passed + " / " + (passed + failed));
    }

    /*
    pre: none
    post: prints if actual equals expected
     */
    private static void check(Object actual, Object expected, String cur) {
        if (actual.equals(expected)) {
            passed++;
            System.out.println("PASSED: " + cur);
        } else {
            failed++;
            System.out.println("FAILED: " + cur + ": expected " + expected + ", actual " + actual);
        }
    }

    /*
    pre: none
    post: tests Graph's paths
     */
    private static void testGraph() {
        System.out.println("\nGraph");
        Graph graph = new Graph();

        String edges = "A B 1, B C 3, A C 7, B D 21, C F 3, A G 17, D F 4, D G 5, D E 6";
        for (String edge : edges.split(", ")) {
            String[] parts = edge.split(" ");
            graph.addEdge(parts[0], parts[1], Double.parseDouble(parts[2]));
            graph.addEdge(parts[1], parts[0], Double.parseDouble(parts[2]));
        }

        graph.dijkstra("A");
        check(graph.getPath("E"), List.of("A", "B", "C", "F", "D", "E"), "path " +
                "from A to E");
        check(graph.getWeightedCostFromStart("E"), 17.0, "its cost");

        graph.findUnweightedShortestPath("A");
        check(graph.getNumEdgesFromStart("E"), 3, "fewest edges from A to" +
                " E");

        graph.addVert("Island");
        graph.dijkstra("A");
        check(graph.getPath("Island"), List.of(), "no path to vertex");
    }

    /*
    pre: none
    post: returns true if random nodes come out of queue from smallest to largest (correct order)
     */
    private static boolean checkOrder(DijkstraQueue queue) {
        int n = 100;
        long[] keys = new long[n];
        for (int v = 0; v < n; v++) {
            keys[v] = (long) (Math.random() * n);
            queue.push(v, 1000); // push high key first to check it's lowered
            queue.push(v, keys[v]);
        }

        boolean[] vis = new boolean[n];
        int cnt = 0;
        long curNum = 0;
        while (!queue.isEmpty()) {
            int v = queue.pop();
            if (!vis[v]) { // lazy queues return old copies
                if (keys[v] < curNum) {
                    return false;
                }
                curNum = keys[v];
                vis[v] = true;
                cnt++;
            }
        }
        return cnt == n;
    }

    /*
    pre: none
    post: tests order and distances of all 4 queues
     */
    private static void testQueues() {
        System.out.println("\nCompare the queues");

        int[][] adjacent = {{1, 2}, {3, 2}, {1, 3, 4}, {4}, {3, 0}};
        int[][] weights = {{10, 5}, {1, 2}, {3, 9, 2}, {4}, {6, 7}};
        PqComparor.Graph curGraph = new PqComparor.Graph(adjacent, weights);
        long[] ans = {0, 8, 5, 9, 7};

        PqComparor.Graph curGrid = PqComparor.getGrid();
        long[] gridAns = getDist(curGrid, 0);

        for (int type = 0; type < PqComparor.NUM_QUEUES; type++) {
            DijkstraQueue q = PqComparor.getQueue(type, 100);
            String curQueueName = q.getClass().getSimpleName();

            boolean inOrder = checkOrder(q);
            check(inOrder, true, curQueueName + ": nodes in order");

            long[] testDist = getDist(curGraph, type);
            boolean same = Arrays.equals(testDist, ans);
            check(same, true, curQueueName + ": distances in the graph");

            long[] gridDist = getDist(curGrid, type);
            same = Arrays.equals(gridDist, gridAns);
            check(same, true, curQueueName + ": distances on street grid");
        }
    }

    /*
    pre: none
    post: returns distances from node 0 using given type queue
     */
    private static long[] getDist(PqComparor.Graph graph, int type) {
        int n = graph.numNodes();
        DijkstraQueue queue = PqComparor.getQueue(type, n);
        return PqComparor.dijkstra(graph, 0, queue);
    }
}
