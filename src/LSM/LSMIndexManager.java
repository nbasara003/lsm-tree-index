package LSM;

import torka.Torka3;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class LSMIndexManager {
    public List<SingleLSM> indeksi;
    private int Dname;

    public LSMIndexManager(int Dname) {
        indeksi = new LinkedList<>();
        indeksi.add(new SingleLSM(0));
        this.Dname = Dname;
    }



    public int getDi() {
        return Dname;
    }

    public void setDi(int di) {
        Dname = di;
    }

    private void Propagation(int level){
        List<Torka3> elementi = indeksi.get(level).findAllRecords();
        List<Torka3> excess = new ArrayList<>();
        if(indeksi.size() == level+1){
            indeksi.add(new SingleLSM(level + 1));
        }
        SingleLSM target = indeksi.get(level + 1);
        for (Torka3 torka: elementi){
            int retcode = target.tryInsert(torka);
            if (retcode == -1){
                excess.add(torka);
                Propagation(level + 1);
                target = indeksi.get(level + 1);
                //System.out.println("ALLLAH                              " + torka);
                target.tryInsert(torka);
            }

        }
        if(!excess.isEmpty()) target.tryInsert(excess.removeFirst());
        indeksi.get(level).ResetTree();
    }

    public void singleAdd(Torka3 elem){
        int retCode = indeksi.get(0).tryInsert(elem);
        //System.out.println("dodajem" + elem);
        if(retCode == -2){return;}
        else if(retCode == -1){
            Propagation(0);
            indeksi.get(0).tryInsert(elem);
        }
    }
    public void addBunch(List<Torka3> torke){
        for (Torka3 torka: torke) {
            singleAdd(torka);
        }
    }

    //kad se koristi delete torka MORA IMATI FLAG NA 0!!!!!!!!!!!!!!!!!!!!!
    public boolean delete(Torka3 elem){
        Torka3 found = null;
        for (SingleLSM lsm: indeksi){
            found = lsm.findSingleRecord(elem);
            if(found != null){ lsm.tryInsert(elem);break;}
        }
        return found != null;
    }
    //Isto kao i gore komentar al ovde mora 1 jer inace nema smisla
    public List<Torka3> get(int Di){
        List<Torka3> aggregated = new LinkedList<>();
        List<Torka3> res = new LinkedList<>();
        for (SingleLSM lsm: indeksi){
               res = lsm.findRecords(Di, aggregated);
               aggregated.addAll(res);
        }
        return aggregated;
    }

    public List<Torka3> getAll(){
        List<Torka3> aggregated = new LinkedList<>();
        List<Torka3> res = new LinkedList<>();
        for (SingleLSM lsm: indeksi){
            res = lsm.findAllRecordsInAll(aggregated);
            aggregated.addAll(res);
        }
        return aggregated;
    }

    //kako bi isao insert u tabelu:
    //ins id=1,d1=50,d2=10,fact1=203,fact2=456
    //prvo se proverava hash map da li je ulaz za id=1 prazan, ako jeste, dodaje se normalno u hash a takodje i u indeks preko singleAdd
    //ako hash ulaz nije prazan, pokusava se njegovo brisanje preko delete a zatim mumetanje preko get i tjt
    public static void main(String[] args) {
        LSMIndexManager l = new LSMIndexManager(1);
        for (int i = 0; i < 100; i++){
            Torka3 entry = new Torka3(i,i,1);
            l.singleAdd(entry);
        }
        //System.out.println(l.indeksi.get(0).findAllRecords());
        l.singleAdd(new Torka3(5,1200,1));
        l.singleAdd(new Torka3(5,1201,1));
        //System.out.println(l.indeksi.get(0).findAllRecords());
        List<Torka3> found = l.get(5);
        System.out.println(found);
        for (Torka3 torka: found){
            l.delete(new Torka3(torka.Di, torka.Id, 0));
            //System.out.println(l.get(torka.Di));
        }
        found = l.get(5);
        System.out.println(found);
        /*
        System.out.println(l.indeksi.get(0).findAllRecords());
        l.singleAdd(new Torka3(5,1200,1));
        l.singleAdd(new Torka3(10,1200,1));
        System.out.println(l.indeksi.get(0).findAllRecords());*/
        /*
        LSMIndexManager l2 = new LSMIndexManager(1);
        for (int i = 0; i < 1200; i++){
            Torka3 entry = new Torka3(i,i,1);
            l2.singleAdd(entry);
        }
        System.out.println(l2.getAll());*/
    }
}
