package BplusTree;
import torka.*;
/*
// Main class with example usage
public class Main {
    public static void main(String[] args) {
        BPlusTree tree = new BPlusTree(3);

        // Insert keys into the B+ Tree
        tree.insert(10);
        tree.insert(20);
        tree.insert(30);
        tree.insert(40);
        tree.insert(50);
        tree.insert(60);

        // Print the B+ Tree structure
        System.out.println("Tree after insertion:");
        tree.printTree();

        // Search for keys in the B+ Tree
        System.out.println("Search for 30: " + tree.search(30));  // True
        System.out.println("Search for 25: " + tree.search(25));  // False
    }
}*/
public class Main {
    public static void main(String[] args) {
        BPlusTree tree = new BPlusTree(3);

        for (int i = 1; i <= 6; i++) {
            Torka3 t = new Torka3(i * 10,i,1);
            tree.insert(t);
        }
        tree.insert(new Torka3(40,7,0));
        tree.printTree();

        System.out.println("Search Di = 30:");
        for (Torka3 res : tree.search(30)) {
            System.out.println("  Found Id=" + res.Id + ", flag=" + res.flag);
        }

    }
}