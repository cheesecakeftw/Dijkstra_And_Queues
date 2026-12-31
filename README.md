# Dijkstra's Algorithm and 4 Types of Queues

## About The Project

Dijkstra's algorithm finds the cheapest path in a weighted graph. Most of its speed depends on the
priority queue used in its implementation. This project has:

- A command line interface for Dijkstra's Algorithm
- Four priority queues written from scratch (Binary Heap, D-Heap, Fibonacci Heap and Radix Heap)
- A benchmark that compares the four queues on a randomly created street grid

## Getting Started

### Prerequisites

JDK 17 or newer. Check version with:

```sh
java -version
```

### Installation

```sh
git clone https://github.com/cheesecakeftw/Dijkstra_And_Queues.git
cd Dijkstra_And_Queues
javac -d out src/*.java src/queues/*.java
```

### Running

```sh
java -cp out dijkstrasmap.Main             # route planner with in-built example map
java -cp out dijkstrasmap.Main map.txt     # route planner with your own map file
java -cp out dijkstrasmap.Main bench       # Benchmark to compare the different queues
java -cp out dijkstrasmap.Main test        # run tests
```

## Usage

### CLI commands

![Command line interface](images/command%20line%20interface.png)

### Example

Cheapest route from `s` to `x` on the example map:

```
route s x
 s y 5.0
 y t 3.0
 t x 1.0
Total cost 9.0
```

### Using a custom map file

Make a text file with one path per line with each line in the format [from] [to] [cost]:
```
a b 5
```

Paths are one way and costs must be positive. Names can't include spaces and changes from `add`
and `remove` aren't saved to the original file.

## Benchmark Results

The benchmark test runs Dijkstra on a 400 x 400 street grid (160,000 nodes) with costs for paths ranging between 100 to 200.
Each run takes the median of 10 searches to find the timing benchmark. The Path Finder uses `Graph` and Java's `PriorityQueue` which is based on a binary min-heap. The four queues are used only by the
benchmark and tests.

Example run on my computer:

![Benchmark](images/bench.png)


From fastest to slowest (from the median of 5 runs):

1. Radix Heap, 7.6 ms
2. D-Heap, 9.6 ms
3. Binary Heap, 12.7 ms
4. Fibonacci Heap, 27.8 ms

Radix Heap was roughly 3.5 times faster than Fibonacci Heap.

### How the queues work

- **Binary Heap:** binary min heap that adds a copy of a node instead of lowering a key
- **D-Heap:** 4-ary min heap that tracks where each node is and it can lower keys
- **Fibonacci Heap:** group of trees that are only merged on calling pop
- **Radix Heap:** buckets sorted by bits where keys can't be lesser in value than the last one popped

### Comparison

- **Radix Heap is fastest:** It puts keys in buckets by their bits instead of comparing them up and
  down a tree like in the other heaps which constantly shift elements. It only works because Dijkstra never adds a key smaller than the last one popped because of the way it works
- **D-Heap is the second fastest:** It has 4 children per node which makes the tree shallower than a binary one. That means that it has to shift elements up and down lesser. For its implementation we use  plain arrays.
- **Binary Heap is the second slowest:** It stores an object for every entry and keeps old copies too. That is why it's slower than the D-Heap. Also, it requires more shifting since each node can only have at most 2 children.
- **Fibonacci Heap is slowest:** It has the best bound for lowering a key but that doesn't help much on this grid because only about 1 in 5 nodes have to have their key lowered since path costs aren't that variable. Each pop also has to merge trees and follow many links between nodes making it slower than the other three.

Note: These results are for one kind of graph on one computer. A graph with many more edges per node would
lower keys more often and could change the gaps.

## Tests

The tests check the correctness of the paths found by `Graph` and that all four queues return nodes in the correct order and find
the same distances. 

![Tests](images/test.png)

([Back to top](#dijkstras-algorithm-and-4-types-of-queues))
