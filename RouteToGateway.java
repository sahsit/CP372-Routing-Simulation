import java.util.*;

public class RouteToGateway {
    static final long INF = Long.MAX_VALUE / 4;

    static class Result {
        long[] dist; // dist[5] = 8 means shortest path cost to node 5 is 8
        int[] pred; // pred[5] = 3, then the path to 5 came through 3
        Result(int n) {
            dist = new long[n + 1];
            pred = new int[n + 1];
        }
    }

    static class State {
        int node; 
        long dist;
        State(int node, long dist) {
            this.node = node;
            this.dist = dist;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            // n = number of routers
            int n = Integer.parseInt(sc.nextLine().trim());
        
            // create graph with n
            int[][] graph = new int[n + 1][n + 1];
        
            // map input adjacency matrix to our graph variable to store it
            for (int i = 1; i <= n; i++) {
                String[] parts = sc.nextLine().trim().split("\\s+");
        
                if (parts.length != n) {
                    System.out.println("Invalid input.");
                    return;
                }
        
                for (int j = 1; j <= n; j++) {
                    graph[i][j] = Integer.parseInt(parts[j - 1]);
                }
            }
        
            // read gateway list
            String[] gatewayParts = sc.nextLine().trim().split("\\s+");
            List<Integer> gateways = new ArrayList<>();
            boolean[] isGateway = new boolean[n + 1];
        
            
            for (String s : gatewayParts) {
                int g = Integer.parseInt(s);
                if (g < 1 || g > n) {
                    System.out.println("Invalid input.");
                    return;
                }
                gateways.add(g);
                isGateway[g] = true;
            }
        
            // read SA router from input
            int sa = Integer.parseInt(sc.nextLine().trim());
            if (sa < 1 || sa > n) {
                System.out.println("Invalid input.");
                return;
            }
        

        // Build transpose graph
        int[][] transpose = transpose(graph, n);

        // 1) Distances for source -> SA
        //    Run from SA on transpose graph.
        //    Gateways are dead ends so they cannot be intermediate nodes.
        Result toSA = dijkstra(transpose, n, sa, isGateway);

        // 2) Distances for SA -> gateway
        //    Run from SA on original graph.
        //    Gateways are dead ends so the first gateway reached is the exit gateway.
        Result fromSA = dijkstra(graph, n, sa, isGateway);


        

        for (int src = 1; src <= n; src++) {
            
            // only non-gateway routers get forwarding tables
            if (isGateway[src]) {
                continue;
            } 

            System.out.println("Forwarding Table for " + src);
            System.out.println("To    Cost    Next Hop");

            // loop through 
            for (int g : gateways) {
                long cost1 = toSA.dist[src];   // src -> SA
                long cost2 = fromSA.dist[g];   // SA -> g

                if (cost1 >= INF || cost2 >= INF) {
                    System.out.println(g + " -1 -1");
                    continue;
                }

                long totalCost = cost1 + cost2;
                int nextHop;

                if (src == sa) {
                    nextHop = firstHopFromSource(sa, g, fromSA.pred);
                } else {
                    // Since toSA was run on the transpose graph from SA
                    // pred[src] is exactly the "next hop" from src toward SA in original graph
                    nextHop = toSA.pred[src];
                }

                if (nextHop == -1 || nextHop == 0) {
                    System.out.println(g + " -1 -1");
                } else {
                    System.out.println(g + "       " + totalCost + "       " + nextHop);
                }
            }
        }
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    static int[][] transpose(int[][] graph, int n) {
        int[][] t = new int[n + 1][n + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n; j++) {
                t[j][i] = graph[i][j];
            }
        }
        return t;
    }

    static Result dijkstra(int[][] graph, int n, int start, boolean[] isGateway) {
        Result res = new Result(n);
        Arrays.fill(res.dist, INF);
        Arrays.fill(res.pred, -1);

        PriorityQueue<State> pq = new PriorityQueue<>(
            (a, b) -> {
                if (a.dist != b.dist) {
                    return Long.compare(a.dist, b.dist);
                }
                return Integer.compare(a.node, b.node);
            }
        );

        res.dist[start] = 0;
        pq.add(new State(start, 0));

        boolean[] visited = new boolean[n + 1];

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            int u = cur.node;
    
            if (visited[u]) {
                continue;
            }
    
            visited[u] = true;
    
            // Gateways are allowed as destinations, but not as intermediate nodes.
            if (u != start && isGateway[u]) {
                continue;
            }
    
            for (int v = 1; v <= n; v++) {
                int w = graph[u][v];
    
                if (w == -1) {
                    continue;
                }
    
                if (u == v) {
                    continue;
                }
    
                if (visited[v]) {
                    continue;
                }

                long nd = res.dist[u] + w;

                if (nd < res.dist[v]) {
                    res.dist[v] = nd;
                    res.pred[v] = u;
                    pq.add(new State(v, nd));
                } else if (nd == res.dist[v]) {
                    // simple tie-break: smaller predecessor index
                    if (res.pred[v] == -1 || u < res.pred[v]) {
                        res.pred[v] = u;
                        pq.add(new State(v, nd));
                    }
                }
            }
        }

        return res;
    }

    // Reconstruct first hop from source to destination using predecessor tree
    // built from a Dijkstra run whose start node is 'source'.
    static int firstHopFromSource(int source, int dest, int[] pred) {
        if (source == dest) {
            return source;
        }
        if (pred[dest] == -1) {
            return -1;
        }

        int cur = dest;
        while (pred[cur] != -1 && pred[cur] != source) {
            cur = pred[cur];
        }

        if (pred[cur] == -1) {
            return -1;
        }

        return cur;
    }




}