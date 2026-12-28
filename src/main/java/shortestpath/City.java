package shortestpath;

public record City(int id, int x, int y) {

    public double distanceTo(City other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}
