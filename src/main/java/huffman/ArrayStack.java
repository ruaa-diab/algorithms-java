package huffman;

public class ArrayStack<T> {

    private final T[] arr;
    private int top;

    @SuppressWarnings("unchecked")
    public ArrayStack(int capacity) {
        arr = (T[]) new Object[capacity];
    }

    public void push(T data) {
        if (top == arr.length)
            throw new IllegalStateException("The stack is full");
        arr[top++] = data;
    }

    public T pop() {
        if (isEmpty())
            throw new IllegalStateException("The stack is empty");
        T data = arr[--top];
        arr[top] = null;
        return data;
    }

    public boolean isEmpty() {
        return top == 0;
    }
}
