package dijkstrasmap.queues;

import java.util.Arrays;

/**
 * 4-ary min heap or D-Heap
 */
public class DHeap implements DijkstraQueue {

    private static final int ISNT_PRESENT = -1;
    private static final int NUM_CHILDREN = 4;
    private int[] nodes;
    private long[] keys; //sorted based on this (represents distance)
    private int size;
    private int[] pos; //idx of each node

    /*
    pre: numNodes >= 0
    post: constructs empty heap for nodes 0 to numNodes - 1
     */
    public DHeap(int numNodes) {
        if (numNodes < 0) {
            throw new IllegalArgumentException("numNodes can't be negative");
        }
        nodes = new int[numNodes];
        keys = new long[numNodes];
        pos = new int[numNodes];
        Arrays.fill(pos, ISNT_PRESENT);
    }

    /*
    pre: none
    post: returns whether the heap's empty
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /*
    pre: 0 <= curNode < numNodes, key >= 0
    post: adds curNode with key or lowers its key
     */
    @Override
    public void push(int curNode, long key) {
        if (curNode < 0 || curNode >= pos.length || key < 0) {
            throw new IllegalArgumentException("Invalid curNode or key");
        }
        int curPos = pos[curNode];
        if (curPos == ISNT_PRESENT) {
            size++;
            shiftUp(size - 1, curNode, key);
        } else if (key < keys[curPos]) {
            shiftUp(curPos, curNode, key);
        }
    }

    /*
    pre: none
    post: removes and returns node with smallest key
     */
    @Override
    public int pop() {
        int min = nodes[0];
        pos[min] = ISNT_PRESENT;
        size--;
        if (size > 0) {
            shiftDown(nodes[size], keys[size]);
        }
        return min;
    }

    /*
    pre: none
    post: stores curNode and key at some idx
     */
    private void put(int idx, int curNode, long key) {
        nodes[idx] = curNode;
        keys[idx] = key;
        pos[curNode] = idx;
    }

    /*
    pre: none
    post: puts item at idx and swaps higher so that no parent's key is bigger
     */
    private void shiftUp(int idx, int item, long key) {
        int par = (idx - 1) / NUM_CHILDREN;
        // while parent's bigger, move it down into idx and go up to where it was
        while (idx > 0 && keys[par] > key) {
            put(idx, nodes[par], keys[par]);
            idx = par;
            par = (idx - 1) / NUM_CHILDREN;
        }
        put(idx, item, key);
    }

    /*
    pre: none
    post: puts item at top and swaps lower if needed so that no child's key is smaller
     */
    private void shiftDown(int item, long key) {
        int idx = 0;
        int min = getMinChild(idx);
        // while smallest child's smaller, move it up into idx and go down to where it was
        while (min < size && keys[min] < key) {
            put(idx, nodes[min], keys[min]);
            idx = min;
            min = getMinChild(idx);
        }
        put(idx, item, key);
    }

    /*
    pre: none
    post: returns idx of item at curParent's smallest child
     */
    private int getMinChild(int curParent) {
        int firstChild = curParent * NUM_CHILDREN + 1;
        int lastChild = Math.min(firstChild + NUM_CHILDREN, size);
        int min = firstChild;
        for (int c = firstChild + 1; c < lastChild; c++) {
            if (keys[c] < keys[min]) {
                min = c;
            }
        }
        return min;
    }
}
