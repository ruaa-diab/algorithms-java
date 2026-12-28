package shortestpath;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraSolverTest {

    @Test
    void takesTheDetourWhenItIsShorter() {
        List<Edge>[] graph = emptyGraph(3);
        road(graph, 0, 2, 10);
        road(graph, 0, 1, 3);
        road(graph, 1, 2, 4);

        Route route = DijkstraSolver.findShortestPath(graph, 0, 2);
        assertEquals(List.of(0, 1, 2), route.cities());
        assertEquals(7, route.distance());
    }

    @Test
    void sameCityCostsNothing() {
        Route route = DijkstraSolver.findShortestPath(emptyGraph(1), 0, 0);
        assertEquals(List.of(0), route.cities());
        assertEquals(0, route.distance());
    }

    @Test
    void noRoadMeansNoRoute() {
        assertNull(DijkstraSolver.findShortestPath(emptyGraph(2), 0, 1));
    }

    /** Small maps with many roads: cities keep getting shorter distances while they wait in the heap. */
    @Test
    void agreesWithFloydWarshallOnRandomMaps() {
        Random random = new Random(1);
        for (int round = 0; round < 2000; round++) {
            int n = 2 + random.nextInt(12);
            List<Edge>[] graph = emptyGraph(n);
            for (int i = 0; i < n * 3; i++)
                road(graph, random.nextInt(n), random.nextInt(n), 1 + random.nextInt(50));

            double[][] expected = floydWarshall(graph);
            for (int target = 0; target < n; target++) {
                Route route = DijkstraSolver.findShortestPath(graph, 0, target);
                if (expected[0][target] == Double.POSITIVE_INFINITY) {
                    assertNull(route);
                } else {
                    assertEquals(expected[0][target], route.distance());
                    assertEquals(route.distance(), lengthOf(route, graph));
                }
            }
        }
    }

    @Test
    void readsAMapFile(@TempDir Path folder) throws IOException {
        Path file = folder.resolve("map.txt");
        Files.writeString(file, "3 2\n\n 0 0 0\n 1 3 4\n 2 3 10\n\n 0 1\n 1 2\n");
        Route route = new RoadMap(file).shortestPath(0, 2);
        assertEquals(List.of(0, 1, 2), route.cities());
        assertEquals(11, route.distance(), 1e-9);
    }

    @SuppressWarnings("unchecked")
    private static List<Edge>[] emptyGraph(int n) {
        List<Edge>[] graph = new List[n];
        Arrays.setAll(graph, i -> new ArrayList<>());
        return graph;
    }

    private static void road(List<Edge>[] graph, int a, int b, double cost) {
        graph[a].add(new Edge(b, cost));
        graph[b].add(new Edge(a, cost));
    }

    private static double lengthOf(Route route, List<Edge>[] graph) {
        double total = 0;
        for (int i = 0; i + 1 < route.cities().size(); i++) {
            int next = route.cities().get(i + 1);
            total += graph[route.cities().get(i)].stream().filter(e -> e.to() == next).mapToDouble(Edge::cost).min().orElseThrow();
        }
        return total;
    }

    private static double[][] floydWarshall(List<Edge>[] graph) {
        int n = graph.length;
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(d[i], Double.POSITIVE_INFINITY);
            for (Edge e : graph[i])
                d[i][e.to()] = Math.min(d[i][e.to()], e.cost());
            d[i][i] = 0;
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
        return d;
    }
}
