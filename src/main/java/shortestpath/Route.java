package shortestpath;

import java.util.List;

/** The cities on the way, in order, and the total distance. */
public record Route(List<Integer> cities, double distance) {
}
