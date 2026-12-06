import java.util.ArrayList;

public class State implements Comparable<State> {
    // holds (cost, steps, current vtx, parent vtx)
    // State's are stored in min heap while doing dijkstra for trace_route
    long cost;
    int steps;
    String current;
    State parent;

    State(long cost, int steps, String current, State parent) {
        this.cost = cost;
        this.steps = steps;
        this.current = current;
        this.parent = parent;
    }

    // builds path array for comparison
    private String[] buildPathArray() {
        String[] path = new String[steps + 1];
        int idx = steps;
        for (State s = this; s != null; s = s.parent) {
            path[idx--] = s.current;
        }
        return path;
    }

    @Override
    public int compareTo(State other) {
        // first cost comparison
        if (this.cost != other.cost) {
            return Long.compare(this.cost, other.cost);
        }
        // steps comparison
        if (this.steps != other.steps) {
            return Integer.compare(this.steps, other.steps);
        }
        // lexicographic path comparison
        String[] thisPath = this.buildPathArray();
        String[] otherPath = other.buildPathArray();

        for (int i = 0; i < thisPath.length; i++) {
            int cmp = thisPath[i].compareTo(otherPath[i]);
            if (cmp != 0) return cmp;
        }
        return 0;
    }

    public boolean containsInPath(String vertex) {
        for (State s = this; s != null; s = s.parent) {
            if (s.current.equals(vertex)) {
                return true;
            }
        }
        return false;
    }

    // build final path for output
    public ArrayList<String> getPathList() {
        ArrayList<String> path = new ArrayList<>(steps + 1);
        String[] pathArray = buildPathArray();
        for (String vertex : pathArray) {
            path.add(vertex);
        }
        return path;
    }
}