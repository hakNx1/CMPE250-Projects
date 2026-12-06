public class Pair<T extends Comparable<? super T>, U>
        implements Comparable<Pair<T, U>> {

    public T first;
    public U second;
    public Pair(T first, U second) {
        this.first = first;
        this.second = second;
    }
    @Override
    public int compareTo(Pair<T, U> o) {
        return first.compareTo(o.first);
    }
}
