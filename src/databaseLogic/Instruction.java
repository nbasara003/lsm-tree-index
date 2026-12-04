package databaseLogic;

import torka.Torka2;

import java.util.ArrayList;
import java.util.List;

public class Instruction {
    public String type;
    public Torka2 nonIndexedColumn;
    public List<Torka2> insertionValues;
    public List<List<Torka2>> SelectIntersections;
    public List<Integer> filter;

    public Instruction() {
        insertionValues = new ArrayList<>();
        SelectIntersections = new ArrayList<>();
        filter = new ArrayList<>();
    }

    public static List<Instruction> parseInstruction(String entry){
        List<Instruction> instrukcije = new ArrayList<>();
        String[] composite = entry.split("\\+");
        for (String each: composite){
            String[] primar = each.split(" ");
            Instruction ins = new Instruction();
            ins.type = primar[0];

            switch (ins.type){
                case "sel":
                    String[] vals = primar[1].split("\\|");
                    for (String val: vals){
                        String[] single = val.split("=");
                        if (single[0].equals("Id")){
                            Torka2 ind = new Torka2(single[0],Integer.parseInt(single[1]));
                            ins.nonIndexedColumn = ind;
                            ins.type = "selID";

                        }
                        else{
                            String[] conditions = val.split("&");
                            List<Torka2> uslovi = new ArrayList<>();
                            for(String condition: conditions){
                                String[] razbijeno = condition.split("=");
                                Torka2 ind = new Torka2(razbijeno[0],Integer.parseInt(razbijeno[1]));
                                uslovi.add(ind);
                            }
                            ins.SelectIntersections.add(uslovi);
                        }
                    }
                    break;
                case "ins":
                    String[] valsi = primar[1].split(",");
                    ins.insertionValues.add(new Torka2("Id",Integer.parseInt(valsi[0])));
                    for (int i = 0; i < FactTable.getDfactor(); i++) {
                        String Di = "D" + (i+1);
                        ins.insertionValues.add(new Torka2(Di,Integer.parseInt(valsi[i + 1])));
                    }
                    for (int i = 0; i < FactTable.getFactfactor(); i++) {
                        String Facti = "Fact" + (i+1);
                        ins.insertionValues.add(new Torka2(Facti,Integer.parseInt(valsi[FactTable.getDfactor() + i + 1])));
                    }
                    break;
                case "del":
                    String[] valsd = primar[1].split("\\|");
                    for (String val: valsd){
                        String[] single = val.split("=");
                        if (single[0].equals("Id")){
                            Torka2 ind = new Torka2(single[0],Integer.parseInt(single[1]));
                            ins.nonIndexedColumn = ind;
                            ins.type = "delID";

                        }
                        else{
                            String[] conditions = val.split("&");
                            List<Torka2> uslovi = new ArrayList<>();
                            for(String condition: conditions){
                                String[] razbijeno = condition.split("=");
                                Torka2 ind = new Torka2(razbijeno[0],Integer.parseInt(razbijeno[1]));
                                uslovi.add(ind);
                            }
                            ins.SelectIntersections.add(uslovi);
                        }
                    }
                    break;
                case "grpD":
                    String[] grpby = primar[1].split(",");
                    for (int i = 0; i < grpby.length; i++) {
                        if(Integer.parseInt(grpby[i])==1){
                            ins.insertionValues.add(new Torka2("D"+(i+1),i));
                        }
                    }
                    break;
                case "show":
                    String[] show = primar[1].split(",");
                    for (int i = 0; i < show.length; i++) {
                        ins.filter.add(Integer.parseInt(show[i]));
                    }
                    break;
                default:
                    if(!primar[0].equals("count")) {
                        int ind = Integer.parseInt(primar[1].split("Fact")[1]) - 1;
                        ins.nonIndexedColumn = new Torka2(primar[1], ind);
                    }else ins.nonIndexedColumn = new Torka2("-",-1);
                    break;

            }
            instrukcije.add(ins);
        }

        return instrukcije;
    }

    public static void main(String[] args) {
        List<Instruction> inss;
        String query = "del D1=56&D2=45|D1=32&D3=456&D4=14";
        //String query = "ins 12,20,50,0,0,0,234,312,456";
        inss = Instruction.parseInstruction(query);
        for (Instruction ins: inss) {
            System.out.println(ins.type);
            System.out.println(ins.SelectIntersections);
            System.out.println(ins.nonIndexedColumn);
        }
    }
}
