package shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DijkstraSolver {

    /** Returns the shortest route, or null if there's no way to get there. */
    public static Route findShortestPath(List<Edge>[] graph, int source, int target) {
        double[] distance = new double[graph.length];
        int[] previous = new int[graph.length];
        boolean[] visited = new boolean[graph.length];

        Arrays.fill(distance, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distance[source] = 0;

        MinHeap heap = new MinHeap(graph.length);
        heap.insertOrDecrease(source, 0);

        while (!heap.isEmpty()) {
            int city = heap.extractMin();
            visited[city] = true;

            // the closest city left can't get any closer, so if it's the target we're done
            if (city == target)
                break;

            for (Edge edge : graph[city]) {
                int next = edge.to();
                double throughCity = distance[city] + edge.cost();
                if (!visited[next] && throughCity < distance[next]) {
                    distance[next] = throughCity;
                    previous[next] = city;
                    heap.insertOrDecrease(next, throughCity);
                }
            }
        }

        if (!visited[target])
            return null;

        List<Integer> path = new ArrayList<>();
        for (int at = target; at != -1; at = previous[at])
            path.add(at);
        Collections.reverse(path);
        return new Route(path, distance[target]);
    }
}
