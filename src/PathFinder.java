package dijkstrasmap;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Command line route finder that loads Test_Map of roads and processes 
 * route, hop, from, add and remove commands
 */
public class PathFinder {

    public static final List<String> TEST_MAP = Arrays.asList(
            "s t 10", "s y 5", "t x 1", "t y 2", "y t 3",
            "y x 9", "y z 2", "x z 4", "z x 6", "z s 7");
    private static final String MENU =
            """
            Commands:
              route [from] [to]        Dijkstra: cheapest route
              hop [from] [to]          route with the fewest edges
              from [place]             cost to other places
              add [from] [to] [cost]   add a path or change its cost
              remove [from] [to]       remove a path
              quit
            """;
    private Graph map = new Graph();

    /*
    pre: paths != null
    post: constructs PathFinder with all paths
     */
    public PathFinder(List<String> paths) {
        if (paths == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        for (String path : paths) {
            if (path == null) {
                throw new IllegalArgumentException("path can't be null");
            }
            if (!path.isBlank()) {
                String[] parts = path.trim().split("\\s+");
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Illegal map line");
                }
                double cost = Double.parseDouble(parts[2]);
                if (cost<=0) {
                    throw new IllegalArgumentException("Cost must be positive");
                }
                map.addEdge(parts[0], parts[1], cost);
            }
        }
    }

    /*
    pre: none
    post: runs commands based on prompt until quit
     */
    public void run() {
        System.out.println(MENU);
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String[] words = in.nextLine().trim().split("\\s+");
            if (words[0].equals("quit")) {
                return;
            }
            String cmd = words[0];
            boolean isRoute = cmd.equals("route") && words.length == 3;
            boolean isHop = cmd.equals("hop") && words.length == 3;
            boolean isFrom = cmd.equals("from") && words.length == 2;
            boolean isAdd = cmd.equals("add") && words.length == 4;
            boolean isRemove = cmd.equals("remove") && words.length == 3;

            if (!isRoute && !isHop && !isFrom && !isAdd && !isRemove) {
                System.out.println(MENU);
            } else if (isAdd) {
                addPath(words[1], words[2], words[3]);
            } else if (!validPlaces(words)) {
                System.out.println("Unknown place.");
            } else if (isRoute) {
                map.dijkstra(words[1]);
                printPath(map.getPath(words[2]));
            } else if (isHop) {
                map.findUnweightedShortestPath(words[1]);
                printPath(map.getPath(words[2]));
            } else if (isRemove) {
                removePath(words[1], words[2]);
            } else {
                printCost(words[1]);
            }
        }
    }

    /*
    pre: start != null, end != null, costWords != null
    post: adds path or changes its cost
     */
    private void addPath(String start, String end, String costWords) {
        if (start == null || end == null || costWords == null) {
            throw new IllegalArgumentException("Params can't be null");
        }
        double cost = Double.parseDouble(costWords);
        if (cost > 0) {
            map.addEdge(start, end, cost);
            System.out.println("Added path.");
        } else {
            System.out.println("Cost must be positive.");
        }
    }

    /*
    pre: start's an existing vertex, end != null
    post: removes path from start to end
     */
    private void removePath(String start, String end) {
        if (!map.containsVert(start) || end == null) {
            throw new IllegalArgumentException("start must be on the map and end can't be null");
        }
        if (map.removeEdge(start, end)) {
            System.out.println("Removed path.");
        } else {
            System.out.println("No path.");
        }
    }

    /*
    pre: words != null
    post: returns whether every vertex name after in the command line's on the map
     */
    private boolean validPlaces(String[] words) {
        if (words == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        for (int i = 1; i < words.length; i++) { // check's only words[1] to end of list
            if (!map.containsVert(words[i])) {
                return false;
            }
        }
        return true;
    }

    /*
    pre: path != null
    post: prints each path and total cost
     */
    private void printPath(List<String> path) {
        if (path == null) {
            throw new IllegalArgumentException("Param can't be null");
        }
        if (path.isEmpty()) {
            System.out.println("No route.");
            return;
        }
        double tot = 0;
        for (int i = 0; i < path.size()-1; i++) {
            String curStart = path.get(i);
            String curEnd = path.get(i + 1);
            double curCost = map.getEdgeCost(curStart, curEnd);
            tot += curCost;
            System.out.println(" " + curStart + " " + curEnd + " " + curCost);
        }
        System.out.println("Total cost " + tot);
    }

    /*
    pre: start's a vertex
    post: prints cheapest cost from start to every other vertex
     */
    private void printCost(String start) {
        if (!map.containsVert(start)) {
            throw new IllegalArgumentException("Param must be an existing vertex");
        }
        map.dijkstra(start);
        for (String name : map.getVertNames()) {
            double curCost = map.getWeightedCostFromStart(name);
            if (curCost < 0) {
                System.out.println(" " + name + " unreachable");
            } else {
                System.out.println(" " + name + " " + curCost);
            }
        }
    }
}
