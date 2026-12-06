import java.util.ArrayList;

public final class MinHeap<T extends Comparable<T>> {
    // generic min heap class
    private final ArrayList<T> heap;

    public MinHeap() {
        this.heap = new ArrayList<>();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    public void push(T x) {
        int i = heap.size();
        heap.add(x);
        while(i > 0){
            int parent = (i - 1) >>> 1;
            T p = heap.get(parent);
            if(x.compareTo(p) >= 0) break;
            heap.set(i, p);
            i = parent;
        }
        heap.set(i, x);
    }

    public T pop() {
        int n = heap.size();
        if(n == 0) return null;
        T min = heap.get(0);
        T x = heap.remove(n - 1);
        if(n == 1) return min;
        int i = 0; int half = heap.size() >>> 1; // nodes with children
        while(i < half){
            int left = (i << 1) + 1; int right = left + 1;
            int smallest = left;
            T child = heap.get(left);
            if(right < heap.size()){
                T rightChild = heap.get(right);
                if(rightChild.compareTo(child) < 0){
                    smallest = right;
                    child = rightChild;
                }
            }
            if(x.compareTo(child) <= 0) break;
            heap.set(i, child);
            i = smallest;
        }
        heap.set(i, x);
        return min;
    }

    public T peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }
}
