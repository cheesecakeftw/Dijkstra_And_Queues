package dijkstrasmap.queues;

import java.util.Arrays;

/**
 * Radix heap: Entries are placed in buckets based on the highest bit where their key differs
 * from the last min
 */
public class RadixHeap implements DijkstraQueue {

    private static final int NUM_BUCKETS = 65;
    private static final int SZ = 8;

    /**
     *  List of nodes and their keys
     */
    private static class Bucket {
        int[] nodes = new int[SZ];
        long[] keys = new long[SZ];
        int size;
    }

    private Bucket[] buckets = new Bucket[NUM_BUCKETS];
    private int size;
    private long curMin;

    /*
    pre: none
    post: constructs empty heap
     */
    public RadixHeap() {
        for (int i = 0; i < NUM_BUCKETS; i++) {
            buckets[i] = new Bucket();
        }
    }

    /*
    pre: none
    post: returns true if heap's empty
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /*
    pre: key >= last popped node's key
    post: adds curNode with it's key
     */
    @Override
    public void push(int curNode, long key) {
        if (key < curMin) {
            throw new IllegalArgumentException("current key can't be below "
                    + "last popped key");
        }
        int index = getBucket(key);
        Bucket curBucket = buckets[index];
        put(curBucket, curNode, key);
        size++;
    }

    /*
    pre: none
    post: adds curNode and key to curBucket and resizes arrays if needed
     */
    private void put(Bucket curBucket, int curNode, long key) {
        if (curBucket.size == curBucket.keys.length) {
            curBucket.nodes = Arrays.copyOf(curBucket.nodes, 2 * curBucket.size);
            curBucket.keys = Arrays.copyOf(curBucket.keys, 2 * curBucket.size);
        }
        curBucket.nodes[curBucket.size] = curNode;
        curBucket.keys[curBucket.size] = key;
        curBucket.size++;
    }

    /*
    pre: none
    post: removes and returns node with smallest key
     */
    @Override
    public int pop() {
        if (buckets[0].size == 0) {
            refillBucket();
        }
        Bucket curFirst = buckets[0];
        curFirst.size--;
        size--;
        int last = curFirst.size;
        return curFirst.nodes[last];
    }

    /*
    pre: none
    post: returns position of highest bit where key and curMin differ and 0 otherwise
     */
    private int getBucket(long key) {
        long diffBits = key ^ curMin;
        int leadingZ = Long.numberOfLeadingZeros(diffBits);
        return 64 - leadingZ;
    }

    /*
    pre: none
    post: swaps entries of first non empty bucket downwards to bucket 0 so it has min
     */
    private void refillBucket() {
        Bucket curBucket = getBucket();
        curMin = getMinKey(curBucket);
        for (int i = 0; i < curBucket.size; i++) {
            int curNode = curBucket.nodes[i];
            long curKey = curBucket.keys[i];
            int idx = getBucket(curKey);
            Bucket tgt = buckets[idx];
            put(tgt, curNode, curKey);
        }
        curBucket.size = 0;
    }

    /*
    pre: none
    post: returns first non-empty bucket
     */
    private Bucket getBucket() {
        int i = 1; //doesn't count bucket 0
        while (buckets[i].size == 0) {
            i++;
        }
        return buckets[i];
    }

    /*
    pre: none
    post: returns bucket's smallest key
     */
    private long getMinKey(Bucket bucket) {
        long min = bucket.keys[0];
        for (int i = 1; i < bucket.size; i++) {
            long curKey = bucket.keys[i];
            min = Math.min(min, curKey);
        }
        return min;
    }
}
