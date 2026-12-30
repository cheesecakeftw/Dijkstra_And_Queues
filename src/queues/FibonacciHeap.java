package dijkstrasmap.queues;

import java.util.Arrays;

/**
 * Fibonacci heap stored in arrays indexed by node where children and roots are in
 * custom circular doubly linked lists
 */
public class FibonacciHeap implements DijkstraQueue {

    private static final int ISNT_PRESENT = -1;
    private static final int MAX_DEGREE = 64;

    private long[] keys;
    private int[] par;
    private int[] child;
    private int[] left;
    private int[] right;
    private int[] deg; // number of children or ISNT_PRESENT if the node isn't queued
    private boolean[] vis; // counts lost children
    private int[] byDeg = new int[MAX_DEGREE];
    private int min = ISNT_PRESENT;

    /*
    pre: numNodes >= 0
    post: constructs empty heap
     */
    public FibonacciHeap(int numNodes) {
        if (numNodes < 0) {
            throw new IllegalArgumentException("numNodes can't be negative");
        }
        keys = new long[numNodes];
        par = new int[numNodes];
        child = new int[numNodes];
        left = new int[numNodes];
        right = new int[numNodes];
        deg = new int[numNodes];
        vis = new boolean[numNodes];
        Arrays.fill(deg, ISNT_PRESENT);
    }

    /*
    pre: none
    post: returns whether heap's empty
     */
    @Override
    public boolean isEmpty() {
        return min == ISNT_PRESENT;
    }

    /*
    pre: 0 <= curNode < numNodes, key >= 0
    post: adds curNode with key or lowers its key if key's smaller
     */
    @Override
    public void push(int curNode, long key) {
        if (curNode < 0 || curNode >= deg.length || key < 0) {
            throw new IllegalArgumentException("Invalid key");
        }
        if (deg[curNode] == ISNT_PRESENT) {
            add(curNode, key);
        } else if (key < keys[curNode]) {
            lowerKey(curNode, key);
        }
    }

    /*
    pre: none
    post: adds curNode as root with no children
     */
    private void add(int curNode, long key) {
        keys[curNode] = key;
        child[curNode] = ISNT_PRESENT;
        deg[curNode] = 0;
        addRoot(curNode);
    }
    
    /*
    pre: none
    post: puts curNode in root list and updates min
     */
    private void addRoot(int curNode) {
        par[curNode] = ISNT_PRESENT;
        vis[curNode] = false;
        if (min == ISNT_PRESENT) {
            left[curNode]=curNode;
            right[curNode]=curNode;
            min = curNode;
        } else {
            putAfter(min, curNode);
            if (keys[curNode] < keys[min]) {
                min = curNode;
            }
        }
    }

    /*
    pre: none
    post: puts curNode to the right of idx
     */
    private void putAfter(int idx, int curNode) {
        int next = right[idx];
        left[curNode] = idx;
        right[curNode] = next;
        right[idx] = curNode;
        left[next] = curNode;
    }

    /*
    pre: none
    post: sets curNode's key and cuts it from its parent if it's now smaller
     */
    private void lowerKey(int curNode, long key) {
        keys[curNode] = key;
        int curPar = par[curNode];
        if (curPar != ISNT_PRESENT && key < keys[curPar]) {
            cut(curNode);
            cutVis(curPar);
        }
        if (key < keys[min]) {
            min = curNode;
        }
    }

    /*
    pre: none
    post: removes and returns node with smallest key
     */
    @Override
    public int pop() {
        int curMin = min;
        while (child[curMin] != ISNT_PRESENT) {
            cut(child[curMin]);
        }
        int otherRoot = right[curMin];
        remove(curMin);
        deg[curMin] = ISNT_PRESENT;
        if (otherRoot == curMin) {
            min = ISNT_PRESENT;
        } else {
            mergeRoots(otherRoot);
        }
        return curMin;
    }

    /*
    pre: none
    post: unlinks curNode from nodes around it
     */
    private void remove(int curNode) {
        right[left[curNode]] = right[curNode];
        left[right[curNode]] = left[curNode];
    }

    /*
    pre: none
    post: moves curNode to root list
     */
    private void cut(int curNode) {
        int curPar = par[curNode];
        if (right[curNode] == curNode) {
            child[curPar] = ISNT_PRESENT;
        } else {
            if (child[curPar] == curNode) {
                child[curPar] = right[curNode];
            }
            remove(curNode);
        }
        deg[curPar]--;
        addRoot(curNode);
    }

    /*
    pre: none
    post: marks curNode as visited it's the first loss or cuts it and continues on its parent
     */
    private void cutVis(int curNode) {
        while (par[curNode] != ISNT_PRESENT && vis[curNode]) {
            int curPar = par[curNode];
            cut(curNode);
            curNode = curPar;
        }
        if (par[curNode] != ISNT_PRESENT) {
            vis[curNode] = true;
        }
    }

    /*
    pre: none
    post: merges roots till no two have same degrees
     */
    private void mergeRoots(int start) {
        Arrays.fill(byDeg, ISNT_PRESENT);
        right[left[start]] = ISNT_PRESENT; // break circle to avoid repeating
        int next=0;
        for (int root = start; root != ISNT_PRESENT; root = next) {
            next = right[root]; // merging can overdo links
            place(root);
        }
        min = ISNT_PRESENT;
        for (int root : byDeg) {
            if (root != ISNT_PRESENT) {
                addRoot(root);
            }
        }
    }

    /*
    pre: none
    post: merges w with roots in byDeg until its deg is free and stores it there
     */
    private void place(int w) {
        int curDegree = deg[w];
        while (byDeg[curDegree] != ISNT_PRESENT) {
            int l = byDeg[curDegree];
            if (keys[l] < keys[w]) {
                int swap = w;
                w = l;
                l = swap;
            }
            putUnder(l, w);
            byDeg[curDegree] = ISNT_PRESENT;
            curDegree++;
        }
        byDeg[curDegree] = w;
    }

    /*
   pre: none
   post: makes l a child of w
    */
    private void putUnder(int l, int w) {
        par[l] = w;
        vis[l] = false;
        if (child[w] == ISNT_PRESENT) {
            left[l]=l;
            right[l]=l;
            child[w] = l;
        } else {
            putAfter(child[w], l);
        }
        deg[w]++;
    }
}
