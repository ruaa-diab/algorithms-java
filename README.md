# Algorithms in Java

Two projects from my algorithms course at Birzeit University: shortest paths on a road map of the United States, and a file compressor. The algorithms, the heaps and the stack are written by hand, and each project has a small JavaFX window.

![Shortest route from the northwest corner of the US to the tip of Florida](docs/map.png)

## Shortest path

Dijkstra's algorithm on 87,575 cities and 121,961 roads. Click two cities and it draws the shortest route between them. The one in the picture goes through 716 cities.

A search takes about 12 ms on average. Two things keep it fast:

- **A heap that knows where each city is.** When a shorter way to a city turns up, the city moves up from its place instead of being added a second time. The heap never holds more than one entry for each city.
- **Stopping early.** Once the target comes out of the heap, nothing can beat its distance, so the search ends there.

I compared 2,000 random routes on the full map with a second solver, and every distance matched.

The map is `usa.txt` from [Princeton's map routing assignment](https://www.cs.princeton.edu/courses/archive/spr03/cs226/assignments/map.html). Save it in the project folder, then:

```bash
mvn javafx:run
```

## Huffman compression

Bytes that appear often get short codes and rare ones get long codes, so the file takes less space. No code is the start of another, so the bits need no separators.

| File | Before | After |
|---|---|---|
| `usa.txt`, the map above | 4.26 MB | 1.75 MB |

The compressed file has everything needed to undo it:

```
original extension | original size | tree size in bits | tree | data
```

The tree is saved in post-order, 9 bits for a leaf and 1 bit for a parent, and a stack puts it back together. The original size tells the decompressor where to stop, because the last byte is usually filled up with extra zeros.

Files that are already compressed, like JPG or ZIP, won't get smaller, and can even grow a little.

```bash
mvn javafx:run -Dapp=huffman.HuffmanApp
```

## Tests

```bash
mvn test
```

You need JDK 17 or newer and Maven. Dijkstra has to agree with Floyd-Warshall on 2,000 random maps. The compressor has to give back 500 random files exactly, and also the awkward ones: an empty file, one byte repeated, and zeros at the end.
