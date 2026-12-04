package BplusTree;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import torka.*;

/*
class BPlusTree {
    // Root node of the tree
    private BPlusTreeNode root;

    // Maximum number of keys per node
    private final int order;

    // Constructor to initialize the B+ Tree
    public BPlusTree(int order) {
        if (order < 3) {
            throw new IllegalArgumentException("Order must be at least 3");
        }
        this.root = new BPlusTreeNode(true);
        this.order = order;
    }

    private BPlusTreeNode findLeaf(int key) {
        BPlusTreeNode node = root;
        while (!node.isLeaf) {
            int i = 0;
            while (i < node.keys.size() && key >= node.keys.get(i)) {
                i++;
            }
            node = node.children.get(i);
        }
        return node;
    }


    public void insert(int key) {
        BPlusTreeNode leaf = findLeaf(key);
        insertIntoLeaf(leaf, key);

        // Split the leaf node if it exceeds the order
        if (leaf.keys.size() > order - 1) {
            splitLeaf(leaf);
        }
    }


    private void insertIntoLeaf(BPlusTreeNode leaf, int key) {
        int pos = Collections.binarySearch(leaf.keys, key);
        if (pos < 0) {
            pos = -(pos + 1);
        }
        leaf.keys.add(pos, key);
    }

    private void splitLeaf(BPlusTreeNode leaf) {
        int mid = (order + 1) / 2;
        BPlusTreeNode newLeaf = new BPlusTreeNode(true);

        newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
        leaf.keys.subList(mid, leaf.keys.size()).clear();

        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        // If the root splits, create a new root
        if (leaf == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(false);
            newRoot.keys.add(newLeaf.keys.get(0));
            newRoot.children.add(leaf);
            newRoot.children.add(newLeaf);
            root = newRoot;
        } else {
            insertIntoParent(leaf, newLeaf, newLeaf.keys.get(0));
        }
    }

    private void insertIntoParent(BPlusTreeNode left, BPlusTreeNode right, int key) {
        BPlusTreeNode parent = findParent(root, left);

        if (parent == null) {
            throw new RuntimeException("Parent node not found for insertion");
        }

        int pos = Collections.binarySearch(parent.keys, key);
        if (pos < 0) {
            pos = -(pos + 1);
        }

        parent.keys.add(pos, key);
        parent.children.add(pos + 1, right);

        // Split the internal node if it exceeds the order
        if (parent.keys.size() > order - 1) {
            splitInternal(parent);
        }
    }

    private void splitInternal(BPlusTreeNode internal) {
        int mid = (order + 1) / 2;
        BPlusTreeNode newInternal = new BPlusTreeNode(false);

        // Move half the keys to the new internal node
        newInternal.keys.addAll(internal.keys.subList(mid + 1, internal.keys.size()));
        internal.keys.subList(mid, internal.keys.size()).clear();

        // Move half the children to the new internal node
        newInternal.children.addAll(internal.children.subList(mid + 1, internal.children.size()));
        internal.children.subList(mid + 1, internal.children.size()).clear();

        // If the root splits, create a new root
        if (internal == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(false);
            newRoot.keys.add(internal.keys.get(mid));
            newRoot.children.add(internal);
            newRoot.children.add(newInternal);
            root = newRoot;
        } else {
            insertIntoParent(internal, newInternal, internal.keys.remove(mid));
        }
    }

    private BPlusTreeNode findParent(BPlusTreeNode current, BPlusTreeNode target) {
        if (current.isLeaf || current.children.isEmpty()) {
            return null;
        }

        for (int i = 0; i < current.children.size(); i++) {
            BPlusTreeNode child = current.children.get(i);

            if (child == target) {
                // Parent found
                return current;
            }

            BPlusTreeNode possibleParent = findParent(child, target);
            if (possibleParent != null) {
                return possibleParent;
            }
        }

        // Parent not found
        return null;
    }

    public boolean search(int key) {
        BPlusTreeNode node = findLeaf(key);
        int pos = Collections.binarySearch(node.keys, key);
        return pos >= 0;
    }

    public void printTree() {
        printNode(root, 0);
    }

    private void printNode(BPlusTreeNode node, int level) {
        System.out.println("Level " + level + ": " + node.keys);
        if (!node.isLeaf) {
            for (BPlusTreeNode child : node.children) {
                printNode(child, level + 1);
            }
        }
    }
}
*/
public class BPlusTree {
    private BPlusTreeNode root;
    private final int order;

    public BPlusTree(int order) {
        if (order < 3) throw new IllegalArgumentException("Order must be >= 3");
        this.root = new BPlusTreeNode(true);
        this.order = order;
    }


    private BPlusTreeNode findLeaf(int key) {
        BPlusTreeNode node = root;
        while (!node.isLeaf) {
            int i = 0;
            while (i < node.keys.size() && key >= node.keys.get(i)) i++;
            node = node.children.get(i);
        }
        return node;
    }


