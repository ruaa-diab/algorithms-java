package huffman;

/** A min heap in an array. The root is at index 1, so the children of k are 2k and 2k + 1. */
public class MinHeap<T extends Comparable<T>> {

    private final T[] arr;
    private int size;

    @SuppressWarnings("unchecked")
    public MinHeap(int capacity) {
        arr = (T[]) new Comparable[capacity + 1];
    }

    public int getSize() {
        return size;
    }

    public void add(T data) {
        arr[++size] = data;
        swim(size);
    }

    public T removeMin() {
        if (size == 0)
            throw new IllegalStateException("The heap is empty");
        T min = arr[1];
        swap(1, size);
        arr[size--] = null;
        sink(1);
        return min;
    }

    private void swim(int k) {
        while (k > 1 && less(k, k / 2)) {
            swap(k / 2, k);
            k /= 2;
        }
    }

    private void sink(int k) {
        while (2 * k <= size) {
            int child = 2 * k;
            if (child < size && less(child + 1, child))
                child++;
            if (!less(child, k))
                break;
            swap(k, child);
            k = child;
        }
    }

    private boolean less(int i, int j) {
        return arr[i].compareTo(arr[j]) < 0;
    }

    private void swap(int i, int j) {
        T temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}
