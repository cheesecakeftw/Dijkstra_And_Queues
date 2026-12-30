package dijkstrasmap.queues;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary min heap
 */
public class BinaryHeap implements DijkstraQueue {

    /**
     * Class maintaining a node and its key
     */
    private static class Entry {
        private long key; //sorted based on this (represents distance)
        private int node;

        /*
        pre: none
        post: constructs entry for node with key
         */
        private Entry(long key, int node) {
            this.key = key;
            this.node = node;
        }
    }

    private static final int NUM_CHILDREN = 2;
    private List<Entry> nums = new ArrayList<>();

    /*
    pre: none
    post: returns whether the heap's empty
     */
    @Override
    public boolean isEmpty() {
        return nums.isEmpty();
    }

    /*
    pre: curNode >= 0, key >= 0
    post: adds curNode with key
     */
    @Override
    public void push(int curNode, long key) {
        if (curNode < 0 || key < 0) {
            throw new IllegalArgumentException("Params can't be negative");
        }
        Entry item = new Entry(key, curNode);
        nums.add(item);
        shiftUp(nums.size() - 1, item);
    }

    /*
    pre: !isEmpty()
    post: removes and returns node with smallest key
     */
    @Override
    public int pop() {
        Entry curMin = nums.get(0);
        Entry last = nums.remove(nums.size() - 1);
        if (!nums.isEmpty()) {
            shiftDown(last);
        }
        return curMin.node;
    }

    /*
    pre: none
    post: puts item at idx and swaps higher so that no parent's key is bigger
     */
    private void shiftUp(int pos, Entry item) {
        int par = (pos - 1) / NUM_CHILDREN;
        // swap upwards with parents while parents are bigger
        while (pos > 0 && nums.get(par).key > item.key) {
            nums.set(pos, nums.get(par));
            pos = par;
            par = (pos - 1) / NUM_CHILDREN;
        }
        nums.set(pos, item);
    }

    /*
    pre: none
    post: puts item at top and swaps lower if needed so that no child's key is smaller
     */
    private void shiftDown(Entry item) {
        int pos = 0;
        int min = getMinChild(pos);
        // swap downwards with children while item is bigger
        while (min < nums.size() && nums.get(min).key < item.key) {
            nums.set(pos, nums.get(min));
            pos = min;
            min = getMinChild(pos);
        }
        nums.set(pos, item);
    }

    /*
    pre: curParent >= 0
    post: returns index of item at curParent's smallest child
     */
    private int getMinChild(int curParent) {
        int firstChild = curParent * NUM_CHILDREN + 1;
        int lastChild = Math.min(firstChild + NUM_CHILDREN, nums.size());
        int min = firstChild;
        for (int child = firstChild + 1; child < lastChild; child++) {
            if (nums.get(child).key < nums.get(min).key) {
                min = child;
            }
        }
        return min;
    }
}
