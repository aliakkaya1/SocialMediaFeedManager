public class MyPriorityQueue<E extends Comparable<E>> {
    private MyArrayList<E> heap;

    public MyPriorityQueue() {
        heap = new MyArrayList<>();
    }

    public void add(E element) {
        heap.add(element);
        siftUp(heap.size() - 1);
    }

    public E poll() {
        if (heap.size() == 0) {
            return null;
        }
        E result = heap.get(0);
        E last = heap.remove(heap.size() - 1);
        if (heap.size() > 0) {
            heap.set(0, last);
            siftDown(0);
        }
        return result;
    }

    public boolean isEmpty() {
        return heap.size() == 0;
    }

    private void siftUp(int index) {
        E element = heap.get(index);
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            E parent = heap.get(parentIndex);
            if (element.compareTo(parent) >= 0) {
                break;
            }
            heap.set(index, parent);
            index = parentIndex;
        }
        heap.set(index, element);
    }

    private void siftDown(int index) {
        int size = heap.size();
        E element = heap.get(index);
        int half = size / 2;
        while (index < half) {
            int leftChild = 2 * index + 1;
            int rightChild = leftChild + 1;
            int smallestChild = leftChild;
            E leftElement = heap.get(leftChild);
            E smallestElement = leftElement;

            if (rightChild < size) {
                E rightElement = heap.get(rightChild);
                if (rightElement.compareTo(leftElement) < 0) {
                    smallestChild = rightChild;
                    smallestElement = rightElement;
                }
            }

            if (element.compareTo(smallestElement) <= 0) {
                break;
            }

            heap.set(index, smallestElement);
            index = smallestChild;
        }
        heap.set(index, element);
    }
}
