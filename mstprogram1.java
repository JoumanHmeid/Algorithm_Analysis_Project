import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

public class mstprogram1 {

    static String[] vertices;
    static String[] edges;
    static List<String> directivesList = new ArrayList<>();
    static String[] directives;
    static Map<String, List<Edge>> graph = new HashMap<>();
    static TreeNode mstRoot;
    static List<String> visitedOrder = new ArrayList<>();
    //static Map<String, Integer> vertexDepth = new HashMap<>();

    public static void main(String[] args) {
        String inputfile = args[0]; // Get the filename from command line argument
        getinput(inputfile);

        for (String directive : directives) {
            System.out.println("Directive-----------------> " + directive);
            if (directive.startsWith("print-mst")) {
                String[] parts = directive.split(" ");
                String rootVertex = parts[1];
                constructMST(rootVertex);
                printMST(mstRoot);
                //printVisitedOrder();
            }
            if (directive.startsWith("path")) {
                String[] parts = directive.split(" ");
                String u = parts[1];
                String v = parts[2];
                printPath(u, v);
            }
            if (directive.startsWith("insert-edge")) {
                String[] parts = directive.split(" ");
                String u = parts[1];
                String v = parts[2];
                double w = Double.parseDouble(parts[3]);
                insertEdge(u, v, w);
            }
            if (directive.startsWith("decrease-weight")) {
                String[] parts = directive.split(" ");
                String u = parts[1];
                String v = parts[2];
                double w = Double.parseDouble(parts[3]);
                decreaseWeight(u, v, w);
            }

        }

    }

    static void getinput(String inputfile) {

        // int [] vertices =
        int count = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(inputfile))) {
            // int a=0;
            String line;
            int num;
            int vc = 0, ec = 0;
            while ((line = br.readLine()) != null) { // Read line by line
                // a++;

                System.out.println(line);

                if (isInteger(line)) {
                    if (count == 1) {
                        // System.out.println(line + " is an integer.");
                        num = Integer.parseInt(line);
                        edges = new String[num];
                        count = 2;
                    }
                    if (count == 0) {
                        // System.out.println(line + " is an integer.");
                        num = Integer.parseInt(line);
                        vertices = new String[num];
                        count = 1;
                    }
                }

                /*
                 * if (vertices[0]==null){
                 * while(!isIntegesr(line)){
                 * int t=0;
                 * vertices[t++]=line;
                 *
                 * }
                 * printArray(vertices);
                 * }
                 */

                if (count == 1 && !isInteger(line)) {
                    vertices[vc] = line;
                    // System.out.println("a is: "+a);
                    // printArray(vertices);
                    vc++;
                }

                if (line.startsWith("print-mst") || line.startsWith("path") || line.startsWith("insert-edge")
                        || line.startsWith("decrease-weight")) {
                    directivesList.add(line);
                    count = 3;
                }
                if (line.startsWith("print-mst")) {
                    count = 4;
                }

                if (count == 2 && !isInteger(line)) {
                    edges[ec] = line;
                    System.out.println(ec);
                    ec++;
                }

            }

            // After reading all vertices and edges, construct the graph
            constructGraph();

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        //printArray(vertices);
        directives = directivesList.toArray(new String[0]);
        //printArray(directives);
        //printArray(edges);

    }
