import java.util.Objects;

public class MyHashMap<K, V> {
    private static final int INITIAL_CAPACITY = 10;
    private Entry<K, V>[] table;
    private int size;

    private static class Entry<K, V> {
        K key;
        V value;
        boolean isDeleted;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
            this.isDeleted = false;
        }
    }

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        this.table = new Entry[INITIAL_CAPACITY];
        this.size = 0;
    }

    private int getIndex(K key) {
        return Math.abs(Objects.hashCode(key)) % table.length;
    }

    public void put(K key, V value) {
        if (size >= table.length * 0.75) { // Resize when load factor exceeds 0.75
            resize();
        }

        int index = getIndex(key);
        while (table[index] != null) {
            if (!table[index].isDeleted && table[index].key.equals(key)) {
                table[index].value = value;
                return; // Do not increment size for updates
            }
            index = (index + 1) % table.length;
        }

        table[index] = new Entry<>(key, value);
        size++;
    }

    public V get(K key) {
        int index = getIndex(key);
        while (table[index] != null) {
            if (!table[index].isDeleted && table[index].key.equals(key)) {
                return table[index].value;
            }
            index = (index + 1) % table.length;
        }
        return null;
    }

    public void remove(K key) {
        int index = getIndex(key);
        while (table[index] != null) {
            if (!table[index].isDeleted && table[index].key.equals(key)) {
                table[index].isDeleted = true;
                size--;
                return;
            }
            index = (index + 1) % table.length;
        }
    }

    public boolean containsKey(K key) {
        int index = getIndex(key);
        while (table[index] != null) {
            if (!table[index].isDeleted && table[index].key.equals(key)) {
                return true;
            }
            index = (index + 1) % table.length;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] oldTable = table;
        table = new Entry[table.length * 2];
        size = 0;

        for (Entry<K, V> entry : oldTable) {
            if (entry != null && !entry.isDeleted) {
                put(entry.key, entry.value);
            }
        }
    }

    public int size() {
        return size;
    }
}