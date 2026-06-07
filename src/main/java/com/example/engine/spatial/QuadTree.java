package com.example.engine.spatial;

import java.util.ArrayList;
import java.util.List;

public final class QuadTree<T> {

    private static final int NODE_CAPACITY = 8;
    private static final int MAX_DEPTH = 8;

    private final Node<T> root;

    public QuadTree(Bounds bounds) {
        root = new Node<>(bounds, 0);
    }

    public void clear() {
        root.clear();
    }

    public void insert(Bounds bounds, T value) {
        root.insert(bounds, value);
    }

    public List<T> query(double x, double y) {
        List<T> result = new ArrayList<>();
        root.query(x, y, result);
        return result;
    }

    private static final class Node<T> {

        private final Bounds bounds;
        private final int depth;
        private final List<Entry<T>> entries = new ArrayList<>();
        private Node<T>[] children;

        private Node(Bounds bounds, int depth) {
            this.bounds = bounds;
            this.depth = depth;
        }

        private void clear() {
            entries.clear();
            if (children != null) {
                for (Node<T> child : children) {
                    child.clear();
                }
            }
            children = null;
        }

        private void insert(Bounds entryBounds, T value) {
            if (!bounds.intersects(entryBounds)) {
                return;
            }
            if (children != null) {
                for (Node<T> child : children) {
                    child.insert(entryBounds, value);
                }
                return;
            }

            entries.add(new Entry<>(entryBounds, value));
            if (entries.size() > NODE_CAPACITY && depth < MAX_DEPTH) {
                split();
            }
        }

        private void query(double x, double y, List<T> result) {
            if (!bounds.contains(x, y)) {
                return;
            }
            for (Entry<T> entry : entries) {
                if (entry.bounds.contains(x, y)) {
                    result.add(entry.value);
                }
            }
            if (children != null) {
                for (Node<T> child : children) {
                    child.query(x, y, result);
                }
            }
        }

        @SuppressWarnings("unchecked")
        private void split() {
            double midX = (bounds.minX() + bounds.maxX()) * 0.5;
            double midY = (bounds.minY() + bounds.maxY()) * 0.5;
            children = new Node[] {
                new Node<>(new Bounds(bounds.minX(), bounds.minY(), midX, midY), depth + 1),
                new Node<>(new Bounds(midX, bounds.minY(), bounds.maxX(), midY), depth + 1),
                new Node<>(new Bounds(bounds.minX(), midY, midX, bounds.maxY()), depth + 1),
                new Node<>(new Bounds(midX, midY, bounds.maxX(), bounds.maxY()), depth + 1)
            };
            List<Entry<T>> oldEntries = new ArrayList<>(entries);
            entries.clear();
            for (Entry<T> entry : oldEntries) {
                insert(entry.bounds, entry.value);
            }
        }
    }

    private record Entry<T>(Bounds bounds, T value) {
    }
}
