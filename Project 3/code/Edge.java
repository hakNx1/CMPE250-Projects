public class Edge {
    String first; String second;
    int latency;
    int bandwidth;
    int firewall;
    boolean sealed;
    public Edge(String first, String second, int latency, int bandwidth, int firewall) {
        this.first = first;
        this.second = second;
        this.latency = latency;
        this.bandwidth = bandwidth;
        this.firewall = firewall;
        this.sealed = false;
    }
}
