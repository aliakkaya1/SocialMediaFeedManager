public class MyHashSet<E> {
    private MyArrayList<E> list;

    public MyHashSet() {
        list = new MyArrayList<>();
    }

    public boolean add(E element) {
        if (contains(element)) {
            return false;
        }
        list.add(element);
        return true;
    }

    public boolean remove(E element) {
        return list.remove(element);
    }

    public boolean contains(E element) {
        return list.contains(element);
    }

    public int size() {
        return list.size();
    }

    public MyArrayList<E> toArray() {
        return list;
    }
}
