import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Locale;

public class Main {
    public static boolean isValid(String s) {
        // checks if the given id for a vertex is valid
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!(Character.isUpperCase(c) || Character.isDigit(c) || c == '_')) {
                return false;
            }
        }
        return true;
    }
    Dictionary<Vertex> vertices = new Dictionary<>(); // hashmap of all vertices
    ArrayList<Vertex> vertexList = new ArrayList<>(); // list of all vertices
    int totalUnsealed = 0; // total unsealed edge count
    long totalBandwidth = 0; // total sum of unsealed edge bandwidths
    long totalClearance = 0; // total sum of clearances of vertices

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        if (args.length != 2) {
            System.err.println("Usage: java Main <input_file> <output_file>");
            System.exit(1);
        }

        String inputFile = args[0];
        String outputFile = args[1];
        Main platform = new Main();
        // long startTime = System.currentTimeMillis();
        platform.runProcess(inputFile, outputFile);
        // long endTime = System.currentTimeMillis();
        // long elapsedTime = endTime - startTime;
        // System.out.println("Elapsed time: " + elapsedTime / 1000.0 + " seconds");
    }
    public void runProcess(String inputFile, String outputFile) {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            String line; int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                // System.out.println(lineNum);
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                lineNum++;
                String[] parts = line.split(" ");
                String operation = parts[0];
                try {
                    String result = "";

                    switch (operation) {
                        case "spawn_host":
                            String host = parts[1]; int clearance = Integer.parseInt(parts[2]);
                            spawn_host(host, clearance, writer);
                            break;

                        case "link_backdoor":
                            String host1 = parts[1]; String host2 = parts[2];
                            int latency = Integer.parseInt(parts[3]); int bandwidth = Integer.parseInt(parts[4]);
                            int firewall = Integer.parseInt(parts[5]);
                            link_backdoor(host1, host2, latency, bandwidth, firewall, writer);
                            break;

                        case "seal_backdoor":
                            String h1 = parts[1]; String h2 = parts[2];
                            seal_backdoor(h1, h2, writer);
                            break;

                        case "trace_route":
                            String source = parts[1]; String target = parts[2]; int minBandwidth = Integer.parseInt(parts[3]);
                            int lambda = Integer.parseInt(parts[4]);
                            trace_route(source, target, minBandwidth, lambda, writer);
                            break;

                        case "simulate_breach":
                            if(parts.length == 2) {
                                simulate_breach(parts[1], writer);
                            }
                            else {
                                simulate_breach(parts[1], parts[2], writer);
                            }
                            break;

                        case "scan_connectivity":
                            scan_connectivity(writer);
                            break;

                        case "oracle_report":
                            oracle_report(writer);
                            break;

                        default:
                            result = "Unknown command: " + operation;
                    }
                    writer.newLine();
                } catch (Exception e) {
                    writer.write("Error processing command: " + line);
                    writer.newLine();
                }

            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void spawn_host(String host_id, int clearance, BufferedWriter writer) throws IOException {
        // check the id for validness
        if(vertices.containsKey(host_id) || !isValid(host_id)){
            writer.write("Some error occurred in spawn_host.");
            return;
        }
        // add the host to dictionary and list
        Vertex host = new Vertex(host_id, clearance);
        vertices.put(host_id, host);
        vertexList.add(host); totalClearance += clearance;
        writer.write("Spawned host " + host_id + " with clearance level " + clearance + ".");
    }
    public void link_backdoor(String host1, String host2, int latency, int bandwidth, int firewall, BufferedWriter writer) throws IOException {
        // check the ids for validness
        if(host1.equals(host2) || !vertices.containsKey(host1) || !vertices.containsKey(host2)){
            writer.write("Some error occurred in link_backdoor.");
            return;
        }
        Vertex a = vertices.get(host1); Vertex b = vertices.get(host2);
        // check if edge already exists
        if(a.edges.containsKey(b.id) || b.edges.containsKey(a.id)){
            writer.write("Some error occurred in link_backdoor.");
            return;
        }
        // create the edge and add to adjacency lists of vertices
        Edge e = new Edge(host1, host2, latency, bandwidth, firewall);
        a.addEdge(e); b.addEdge(e);
        // update total sum of unsealed edge bandwidths
        totalUnsealed++; totalBandwidth += bandwidth;
        writer.write("Linked " + host1 + " <-> " + host2 + " with latency " + latency + "ms, bandwidth " + bandwidth + "Mbps, firewall " + firewall + ".");
    }
    public void seal_backdoor(String host1, String host2, BufferedWriter writer) throws IOException {
        // check ids for validness
        if(!vertices.containsKey(host1) || !vertices.containsKey(host2)){
            writer.write("Some error occurred in seal_backdoor.");
            return;
        }
        Vertex a = vertices.get(host1); Vertex b = vertices.get(host2);
        // check if edge does not exist
        if(!a.edges.containsKey(b.id) || !b.edges.containsKey(a.id)){
            writer.write("Some error occurred in seal_backdoor.");
            return;
        }
        // if edge is sealed, unseal it
        if(a.edges.get(b.id).sealed){
            // we unseal the edge
            a.edges.get(b.id).sealed = false;
            b.edges.get(a.id).sealed = false;
            totalUnsealed++; totalBandwidth += a.edges.get(b.id).bandwidth;
            writer.write("Backdoor " + host1 + " <-> " + host2 + " unsealed.");
        }
        // if edge is unsealed, seal it
        else{
            a.edges.get(b.id).sealed = true;
            b.edges.get(a.id).sealed = true;
            totalUnsealed--; totalBandwidth -= a.edges.get(b.id).bandwidth;
            writer.write("Backdoor " + host1 + " <-> " + host2 + " sealed.");
        }
    }
    void simulate_breach(String banned, BufferedWriter writer) throws IOException {
        // check id for validness
        if(!vertices.containsKey(banned)){
            writer.write("Some error occurred in simulate_breach.");
            return;
        }
        // count the # of components before and after the deletion of banned vertex
        int before = countComponents(null, null)[0];
        int after = countComponents(banned, null)[0];
        // check if banned is an isolated vertex
        if(vertices.get(banned).adj.isEmpty()){
            writer.write("Host " + banned + " is NOT an articulation point. Network remains the same.");
            return;
        }
        if(after > before){
            writer.write("Host " + banned + " IS an articulation point.\n");
            writer.write("Failure results in " + after + " disconnected components.");
        } else {
            writer.write("Host " + banned + " is NOT an articulation point. Network remains the same.");
        }
    }
    void simulate_breach(String host1, String host2, BufferedWriter writer) throws IOException {
        // check ids for validness
        if(!vertices.containsKey(host1) || !vertices.containsKey(host2)){
            writer.write("Some error occurred in simulate_breach.");
            return;
        }
        // check if given edge is valid
        if(!vertices.get(host1).edges.containsKey(host2)){
            writer.write("Some error occurred in simulate_breach.");
            return;
        }
        Edge bannedEdge = vertices.get(host1).edges.get(host2);
        int before = countComponents(null, null)[0];
        int after = countComponents(null, bannedEdge)[0];
        if(after > before){
            writer.write("Backdoor " + host1 + " <-> " + host2 + " IS a bridge.\n");
            writer.write("Failure results in " + after + " disconnected components.");
        }
        else{
            writer.write("Backdoor " + host1 + " <-> " + host2 + " is NOT a bridge. Network remains the same.");
        }
    }
    void scan_connectivity(BufferedWriter writer) throws IOException {
        // count components and check if it is > 1
        int comp = countComponents(null, null)[0];
        if(comp > 1){
            writer.write("Network has " + comp + " disconnected components.");
            return;
        }
        writer.write("Network is fully connected.");
    }
    void oracle_report(BufferedWriter writer) throws IOException {
        writer.write("--- Resistance Network Report ---\n");
        int[] result = countComponents(null, null);
        int comp = result[0]; int cycle = result[1];
        int numVertices = vertexList.size();
        // compute average bandwidth and clearance using BigDecimal
        double avgBandwidthRaw = (double) totalBandwidth / (double) totalUnsealed;
        double avgClearanceRaw = (double) totalClearance / (double) numVertices;
        BigDecimal avgBandwidth = BigDecimal.valueOf(avgBandwidthRaw).setScale(1, RoundingMode.HALF_UP);
        BigDecimal avgClearance = BigDecimal.valueOf(avgClearanceRaw).setScale(1, RoundingMode.HALF_UP);
        writer.write("Total Hosts: " + numVertices + "\n");
        writer.write("Total Unsealed Backdoors: " + totalUnsealed + "\n");
        writer.write("Network Connectivity: " + ((comp > 1) ? "Disconnected\n" : "Connected\n"));
        writer.write("Connected Components: " + comp + "\n");
        writer.write("Contains Cycles: " + ((cycle == 1) ? "Yes\n" : "No\n"));
        writer.write("Average Bandwidth: " + avgBandwidth + "Mbps\n");
        writer.write("Average Clearance Level: " + avgClearance);
    }
    int[] countComponents(String banned, Edge bannedEdge) {
        // counts the number of components using bfs where there is a banned vertex (it might be null)
        Dictionary<Boolean> visited = new Dictionary<>();
        Dictionary<String> parent = new Dictionary<>();
        int components = 0; int hasCycle = 0; // we also record whether there is a cycle or not
        for (Vertex u : vertexList) {
            if (u.id.equals(banned)) continue;
            if (!visited.containsKey(u.id)) {
                components++;
                if (bfs(u.id, visited, parent, banned, bannedEdge)) {
                    hasCycle = 1;
                }
            }
        }
        return new int[]{components, hasCycle}; // return the pair
    }
    boolean bfs(String start, Dictionary<Boolean> visited, Dictionary<String> parent, String banned, Edge bannedEdge) {
        // bfs with possible banned vertex and a banned edge
        Queue q = new Queue(); q.push(start);
        boolean foundCycle = false;
        visited.put(start, true); parent.put(start, null);
        while(!q.isEmpty()) {
            String cur = q.pop();
            for(Edge e : vertices.get(cur).adj) {
                // skip if sealed or banned
                if(e.sealed || e.equals(bannedEdge)) continue;
                String nxt = (e.first.equals(cur)) ? e.second : e.first;
                if(nxt.equals(banned)) continue;
                // visit the next vertex
                if(!visited.containsKey(nxt)){
                    visited.put(nxt, true);
                    parent.put(nxt, cur);
                    q.push(nxt);
                }
                else if(!nxt.equals(parent.get(cur))){
                    foundCycle = true;
                }
            }
        }
        return foundCycle;
    }
    void trace_route(String source, String target, int minBandwidth, int lambda, BufferedWriter writer) throws IOException {
        // check ids for validness
        if(!vertices.containsKey(source) || !vertices.containsKey(target)) {
            writer.write("Some error occurred in trace_route.");
            return;
        }
        // easy case
        if(source.equals(target)) {
            writer.write("Optimal route " + source + " -> " + source + ": " + source + " (Latency = 0ms)");
            return;
        }
        // we run standard dijkstra if lambda = 0
        if(lambda == 0){
            dijkstra(source, target, minBandwidth, writer);
            return;
        }
        // we run dijkstra with (cost, steps, current vtx, parent vtx)
        MinHeap<State> pq = new MinHeap<>();
        // we record the best (cost, steps) pairs for each vertex
        // if a pair dominates the other, the dominated one is not added
        // thus if we sort the costs as c_1 <= c_2 <= ... <= c_k, then s_1 >= s_2 >= ... >= s_k must hold
        // (otherwise there is a domination)
        Dictionary<ArrayList<Pair<Long, Integer>>> best = new Dictionary<>();
        best.put(source, new ArrayList<>());
        best.get(source).add(new Pair<>(0L, 0));
        // initialize
        pq.push(new State(0, 0, source, null));
        while(!pq.isEmpty()){
            State state = pq.pop();
            // we are done in this case
            if(state.current.equals(target)){
                ArrayList<String> path = state.getPathList();
                StringBuilder sb = new StringBuilder();
                sb.append("Optimal route ").append(source).append(" -> ").append(target).append(": ");
                for (int i = 0; i < path.size(); i++) {
                    if (i > 0) sb.append(" -> ");
                    sb.append(path.get(i));
                }
                sb.append(" (Latency = ").append(state.cost).append("ms)");
                writer.write(sb.toString());
                return;
            }

            Vertex v = vertices.get(state.current);
            // traverse neighbors
            for(Edge e : v.adj){
                if(e.sealed) continue;
                if(e.bandwidth < minBandwidth) continue;
                String next = (e.first.equals(state.current)) ? e.second : e.first;
                // if(state.containsInPath(next)) continue;
                if (v.clearance < e.firewall) continue;

                int nextSteps = state.steps + 1;
                long edgeCost = e.latency + (long) lambda * (nextSteps - 1);
                long newCost = state.cost + edgeCost;
                boolean dominated = false;
                ArrayList<Pair<Long,Integer>> list = best.get(next);

                if (list != null) {
                    for(Pair<Long, Integer> p : list){
                        // dominated case
                        if(p.first <= newCost && p.second <= nextSteps){
                            dominated = true;
                            break;
                        }
                    }
                }
                if(dominated) continue;
                // if not dominated, create a new state and add it to PQ, also add the (cost, steps) pair
                pq.push(new State(newCost, nextSteps, next, state));
                if(list != null){
                    best.get(next).add(new Pair<>(newCost, nextSteps));
                }
                else{
                    best.put(next, new ArrayList<>());
                    best.get(next).add(new Pair<>(newCost, nextSteps));
                }
            }
        }

        writer.write("No route found from " + source + " to " + target);
    }
    void dijkstra(String source, String target, int minBandwidth, BufferedWriter writer) throws IOException {
        // standard dijkstra with (cost, current vtx) pairs
        // we start from target to get the lexicographically smallest path easily
        MinHeap<Pair<Long, String>> pq = new MinHeap<>(); pq.push(new Pair<>(0L, target));
        Dictionary<String> parent = new Dictionary<>(); parent.put(target, null);
        Dictionary<Long> dist = new Dictionary<>(); dist.put(target, 0L);
        Dictionary<Boolean> visited = new Dictionary<>();
        while(!pq.isEmpty()) {
            Pair<Long, String> cur = pq.pop();
            // if already processed or distance is worse, skip
            if(visited.containsKey(cur.second)) continue;
            if(cur.first > dist.get(cur.second)) continue;
            // mark as visited
            visited.put(cur.second, true);
            // we are done in this case
            if(cur.second.equals(source)) {
                ArrayList<String> path = new ArrayList<>();
                for(String s = source; s != null; s = parent.get(s)) {
                    path.add(s);
                }
                StringBuilder sb = new StringBuilder();
                sb.append("Optimal route ").append(source).append(" -> ").append(target).append(": ");
                for(int i = 0; i < path.size(); i++){
                    sb.append(path.get(i));
                    if(i < path.size() - 1) sb.append(" -> ");
                }
                sb.append(" (Latency = ").append(dist.get(source)).append("ms)");
                writer.write(sb.toString());
                return;
            }
            Vertex v = vertices.get(cur.second);
            // traverse neighbors
            for(Edge e : v.adj) {
                if(e.sealed) continue;
                if(e.bandwidth < minBandwidth) continue;
                String next = e.first.equals(v.id) ? e.second : e.first;
                if(vertices.get(next).clearance < e.firewall) continue;
                long newCost = cur.first + e.latency;
                // update costs and add it to PQ
                if(!dist.containsKey(next) || newCost < dist.get(next)){
                    dist.put(next, newCost);
                    parent.put(next, v.id);
                    pq.push(new Pair<>(newCost, next));
                }
                else if(newCost == dist.get(next)){
                    if(!parent.containsKey(next) || (parent.get(next) != null && parent.get(next).compareTo(v.id) > 0)){
                        parent.put(next, v.id);
                    }
                }
            }
        }
        writer.write("No route found from " + source + " to " + target);
    }
}
