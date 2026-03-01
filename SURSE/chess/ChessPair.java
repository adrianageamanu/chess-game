package chess;

public class ChessPair<K extends Comparable<K>, V> implements Comparable<ChessPair<K, V>>{
    private K key;
    private V value;

    public ChessPair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public void setKey(K key) {
        this.key = key;
    }
    public void setValue(V value) {
        this.value = value;
    }


    @Override
    public int compareTo(ChessPair<K, V> other) {
        return this.key.compareTo(other.key);
    }

    @Override
    public String toString() {
        return key.toString() + " " + value.toString();
    }

}
