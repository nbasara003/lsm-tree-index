package torka;

import java.util.List;

public class Torka3 {
    public Integer Di;
    public Integer Id;
    public Integer flag;

    public Torka3(Integer di, Integer id, Integer flag) {
        Di = di;
        Id = id;
        this.flag = flag;
    }

    @Override
    public String toString() {
        return "{Di = " + Di + ", Id = " + Id + ", flag = " + flag + "}\n";
    }

    public static Boolean keyExists(Torka3 key, List<Torka3> lista){
        for (Torka3 torka: lista){
            if (torka.Id == key.Id){
                return true;
            }
        }
        return false;
    }
}
