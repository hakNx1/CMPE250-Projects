public class Dictionary<V> {

    // node in the bucket
    public static class Node<V> {
        String key;
        V value;
        Node<V> next;

        Node(String key, V value, Node<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    public static final int[] SIZES = {
            16, 32, 64, 128, 256, 512, 1024, 2048, 4096, 8192, 16384,
            32768, 65536, 131072, 262144, 524288
    };

    public Node<V>[] table;
    public int capacity;
    public int size;
    public final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public Dictionary() {
        this.capacity = SIZES[0];
        this.table = (Node<V>[]) new Node[capacity];
        this.size = 0;
    }

    // 64-bit polynomial hash for strings
    public long hash64(String s) {
        long h = 0;
        for (int i = 0; i < s.length(); i++) {
            h = h * 131 + s.charAt(i);
        }
        return h & 0x7fffffffffffffffL; // ensure positive
    }

    public int index(String key) {
        return (int)(hash64(key) & (capacity - 1));
    }

    public int nextCapacity(int minCapacity) {
        for (int next_size : SIZES) {
            if (next_size >= minCapacity) return next_size;
        }
        return SIZES[SIZES.length - 1] * 2; // should not happen
    }

    public void put(String key, V value) {
        if (size >= capacity * LOAD_FACTOR) resize();
        // find its bucket
        int idx = index(key);
        Node<V> head = table[idx];
        // try to put it into correct location
        for (Node<V> cur = head; cur != null; cur = cur.next) {
            if (cur.key.equals(key)) {
                cur.value = value;
                return;
            }
        }
        table[idx] = new Node<>(key, value, head);
        size++;
    }

    public V get(String key) {
        // get the bucket and traverse it until it is found
        int idx = index(key);
        for (Node<V> cur = table[idx]; cur != null; cur = cur.next) {
            if (cur.key.equals(key)) return cur.value;
        }
        return null;
    }

    public void remove(String key) {
        // get the bucket and delete the found element by adjusting next values
        int idx = index(key);
        Node<V> cur = table[idx], prev = null;

        while (cur != null) {
            if (cur.key.equals(key)) {
                if (prev == null) table[idx] = cur.next;
                else prev.next = cur.next;
                size--;
                return;
            }
            prev = cur;
            cur = cur.next;
        }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<V>[] oldTable = table;
        int oldCapacity = capacity;
        // pick a new size
        capacity = nextCapacity(capacity * 2);
        table = (Node<V>[]) new Node[capacity]; // our new table
        size = 0;
        // copy the old elements
        for (int i = 0; i < oldCapacity; i++) {
            for (Node<V> cur = oldTable[i]; cur != null; cur = cur.next) {
                put(cur.key, cur.value);
            }
        }
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    public void clear() {
        table = (Node<V>[]) new Node[SIZES[0]];
        capacity = SIZES[0];
        size = 0;
    }
}
