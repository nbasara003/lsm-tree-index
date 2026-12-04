package torka;

public class Torka2 {
    public String col;
    public Integer val;

    public Torka2(String col, Integer val) {
        this.col = col;
        this.val = val;
    }

    @Override
    public String toString() {
        return "{column = " + col + ",value = " + val + "}";
    }
}
