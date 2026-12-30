package dijkstrasmap.queues;

/**
 * Priority queue of nodes for Dijkstra. Smallest key comes out first
 */
public interface DijkstraQueue {

    /*
    pre: none
    post: returns true if queue's empty
     */
    boolean isEmpty();

    /*
    pre: curNode >= 0, key >= 0
    post: adds curNode with key or lowers its key. Lazy queues just add another copy
     */
    void push(int curNode, long key);

    /*
    pre: !isEmpty()
    post: removes and returns node with smallest key
     */
    int pop();
}
