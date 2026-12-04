package LSM;
import BplusTree.*;
import torka.Torka3;

import java.util.LinkedList;
import java.util.List;

public class SingleLSM {
    private BPlusTree tree;
    private int maxSize;
    private int currSize;
    private int level;

    public SingleLSM(int level) {
        this.level = level;
        this.maxSize = 1000;
        this.currSize = 0;
        for (int i = 0; i < level; i++) {
            maxSize *= 3;
        }
        this.tree = new BPlusTree(10); // sadrzi 10 kljuceva

    }

    public int tryInsert(Torka3 elem){
        if (currSize >= maxSize && elem.flag != 0){return -1;} //nema prostora - vrsice se spajanje
        Torka3 found = tree.find(elem);
        if (found != null && (elem.flag == 1 && found.flag == 1)){return -2;} //dodavanje vec postojeceg elementa
        tree.insert(elem); //moze biti i brisanje!
        if(elem.flag != 0) currSize++;
        return 1;
    }

    public List<Torka3> findRecords(int Di, List<Torka3> skipline){
        List<Torka3> zapisi = new LinkedList<>();
        int key = Di;
        BPlusTreeNode leaf = tree.findStartingLeafNode(0);
        while (leaf != null) {
            for (int i = 0; i < leaf.values.size(); i++) {
                //if(leaf.keys.get(i) > key){return zapisi;}
                if (leaf.values.get(i).Di == key) {
                    Torka3 existing = leaf.values.get(i);
                    if (existing.flag == 1 && !skipline.contains(existing)) {
                        zapisi.add(existing);
                    }
                }
            }
            leaf = leaf.next;
        }
        return zapisi;
    }

    public List<Torka3> findAllRecords(){
        List<Torka3> zapisi = new LinkedList<>();
        int key = 0;
        BPlusTreeNode leaf = tree.findStartingLeafNode(key);
        while (leaf != null){
            for (Torka3 torka: leaf.values){
                if (torka.flag == 1){
                    zapisi.add(torka);
                }
            }
            leaf = leaf.next;
        }
        return zapisi;
    }

    public List<Torka3> findAllRecordsInAll(List<Torka3> skipline){
        List<Torka3> zapisi = new LinkedList<>();
        int key = 0;
        BPlusTreeNode leaf = tree.findStartingLeafNode(key);
        while (leaf != null){
            for (Torka3 torka: leaf.values){
                if (torka.flag == 1 && !skipline.contains(torka) ){
                    zapisi.add(torka);
                }
            }
            leaf = leaf.next;
        }
        return zapisi;
    }

    public Torka3 findSingleRecord(Torka3 torka){
        return tree.find(torka);
    }

    public void ResetTree(){
        tree.ResetTree();
        currSize = 0;
    }


    public void setCurrSize(int currSize) {
        this.currSize = currSize;
    }
}