    public void insert(Torka3 record) {
        int key = record.Di;
        BPlusTreeNode leaf = findLeaf(0);
        BPlusTreeNode restore = leaf;
        //izmena: zameni flegove ako vec postoji; iteriraj u dalje listove ako neam u tekucem kao kad se trazi element
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                if (leaf.keys.get(i).equals(key)) {
                    Torka3 existing = leaf.values.get(i);
                    if (existing.Id.equals(record.Id)) {
                        existing.flag = record.flag;
                        return;
                    }
                }
            }
            leaf = leaf.next;
        }
        leaf = restore;
        // Otherwise, insert new record
        int pos = Collections.binarySearch(leaf.keys, key);
        if (pos < 0) pos = -(pos + 1);
        leaf.keys.add(pos, key);
        leaf.values.add(pos, record);

        if (leaf.keys.size() > order - 1) splitLeaf(leaf);
    }


    private void splitLeaf(BPlusTreeNode leaf) {
        int mid = (order + 1) / 2;
        BPlusTreeNode newLeaf = new BPlusTreeNode(true);

        newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
        newLeaf.values.addAll(leaf.values.subList(mid, leaf.values.size()));

        leaf.keys.subList(mid, leaf.keys.size()).clear();
        leaf.values.subList(mid, leaf.values.size()).clear();

        newLeaf.next = leaf.next;
        leaf.next = newLeaf;

        int newKey = newLeaf.keys.get(0);

        if (leaf == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(false);
            newRoot.keys.add(newKey);
            newRoot.children.add(leaf);
            newRoot.children.add(newLeaf);
            root = newRoot;
        } else {
            insertIntoParent(leaf, newLeaf, newKey);
        }
    }


    private void insertIntoParent(BPlusTreeNode left, BPlusTreeNode right, int key) {
        BPlusTreeNode parent = findParent(root, left);
        if (parent == null) return;

        int pos = Collections.binarySearch(parent.keys, key);
        if (pos < 0) pos = -(pos + 1);

        parent.keys.add(pos, key);
        parent.children.add(pos + 1, right);

        if (parent.keys.size() > order - 1) splitInternal(parent);
    }


    private void splitInternal(BPlusTreeNode node) {
        int mid = (order + 1) / 2;
        BPlusTreeNode newNode = new BPlusTreeNode(false);

        newNode.keys.addAll(node.keys.subList(mid + 1, node.keys.size()));
        newNode.children.addAll(node.children.subList(mid + 1, node.children.size()));

        int upKey = node.keys.get(mid);

        node.keys.subList(mid, node.keys.size()).clear();
        node.children.subList(mid + 1, node.children.size()).clear();

        if (node == root) {
            BPlusTreeNode newRoot = new BPlusTreeNode(false);
            newRoot.keys.add(upKey);
            newRoot.children.add(node);
            newRoot.children.add(newNode);
            root = newRoot;
        } else {
            insertIntoParent(node, newNode, upKey);
        }
    }


    private BPlusTreeNode findParent(BPlusTreeNode current, BPlusTreeNode target) {
        if (current.isLeaf || current.children.isEmpty()) return null;
        for (BPlusTreeNode child : current.children) {
            if (child == target) return current;
            BPlusTreeNode parent = findParent(child, target);
            if (parent != null) return parent;
        }
        return null;
    }

    public List<Torka3> search(int key) {
        BPlusTreeNode leaf = findLeaf(key);
        List<Torka3> result = new ArrayList<>();

        for (int i = 0; i < leaf.keys.size(); i++) {
            if (leaf.keys.get(i) == key) result.add(leaf.values.get(i));
        }
        return result;
    }

    public void printTree() {
        printNode(root, 0);
    }

    private void printNode(BPlusTreeNode node, int level) {
        System.out.println("Level " + level + " keys: " + node.keys);
        if (!node.isLeaf) {
            for (BPlusTreeNode child : node.children) printNode(child, level + 1);
        } else {
            for (Torka3 val : node.values)
                System.out.println("  Leaf record: Di=" + val.Di + ", Id=" + val.Id + ", flag=" + val.flag);
        }
    }

    public Torka3 find(Torka3 elem) {
        int key = elem.Di;
        BPlusTreeNode leaf = findLeaf(0);

        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                if(leaf.keys.get(i) > key){return null;}
                if (leaf.keys.get(i).equals(key)) {
                    Torka3 existing = leaf.values.get(i);
                    if (existing.Id.equals(elem.Id)) {
                        return existing;
                    }
                }
            }
            leaf = leaf.next;
        }
        return null;
    }

    public BPlusTreeNode findStartingLeafNode(int Di){
        return findLeaf(Di);
    }

    public void ResetTree(){
        root = new BPlusTreeNode(true);
    }

}

