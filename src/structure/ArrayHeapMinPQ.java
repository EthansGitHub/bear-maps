package src.structure;

import src.structure.ExtrinsicMinPQ;

import java.util.*;

public class ArrayHeapMinPQ<T> implements ExtrinsicMinPQ<T> {
    /* itemMap maps an item to its index in itemArray */
    private Map<T, Integer> itemMap = new HashMap<>();

    /* itemArray stores items the same order as priorityArray */
    private List<T> itemArray = new ArrayList<>();

    /* Array implementation of heap, compared by priority */
    private List<Double> priorityArray = new ArrayList<>();

    private int size;

    /* Constructor
    *  The first entry in the two arrays are never used.
    *  This helps track the index relation between parents and children more easily. */
    public ArrayHeapMinPQ() {
        size = 0;
        itemArray.add(null);
        priorityArray.add(null);
    }

    /* A helper function swaps items at two positions in the arrays. */
    private void swap(int a, int b) {
        Collections.swap(priorityArray, a, b);
        Collections.swap(itemArray, a, b);
        itemMap.put(itemArray.get(a), a);
        itemMap.put(itemArray.get(b), b);
    }

    /* Demote the item at position k in the array. */
    private void demote(int k) {
        while (2 * k <= size) { // Stop at leaves: 2 * k > size
            /* Parent swaps with left child, two cases:
            *  1. parent > left child, right child empty
            *  2. parent > left child, right child > left child */
            if (priorityArray.get(k) > priorityArray.get(2 * k) &&
                    (2 * k == size || priorityArray.get(2 * k + 1) >= priorityArray.get(2 * k))) {
                swap(k, 2 * k);
                k *= 2;

            /* Parent swaps with right child, one case:
            *  1. parent > right child, left child > right child */
            } else if (2 * k < size && priorityArray.get(2 * k + 1) < priorityArray.get(k) &&
                            priorityArray.get(2 * k + 1) < priorityArray.get(2 * k)) {
                swap(k, 2 * k + 1);
                k = 2 * k + 1;

            /* No swapping, ends the loop. */
            } else {
                break;
            }
        }
    }

    /* Promote the item at position k in the array. */
    private void promote(int k) {
        while (k > 1 && priorityArray.get(k) < priorityArray.get(k/2)) { // root at k=1
            swap(k, k/2);
            k /= 2;
        }
    }

    /* Adds an item with the given priority value. Throws an
     * IllegalArgumentException if item is already present.
     * You may assume that item is never null. */
    @Override
    public void add(T item, double priority) {
        if (contains(item)) {
            throw new IllegalArgumentException("This item already exists in the queue!");
        }

        size += 1;

        // Attach the item to the end
        itemArray.add(item);
        priorityArray.add(priority);
        itemMap.put(item, size);

        promote(size);
    }

    /* Returns true if the PQ contains the given item. */
    @Override
    public boolean contains(T item) {
        return itemMap.containsKey(item);
    }

    /* Returns the minimum item. Throws NoSuchElementException if the PQ is empty. */
    @Override
    public T getSmallest() {
        if (size() == 0) {
            throw new NoSuchElementException("The queue is empty!");
        }
        return itemArray.get(1);
    }

    /* Removes and returns the minimum item. Throws NoSuchElementException if the PQ is empty. */
    @Override
    public T removeSmallest() {
        if (size() == 0) {
            throw new NoSuchElementException("The queue is empty!");
        }

        T item_old = itemArray.get(1);
        itemMap.remove(item_old);

        // Put the last item to the root
        priorityArray.set(1, priorityArray.get(size));
        itemArray.set(1, itemArray.get(size));
        priorityArray.remove(size);
        itemArray.remove(size);

        size -= 1;
        if (size() > 0) { // Edge case: there is only 1 element in the heap
            itemMap.put(itemArray.get(1), 1);
        }

        demote(1);

        return item_old;
    }

    /* Returns the number of items in the PQ. */
    @Override
    public int size() {
        return size;
    }

    /* Changes the priority of the given item. Throws NoSuchElementException if the item
     * doesn't exist. */
    @Override
    public void changePriority(T item, double priority) {
        if (!contains(item)) {
            throw new NoSuchElementException("This item does not exist in the queue!");
        }

        int position_old = itemMap.get(item);
        double priority_old = priorityArray.get(position_old);

        priorityArray.set(position_old, priority);
        if (priority_old < priority) {
            demote(position_old);
        } else {
            promote(position_old);
        }
    }

}
