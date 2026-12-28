package shortestpath;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.StreamTokenizer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The cities and the roads between them, read from a text file:
 * the number of cities and roads, then "id x y" for each city, then "from to" for each road.
 */
public class RoadMap {

    private final City[] cities;
    private final List<Edge>[] graph;

    @SuppressWarnings("unchecked")
    public RoadMap(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            StreamTokenizer in = new StreamTokenizer(reader);
            cities = new City[nextInt(in)];
            graph = new List[cities.length];
            int roads = nextInt(in);

            for (int i = 0; i < cities.length; i++) {
                int id = nextInt(in);
                if (id != i)
                    throw new IOException("Expected city " + i + " but found " + id);
                cities[i] = new City(id, nextInt(in), nextInt(in));
                graph[i] = new ArrayList<>();
            }

            for (int i = 0; i < roads; i++) {
                int from = nextInt(in);
                int to = nextInt(in);
                double length = cities[from].distanceTo(cities[to]);
                graph[from].add(new Edge(to, length));
                graph[to].add(new Edge(from, length));
            }
        }
    }

    private static int nextInt(StreamTokenizer in) throws IOException {
        if (in.nextToken() != StreamTokenizer.TT_NUMBER)
            throw new EOFException("The map file ended early or has text where a number should be");
        return (int) in.nval;
    }

    public City[] cities() {
        return cities;
    }

    public List<Edge>[] graph() {
        return graph;
    }

    public Route shortestPath(int source, int target) {
        return DijkstraSolver.findShortestPath(graph, source, target);
    }
}