/*static void printVisitedOrder() {
    System.out.println("Order of vertices visited:");
    for (String vertex : visitedOrder) {
        int depth = vertexDepth.get(vertex);
        for (int i = 0; i < depth; i++) {
            System.out.print(". "); // Two spaces per depth level
        }
        System.out.println(vertex);
    }
}*/
    // Method to construct the graph from vertices and edges
    static void constructGraph() {
        // Initialize the graph with vertices
        for (String vertex : vertices) {
            graph.put(vertex, new LinkedList<>());
        }

        // Add edges to the graph
        for (String edge : edges) {
            String[] parts = edge.split(" ");
            String vertex1 = parts[0];
            String vertex2 = parts[1];
            double weight = Double.parseDouble(parts[2]);

            // Add the edge in both directions since the graph is undirected
            graph.get(vertex1).add(new Edge(vertex2, weight));
            graph.get(vertex2).add(new Edge(vertex1, weight));
        }
    }

    // Class to represent an edge
    static class Edge {
        String vertex;
        double weight;

        Edge(String vertex, double weight) {
            this.vertex = vertex;
            this.weight = weight;
        }
    }

    // Class to represent a node in the multiway tree
    static class TreeNode {
        String vertex;
        TreeNode firstChild;
        TreeNode nextSibling;
        TreeNode previousSibling;
        TreeNode parent;

        TreeNode(String vertex) {
            this.vertex = vertex;
        }
    }

    // Method to apply Prim's algorithm and construct the MST
    static TreeNode primMST(String startVertex) {
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingDouble(e -> e.weight));
        Set<String> visited = new HashSet<>();
        Map<String, TreeNode> nodeMap = new HashMap<>();
        visitedOrder.clear(); // Clear previous visited order

        // Initialize the starting node
        TreeNode root = new TreeNode(startVertex);
        nodeMap.put(startVertex, root);
        visited.add(startVertex);
        visitedOrder.add(startVertex); // Add to visited order

        // Add all edges from the start vertex to the priority queue
        pq.addAll(graph.get(startVertex));

        while (!pq.isEmpty()) {
            Edge edge = pq.poll();
            String vertex = edge.vertex;

            if (!visited.contains(vertex)) {
                visited.add(vertex);
                visitedOrder.add(vertex); // Add to visited order

                // Create a new tree node for the vertex
                TreeNode newNode = new TreeNode(vertex);
                nodeMap.put(vertex, newNode);

                // Find the parent node in the tree
                TreeNode parentNode = nodeMap.get(edge.vertex);

                // Add the new node as a child of the parent node
                if (parentNode.firstChild == null) {
                    parentNode.firstChild = newNode;
                } else {
                    TreeNode sibling = parentNode.firstChild;
                    TreeNode prev = null;
                    while (sibling != null && sibling.vertex.compareTo(newNode.vertex) < 0) {
                        prev = sibling;
                        sibling = sibling.nextSibling;
                    }
                    if (prev == null) {
                        newNode.nextSibling = parentNode.firstChild;
                        parentNode.firstChild = newNode;
                    } else {
                        newNode.nextSibling = prev.nextSibling;
                        prev.nextSibling = newNode;
                    }
                }
                newNode.parent = parentNode;

                // Add all edges from the new vertex to the priority queue
                for (Edge e : graph.get(vertex)) {
                    if (!visited.contains(e.vertex)) {
                        pq.add(e);
                    }
                }
            }
        }

        return root;
    }

    public static void printArray(String[] arr) {
        for (String str : arr) {
            System.out.print(str + "    ");
        }
        System.out.println();
    }

    public static boolean isInteger(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Method to find the path between two vertices in the tree
    static List<String> findPath(TreeNode root, String u, String v) {
        List<String> pathU = new ArrayList<>();
        List<String> pathV = new ArrayList<>();

        TreeNode nodeU = findNode(root, u);
        TreeNode nodeV = findNode(root, v);

        if (nodeU == null || nodeV == null) {
            return null; // One or both vertices not found
        }

        // Trace path from u to root
        while (nodeU != null) {
            pathU.add(nodeU.vertex);
            nodeU = nodeU.parent;
        }

        // Trace path from v to root
        while (nodeV != null) {
            pathV.add(nodeV.vertex);
            nodeV = nodeV.parent;
        }

        // Find the common ancestor
        int i = pathU.size() - 1;
        int j = pathV.size() - 1;
        while (i >= 0 && j >= 0 && pathU.get(i).equals(pathV.get(j))) {
            i--;
            j--;
        }

        // Combine paths to form the path from u to v
        List<String> path = new ArrayList<>();
        for (int k = 0; k <= i + 1; k++) {
            path.add(pathU.get(k));
        }
        for (int k = j; k >= 0; k--) {
            path.add(pathV.get(k));
        }

        return path;
    }

    // Method to change the root of the tree
    static void changeRoot(TreeNode newRoot) {
        if (newRoot == null) return;

        // Cut the new root node from its current parent
        cut(newRoot);

        // Re-link the tree to make the new root the actual root
        TreeNode current = newRoot;
        while (current.parent != null) {
            TreeNode oldParent = current.parent;
            cut(oldParent);
            link(current, oldParent);
            current = oldParent;
        }

        // Update the root reference
        mstRoot = newRoot;
    }

    // Method to cut a node from its parent
    static void cut(TreeNode node) {
        if (node == null || node.parent == null) return;

        TreeNode parent = node.parent;
        if (parent.firstChild == node) {
            parent.firstChild = node.nextSibling;
        } else {
            TreeNode sibling = parent.firstChild;
            while (sibling != null && sibling.nextSibling != node) {
                sibling = sibling.nextSibling;
            }
            if (sibling != null) {
                sibling.nextSibling = node.nextSibling;
            }
        }
        node.parent = null;
        node.nextSibling = null;
    }

    // Method to link a node to a new parent
    static void link(TreeNode parent, TreeNode child) {
        if (parent == null || child == null) return;

        child.parent = parent;
        child.nextSibling = parent.firstChild;
        if (parent.firstChild != null) {
            parent.firstChild.previousSibling = child;
        }
        parent.firstChild = child;
    }

    // Method to evert the tree at a given node
    static void evert(TreeNode u) {
        if (u == null) return;

        // Cut the node u from its parent
        cut(u);

        // Traverse from the original root to the new root u
        TreeNode current = u;
        while (current.parent != null) {
            TreeNode oldParent = current.parent;
            cut(oldParent);
            link(current, oldParent);
            current = oldParent;
        }

        // Update the root reference to the new root u
        mstRoot = u;
    }

    // Method to print the MST in preorder
    static void printMST(TreeNode root) {
        printMSTHelper(root, "");
        printVisitedOrder(); // Print the visited order after printing the MST
    }

    static void printMSTHelper(TreeNode node, String indent) {
        if (node == null) return;
        System.out.println(indent + node.vertex);

        // Collect children in a list to sort them
        List<TreeNode> children = new ArrayList<>();
        TreeNode child = node.firstChild;
        while (child != null) {
            children.add(child);
            child = child.nextSibling;
        }

        // Sort children by vertex identifier
        children.sort(Comparator.comparing(n -> n.vertex));

        // Recursively print each child with increased indentation
        for (TreeNode c : children) {
            printMSTHelper(c, indent + ". ");
        }
    }

    static void printVisitedOrder() {
        System.out.println("Order of vertices visited:");
        for (String vertex : visitedOrder) {
            System.out.println(vertex);
        }
    }

    // Method to print the path between two vertices
    static void printPath(String u, String v) {
        List<String> path = findPath(mstRoot, u, v);
        if (path == null) {
            System.out.println("Invalid Operation");
        } else {
            System.out.println(String.join(", ", path));
        }
    }

    // Updated insertEdge method
    static void insertEdge(String u, String v, double w) {
//fill this method
    }

    // Updated decreaseWeight method
    static void decreaseWeight(String u, String v, double w) {
        
    }

    static TreeNode findNode(TreeNode root, String vertex) {
        if (root == null) return null;
        if (root.vertex.equals(vertex)) return root;

        TreeNode child = root.firstChild;
        while (child != null) {
            TreeNode result = findNode(child, vertex);
            if (result != null) return result;
            child = child.nextSibling;
        }
        return null;
    }

    static void constructMST(String rootVertex) {
        mstRoot = primMST(rootVertex);
    }

}