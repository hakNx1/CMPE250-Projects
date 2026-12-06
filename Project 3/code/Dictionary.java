public class Dictionary<V> {

    private static final class Entry<V> {
        final String key;
        // cache hash to avoid recomputation
        final int hash;
        V value;
        Entry<V> next;

        Entry(String key, int hash, V value, Entry<V> next) {
            this.key = key;
            this.hash = hash;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<V>[] table;
    private int size;
    private int threshold;
    private static final float LOAD_FACTOR = 0.75f;
    private static final int INITIAL_CAPACITY = 32;

    @SuppressWarnings("unchecked")
    public Dictionary() {
        this.table = (Entry<V>[]) new Entry[INITIAL_CAPACITY];
        this.threshold = (int) (INITIAL_CAPACITY * LOAD_FACTOR);
    }

    // optimized hash function
    private static int hash(String key) {
        if (key == null) return 0;
        int h = key.hashCode();
        h ^= (h >>> 16);
        h ^= (h >>> 8);
        return h;
    }

    private static int getIndex(int hash, int length) {
        return hash & (length - 1);
    }

    public void put(String key, V value) {
        int h = hash(key);
        int idx = getIndex(h, table.length);
        // fast path: check first node with cached hash
        Entry<V> first = table[idx];
        if (first != null) {
            if (first.hash == h && first.key.equals(key)) {
                first.value = value;
                return;
            }
            // check rest of chain
            for (Entry<V> e = first.next; e != null; e = e.next) {
                if (e.hash == h && e.key.equals(key)) {
                    e.value = value;
                    return;
                }
            }
        }
        // add new entry at head with cached hash
        table[idx] = new Entry<>(key, h, value, first);
        if (++size > threshold) {
            resize();
        }
    }

    public V get(String key) {
        int h = hash(key);
        int idx = getIndex(h, table.length);
        // optimized traversal with hash comparison first
        for (Entry<V> e = table[idx]; e != null; e = e.next) {
            if (e.hash == h && e.key.equals(key)) {
                return e.value;
            }
        }
        return null;
    }

    // optimized for the common case in pathfinding
    public boolean containsKey(String key) {
        int h = hash(key);
        int idx = getIndex(h, table.length);
        for (Entry<V> e = table[idx]; e != null; e = e.next) {
            if (e.hash == h && e.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int oldCapacity = table.length;
        int newCapacity = oldCapacity << 1;
        Entry<V>[] newTable = (Entry<V>[]) new Entry[newCapacity];
        // optimized rehashing using cached hashes
        for (int i = 0; i < oldCapacity; i++) {
            Entry<V> e = table[i];
            while (e != null) {
                Entry<V> next = e.next;
                int newIdx = getIndex(e.hash, newCapacity); // Use cached hash!

                e.next = newTable[newIdx];
                newTable[newIdx] = e;
                e = next;
            }
        }

        table = newTable;
        threshold = (int) (newCapacity * LOAD_FACTOR);
    }

    public void remove(String key) {
        int h = hash(key);
        int idx = getIndex(h, table.length);
        Entry<V> e = table[idx];
        Entry<V> prev = null;

        while (e != null) {
            if (e.hash == h && e.key.equals(key)) {
                if (prev == null) {
                    table[idx] = e.next;
                } else {
                    prev.next = e.next;
                }
                size--;
                return;
            }
            prev = e;
            e = e.next;
        }
    }

    public int size() {
        return size;
    }
}
