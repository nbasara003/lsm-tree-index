package databaseLogic;
import LSM.*;
import torka.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DBManager {
    private static HashMap<Integer,FactTable> Database = new HashMap<>(13000);
    public List<LSMIndexManager> indeksi;
    private boolean mode;
    public static int test = 0;
    private static String[] names = {"Id=","D1=","D2=","D3=","D4=","D5=","Fact1=","Fact2=","Fact3="};
    /* tutorijal za instrukcije:
    - instrukcija umetanja:
    ins Id=...,D1=...,D2=...,D3,D4,D5,Fact1,Fact2,Fact3 :: radi proveru da li postoji u mapi na osnovu Id, ako ne umece; ako postoji u mapi, preventivno brise na osnovu ulaza u mapi pa umece.
    sel D1=..|D2=..&D3=.. // radi selekciju ali uzimajuci u obzir prioritetnost | i &; ako se ne korist indeks onda ide linearno skeniranje
    sel Id=... //radi selekciju prema mapi
    del D1=..|D2=..&D3=... // u sustini prvo radi selekciju pa brisanje, analogno i kad nema indeks
    del Id=... //brise direktno iz mape - prvo ga uzme iz mape, zatim obrise iz indeksa, pa obrise i iz mape
    za agregatne funkcije min,max,avg,sum,count se radi selekcija pa konkretna funckija
    sel ...+min fact1+max fact2+ .... //primer kompozitne instrukcije sa razlicitim agregatnim funkcijama kao dodaci na selekciju

     */

    public DBManager(boolean mode) {
        this.mode = mode;
        indeksi = new ArrayList<>();
        for (int i = 0; i < FactTable.getDfactor(); i++) {
            indeksi.add(new LSMIndexManager(i+1));
        }
    }

    public void processInstructions(List<Instruction> instructions){
        List<FactTable> aggregated = new ArrayList<>();
        List<List<Torka2>> compositeGrouped = new ArrayList<>();
        List<List<FactTable>> grouped = new ArrayList<>();
        List<Torka2> compositeResults = new ArrayList<>();
        List<Integer> show = new ArrayList<>();
        boolean usedGroup = false;
        boolean noWrite = true;
        for (Instruction ins: instructions){
            switch (ins.type){
                case "sel":
                    if(mode) {
                        List<Torka3> rezultat = processSelection(ins);
                        for (Torka3 torka : rezultat) {
                            //System.out.println(torka);
                            aggregated.add(Database.get(torka.Id));
                        }
                    }else{
                        aggregated = processSelectionLinear(ins);
                    }
                    break;
                case "ins":
                    if (mode) {
                        FactTable new_entry = FactTable.napravi(ins.insertionValues);
                        if (Database.containsKey(ins.insertionValues.get(0).val)) {
                            //delete
                            FactTable entry = Database.get(ins.insertionValues.get(0).val);
                            deleteFromIndex(entry);
                            Database.put(new_entry.Id, new_entry);
                            insertIntoIndex(new_entry);
                        } else {
                            Database.put(new_entry.Id, new_entry);
                            insertIntoIndex(new_entry);
                        }
                    }else{
                        FactTable new_entry = FactTable.napravi(ins.insertionValues);
                        Database.put(new_entry.Id, new_entry);
                    }
                    break;
                case "del":
                    if(mode) {
                        List<Torka3> delete = processSelection(ins);
                        for (Torka3 torka : delete) {
                            aggregated.add(Database.get(torka.Id));
                        }
                        for (FactTable entry : aggregated) {
                            deleteFromIndex(entry);
                        }
                    }else{
                        aggregated = processSelectionLinear(ins);
                        for (FactTable entry : aggregated) {
                            Database.remove(entry.Id);
                        }
                    }
                    break;
                case "selID":
                    aggregated.add(Database.get(ins.nonIndexedColumn.val));
                    break;
                case "delID":
                    if (mode) {
                        if (Database.containsKey(ins.nonIndexedColumn.val)) {
                            FactTable entry = Database.get(ins.nonIndexedColumn.val);
                            deleteFromIndex(entry);
                            Database.remove(entry.Id);
                        }
                    }else {
                        if (Database.containsKey(ins.nonIndexedColumn.val)) {
                            FactTable entry = Database.get(ins.nonIndexedColumn.val);
                            Database.remove(entry.Id);
                        }
                    }
                    break;
                case "min":
                    if(!usedGroup) {
                        Torka2 min = min(aggregated, ins.nonIndexedColumn);
                        compositeResults.add(min);
                    }else {
                        for (int i = 0; i < grouped.size(); i++) {
                            Torka2 min = min(grouped.get(i), ins.nonIndexedColumn);
                            compositeGrouped.get(i).add(min);
                        }
                    }
                    break;
                case "max":
                    if(!usedGroup) {
                        Torka2 max = max(aggregated, ins.nonIndexedColumn);
                        compositeResults.add(max);
                    }else {
                        for (int i = 0; i < grouped.size(); i++) {
                            Torka2 max = max(grouped.get(i), ins.nonIndexedColumn);
                            compositeGrouped.get(i).add(max);
                        }
                    }
                    break;
                case "avg":
                    if (!usedGroup) {
                        Torka2 avg = avg(aggregated, ins.nonIndexedColumn);
                        compositeResults.add(avg);
                    }else {
                        for (int i = 0; i < grouped.size(); i++) {
                            Torka2 avg = avg(grouped.get(i), ins.nonIndexedColumn);
                            compositeGrouped.get(i).add(avg);
                        }
                    }
                    break;
                case "sum":
                    if(!usedGroup) {
                        Torka2 sum = sum(aggregated, ins.nonIndexedColumn);
                        compositeResults.add(sum);
                    }else {
                        for (int i = 0; i < grouped.size(); i++) {
                            Torka2 min = sum(grouped.get(i), ins.nonIndexedColumn);
                            compositeGrouped.get(i).add(min);
                        }
                    }
                    break;
                case "count":
                    if(!usedGroup) {
                        Torka2 count = count(aggregated);
                        compositeResults.add(count);
                    }else{
                        for (int i = 0; i < grouped.size(); i++) {
                            Torka2 count = count(grouped.get(i));
                            compositeGrouped.get(i).add(count);
                        }
                    }
                    break;
                case "grpD":
                    groupBy(grouped,aggregated,ins);
                    for (int i = 0; i < grouped.size(); i++) {
                        compositeGrouped.add(new ArrayList<>());
                    }
                    usedGroup = true;
                case "show":
                    show = ins.filter;
                    for (int i :show) if(i == 1) noWrite = false;
            }
        }
        if (!aggregated.isEmpty() && (instructions.getFirst().type.equals("sel") || instructions.getFirst().type.equals("selID"))){
            if(!usedGroup){ grouped.add(aggregated); compositeGrouped.add(compositeResults);}
                for (int i = 0; i < grouped.size(); i++) {
                    for (FactTable entry: grouped.get(i)){
                        if (!show.isEmpty() && noWrite) break;
                        if(show.isEmpty()) System.out.println(entry);
                        else{
                            String builder = "{";
                            List<Integer> entryParsed = entry.toList();
                            for (int j = 0; j < show.size(); j++) {
                                if (show.get(j) == 1){
                                    String part = names[j] + entryParsed.get(j) + "  ";
                                    builder += part;
                                }
                            }
                            builder += "}";
                            System.out.println(builder);
                        }
                    }
                    System.out.println(compositeGrouped.get(i));
                }
                System.out.println("\n");
        }
        else {
            System.out.println("Izvrsen delete, insert ili selekt/kompozitni upit koji vraca prazan rezultat");
        }
    }

    public void execute(String ins){
        List<Instruction> inss = Instruction.parseInstruction(ins);
        processInstructions(inss);
    }

    private Torka2 min(List<FactTable> selection,Torka2 nonIndexedColumn){
        int val = Integer.MAX_VALUE;
        for(FactTable select: selection){
            val = Integer.min(select.Fact.get(nonIndexedColumn.val),val);
        }
        return new Torka2(nonIndexedColumn.col + " min:",val);
    }

    private Torka2 max(List<FactTable> selection,Torka2 nonIndexedColumn){
        int val = Integer.MIN_VALUE;
        for(FactTable select: selection){
            val = Integer.max(select.Fact.get(nonIndexedColumn.val),val);
        }
        return new Torka2(nonIndexedColumn.col + " max:",val);
    }

    private Torka2 sum(List<FactTable> selection,Torka2 nonIndexedColumn){
        int val = 0;
        for(FactTable select: selection){
            val += select.Fact.get(nonIndexedColumn.val);
        }
        return new Torka2(nonIndexedColumn.col + " sum:",val);
    }

    private Torka2 count(List<FactTable> selection){
        int val = selection.size();
        return new Torka2("count: ",val);
    }

    private Torka2 avg(List<FactTable> selection,Torka2 nonIndexedColumn){
        int val = sum(selection,nonIndexedColumn).val;
        int result = 0;
        if(!selection.isEmpty()) result = val/count(selection).val;
        return new Torka2(nonIndexedColumn.col + " avg:",result);
    }

    private void deleteFromIndex(FactTable entry){
        for (int i = 0; i < indeksi.size(); i++) {
            Torka3 deletion = new Torka3(entry.D.get(i),entry.Id,0);
            indeksi.get(i).delete(deletion);
        }
    }

    private void insertIntoIndex(FactTable entry){
        for (int i = 0; i < indeksi.size(); i++) {
            Torka3 insertion = new Torka3(entry.D.get(i),entry.Id,1);
            indeksi.get(i).singleAdd(insertion);
        }
    }

    private void groupBy(List<List<FactTable>> grouping,List<FactTable> aggregated,Instruction ins){
        List<Torka2> filterList = ins.insertionValues;
        for (FactTable entry: aggregated){
            boolean found = false;
            for (List<FactTable> list: grouping){
                FactTable first = list.getFirst();
                boolean insert = true;
                for (Torka2 predicate: filterList){
                    if (first.D.get(predicate.val) != entry.D.get(predicate.val)) insert = false;
                }
                if (insert){ list.add(entry); found = true;}
            }
            if (!found){List<FactTable> newList = new ArrayList<>(); newList.add(entry); grouping.add(newList);}
        }
    }


    private List<FactTable> processSelectionLinear(Instruction ins){
        List<List<Torka2>> predicate = ins.SelectIntersections;
        List<FactTable> selekcija = new ArrayList<>(Database.values());
        List<FactTable> filtered = selekcija.stream().filter(s -> {
            boolean filterGlobal = false;
            for (List<Torka2> potpredikat: predicate) {
                boolean filter = true;
                for (Torka2 torke : potpredikat) {
                    int d = Integer.parseInt(torke.col.split("D")[1]);
                    int vrednost = torke.val;
                    if (s.D.get(d - 1) != vrednost) {
                        filter = false;
                        break;
                    }
                }
                filterGlobal = filterGlobal || filter;
            }
            return filterGlobal;
        }).toList();
        return filtered;
    }


    private List<Torka3> processSelection(Instruction ins) {
        List<List<Torka2>> predicate = ins.SelectIntersections;
        List<Torka3> res = new ArrayList<>();
        for (List<Torka2> potpredikat: predicate){
            List<Torka3> and_res = new ArrayList<>();
            for (Torka2 torke: potpredikat){
                int d = Integer.parseInt(torke.col.split("D")[1]);
                int vrednost = torke.val;
                List<Torka3> selekcija = indeksi.get(d - 1).get(vrednost);
                and(and_res,selekcija);
            }
            or(res,and_res);
        }
        return res;
    }
    private void and(List<Torka3> sel1, List<Torka3> sel2){
        if(sel1.isEmpty()){
            sel1.addAll(sel2);
        }
        else {
            for (int i = 0; i < sel1.size();){
                if(!Torka3.keyExists(sel1.get(i),sel2)) sel1.remove(i);
                else i++;
            }
        }
    }
    private void or(List<Torka3> sel1, List<Torka3> sel2){
        if(sel1.isEmpty()){
            sel1.addAll(sel2);
        }
        else {
            for (int i = 0; i < sel1.size();){
                if(Torka3.keyExists(sel1.get(i),sel2)) sel1.remove(i);
                else i++;
            }
            sel1.addAll(sel2);
        }
    }

    public void LoadInitial(String pathname){
        try {
            List<String> lines = Files.readAllLines(Paths.get(pathname));
            for (String line : lines) {
                if(!line.isEmpty()) {
                    List<Instruction> ins = Instruction.parseInstruction(line);
                    //if (ins.getFirst().insertionValues.get(1).val == 50 || ins.getFirst().insertionValues.get(2).val == 50) test++;
                    execute(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Greska pri ucitavanju inicijalnog stanja!");
        }
    }

    public void ScanPerLine(String pathname){
        Scanner scan = new Scanner(System.in);
        try {
            List<String> lines = Files.readAllLines(Paths.get(pathname));
            for (String line : lines) {
                if(!line.isEmpty()) {
                    List<Instruction> ins = Instruction.parseInstruction(line);
                    //if (ins.getFirst().insertionValues.get(1).val == 50 || ins.getFirst().insertionValues.get(2).val == 50) test++;
                    execute(line);
                    scan.nextLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Greska pri ucitavanju inicijalnog stanja!");
        }
    }

    public static void main(String[] args) {
        System.out.println(System.getProperty("user.dir"));
        DBManager m = new DBManager(false);
        m.LoadInitial("./src/PocetnoStanje.txt");
        m.ScanPerLine("./src/RazniUpiti.txt");
        /*
        m.execute("sel D1=20&D3=40+min Fact1+max Fact1+avg Fact2+count");
        m.execute("del D1=20&D3=40");
        m.execute("ins 1001,40,50,40,60,60,1,1,1");
        m.execute("sel D5=10|D1=30+grpD 1,0,0,0,0+count+show 1,1,0,0,0,0,1,0,0");
        m.execute("del Id=69");
        m.execute("sel D5=10|D1=30+grpD 1,0,0,0,0+count+show 1,1,0,0,0,0,1,0,0");
        */
        //m.execute("sel D5=10|D1=30+grpD 1,0,0,0,0+count+show 1,1,0,0,0,0,1,0,0");
        //m.indeksi.get(4).delete(new Torka3(10,69,0));
        //ystem.out.println(m.indeksi.get(4).get(10));

    }
}
