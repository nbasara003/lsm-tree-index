package databaseLogic;

import torka.Torka2;

import java.util.ArrayList;
import java.util.List;

public class FactTable {
    public int Id;
    public List<Integer> D;
    public List<Integer> Fact;
    private static int Dfactor = 5;
    private static int Factfactor = 3;

    public FactTable(int id, List<Integer> d, List<Integer> fact) {
        Id = id;
        D = d;
        Fact = fact;
    }

    public FactTable() {
    }

    public static int getDfactor() {
        return Dfactor;
    }

    public static int getFactfactor() {
        return Factfactor;
    }

    public static void setDfactor(int dfactor) {
        Dfactor = dfactor;
    }

    public static void setFactfactor(int factfactor) {
        Factfactor = factfactor;
    }

    public static FactTable napravi(List<Torka2> vrednosti){
        FactTable entry = new FactTable();
        List<Integer> D = new ArrayList<>();
        List<Integer> Fact = new ArrayList<>();
        entry.Id = vrednosti.get(0).val;
        for (int i = 0; i < FactTable.getDfactor(); i++) {
            String Di = "D" + (i+1);
            D.add(vrednosti.get(i + 1).val);
        }
        for (int i = 0; i < FactTable.getFactfactor(); i++) {
            String Facti = "Fact" + (i+1);
            Fact.add(vrednosti.get(FactTable.getDfactor() + i + 1).val);
        }
        entry.D = D;
        entry.Fact = Fact;
        return  entry;
    }

    @Override
    public String toString() {
        return "FactTable{" +
                "Id=" + Id +
                ", D=" + D +
                ", Fact=" + Fact +
                '}';
    }
    public List<Integer> toList(){
        List<Integer> aba = new ArrayList<>();
        aba.add(Id);
        aba.addAll(D);
        aba.addAll(Fact);
        return aba;
    }
}
