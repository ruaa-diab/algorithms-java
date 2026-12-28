package shortestpath;

import java.util.Arrays;

/**
 * A heap of cities, with the closest one on top.
 * It remembers where each city sits, so a city that gets a shorter distance can move up from its place.
 */
public class MinHeap {

    private static final int NOT_IN_HEAP = -1;

    private final int[] heap;
    private final int[] position;
    private final double[] distances;
    private int size;

    public MinHeap(int capacity) {
        heap = new int[capacity];
        position = new int[capacity];
        distances = new double[capacity];
        Arrays.fill(position, NOT_IN_HEAP);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Adds the city, or moves it up if it's already here with a longer distance. */
    public void insertOrDecrease(int city, double distance) {
        if (position[city] == NOT_IN_HEAP) {
            heap[size] = city;
            position[city] = size;
            size++;
        } else if (distance >= distances[city]) {
            return;
        }
        distances[city] = distance;
        upHeap(position[city]);
    }

    public int extractMin() {
        if (isEmpty())
            throw new IllegalStateException("The heap is empty");
        int min = heap[0];
        size--;
        swap(0, size);
        position[min] = NOT_IN_HEAP;
        downHeap(0);
        return min;
    }

    private void upHeap(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (!closer(i, parent))
                break;
            swap(i, parent);
            i = parent;
        }
    }

    private void downHeap(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int smallest = i;

            if (left < size && closer(left, smallest))
                smallest = left;
            if (right < size && closer(right, smallest))
                smallest = right;
            if (smallest == i)
                break;

            swap(i, smallest);
            i = smallest;
        }
    }

    private boolean closer(int i, int j) {
        return distances[heap[i]] < distances[heap[j]];
    }

    private void swap(int i, int j) {
        int temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
        position[heap[i]] = i;
        position[heap[j]] = j;
    }
}
