import java.util.ArrayList;
public class Vertex {
    String id;
    int clearance;
    ArrayList<Edge> adj;
    Dictionary<Edge> edges;
    public Vertex(String id, int clearance) {
        this.id = id;
        this.clearance = clearance;
        this.adj = new ArrayList<>();
        this.edges = new Dictionary<>();
    }
    public void addEdge(Edge e){
        this.adj.add(e);
        this.edges.put((e.first.equals(this.id)) ? e.second : e.first, e);
    }
}
