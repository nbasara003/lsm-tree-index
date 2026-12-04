package BplusTree;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import torka.*;
/*
class BPlusTreeNode {
    boolean isLeaf;

    List<Torka3> keys;
    List<BPlusTreeNode> children;
    BPlusTreeNode next;

    public BPlusTreeNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
        this.children = new ArrayList<>();
        this.next = null;
    }
}*/

public class BPlusTreeNode {
    public boolean isLeaf;
    public List<Integer> keys; // store Di values
    public List<BPlusTreeNode> children;
    public List<Torka3> values; // only used for leaves
    public BPlusTreeNode next;

    public BPlusTreeNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        this.keys = new ArrayList<>();
        this.children = new ArrayList<>();
        this.values = new ArrayList<>();
        this.next = null;
    }
}