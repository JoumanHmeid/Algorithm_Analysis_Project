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



public class mstprogram{

static String [] vertices;
static List<String> edges = new ArrayList<>();
static List<String> directivesList = new ArrayList<>();
static String[] directives;
static Map<String, List<Edge>> graph = new HashMap<>();
static MultiwayTreeNode mstRoot = null;
static List<String> visitedOrder = new ArrayList<>();
static Map<String, Integer> vertexDepth = new HashMap<>();

        public static void main(String[] args) {

        String inputfile = args[0]; // Get the filename from command line argument
        getinput(inputfile);



/*
print-mst u //Print the MST using u as the root
path u v //Print the path from u to v in the MST
insert-edge u v w //Insert edge (u,v) with weight w in the graph
decrease-weight u v w //Decrease the weight of edge (u,v) by w units
quit //This is the last directive.
*/



for (String directive : directives){
System.out.println(directive);
    if (directive.startsWith("print-mst")){
        String[] parts = directive.split(" ");
        String rootVertex = parts[1];
        constructMST(rootVertex);
        printVisitedOrder();
    }

    if (directive.startsWith("path")){
        String[] parts = directive.split(" ");
        String u = parts[1];
        String v = parts[2];
        printPath(u, v);
    }



    if (directive.startsWith("insert-edge")){//review this method
        String[] parts = directive.split(" ");
        String u = parts[1];
        String v = parts[2];
        double w = Double.parseDouble(parts[3]);
        insertEdge(u, v, w);
    }
    if (directive.startsWith("decrease-weight")){
        String[] parts = directive.split(" ");
        String u = parts[1];
        String v = parts[2];
        double w = Double.parseDouble(parts[3]);
        decreaseWeight(u, v, w);
    }


    
}





        }



static void getinput(String inputfile){

//int [] vertices = 
int count=0;

  try (BufferedReader br = new BufferedReader(new FileReader(inputfile))) {
    //int a=0;
            String line;
            int num;
            int vc=0, ec=0;
            while ((line = br.readLine()) != null) {  // Read line by line
            //a++;
               
                //System.out.println(line);

            if (isInteger(line)){
                if (count==1){
                    //System.out.println(line + " is an integer.");
                    num = Integer.parseInt(line);
                    edges  = new ArrayList<>(num);
                    count=2;
                }
                if (count==0){
                    //System.out.println(line + " is an integer.");
                    num = Integer.parseInt(line);
                    vertices = new String [num];
                    count=1;
                }
            }


           /* if (vertices[0]==null){
                while(!isIntegesr(line)){
                    int t=0;
                    vertices[t++]=line;

                }
                printArray(vertices);
            }*/

        if (count==1&&!isInteger(line)){
            vertices[vc]=line;
            //System.out.println("a is: "+a);
              //  printArray(vertices);
            vc++;
        }



        if (line.startsWith("print-mst")||line.startsWith("path")||
        line.startsWith("insert-edge")||line.startsWith("decrease-weight")){
            directivesList.add(line);
            count=3;
        }
        if(line.startsWith("print-mst")){
        count=4;
    }

        if (count==2&&!isInteger(line)){
            edges.add(line);
            //System.out.println(ec);
            ec++;
        }


            }//end of reading lines

        // After reading all vertices and edges, construct the graph
        constructGraph();

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

    //printArray(vertices);
    directives = directivesList.toArray(new String[0]);
   // printArray(directives);
    //printArray(edges);


}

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
        Double weight = Double.parseDouble(parts[2]);

        // Add the edge in both directions since the graph is undirected
        graph.get(vertex1).add(new Edge(vertex2, weight));
        graph.get(vertex2).add(new Edge(vertex1, weight));
    }
}


static void insertEdge(String vertex1, String vertex2, double weight) {
    // Add the new edge to the edges list
    String newEdge = vertex1 + " " + vertex2 + " " + weight;
    edges.add(newEdge);
}

static void decreaseWeight(String vertex1, String vertex2, double newWeight) {
    // Update the weight of the existing edge in the edges list
    for (int i = 0; i < edges.size(); i++) {
        String[] parts = edges.get(i).split(" ");
        if ((parts[0].equals(vertex1) && parts[1].equals(vertex2)) ||
            (parts[0].equals(vertex2) && parts[1].equals(vertex1))) {
            edges.set(i, vertex1 + " " + vertex2 + " " + newWeight);
            break;
        }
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

    public static void printArray(String[] arr) {
        for (String str : arr) {
            System.out.print(str + " ");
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

// Multiway tree node class
static class MultiwayTreeNode {
    String vertex;
    MultiwayTreeNode firstChild;
    MultiwayTreeNode nextSibling;
    MultiwayTreeNode parent;

    MultiwayTreeNode(String vertex) {
        this.vertex = vertex;
    }
}

// Method to apply Prim's algorithm and construct the MST
static void constructMST(String root) {
    mstRoot = new MultiwayTreeNode(root);
    visitedOrder.clear();
    vertexDepth.clear();

    MinHeap minHeap = new MinHeap();
    Set<String> visited = new HashSet<>();
    Map<String, MultiwayTreeNode> nodeMap = new HashMap<>();

    nodeMap.put(root, mstRoot);
    visited.add(root);
    visitedOrder.add(root);
    vertexDepth.put(root, 0);

    for (Edge edge : graph.get(root)) {
        minHeap.add(edge);
    }

    while (!minHeap.isEmpty()) {
        Edge minEdge = minHeap.poll();
        if (visited.contains(minEdge.vertex)) continue;

        visited.add(minEdge.vertex);
        visitedOrder.add(minEdge.vertex);
        MultiwayTreeNode newNode = new MultiwayTreeNode(minEdge.vertex);
        nodeMap.put(minEdge.vertex, newNode);

        // Find the parent node in the MST
        MultiwayTreeNode parentNode = null;
        for (Edge edge : graph.get(minEdge.vertex)) {
            if (visited.contains(edge.vertex)) {
                parentNode = nodeMap.get(edge.vertex);
                break;
            }
        }

        if (parentNode != null) {
            // Insert the new node in sorted order among the children
            insertChildInOrder(parentNode, newNode);
            vertexDepth.put(minEdge.vertex, vertexDepth.get(parentNode.vertex) + 1);
        }

        for (Edge edge : graph.get(minEdge.vertex)) {
            if (!visited.contains(edge.vertex)) {
                // Check if the edge offers a better path
                Integer index = minHeap.vertexIndexMap.get(edge.vertex);
                if (index != null && edge.weight < minHeap.heap.get(index).weight) {
                    minHeap.decreaseKey(edge.vertex, edge.weight);
                } else {
                    minHeap.add(edge);
                }
            }
        }
    }
}

// Method to insert a node in sorted order among its siblings
static void insertChildInOrder(MultiwayTreeNode parent, MultiwayTreeNode child) {
    if (parent.firstChild == null) {
        parent.firstChild = child;
    } else {
        MultiwayTreeNode current = parent.firstChild;
        MultiwayTreeNode prev = null;
        while (current != null && current.vertex.compareTo(child.vertex) < 0) {
            prev = current;
            current = current.nextSibling;
        }
        if (prev == null) {
            child.nextSibling = parent.firstChild;
            parent.firstChild = child;
        } else {
            child.nextSibling = prev.nextSibling;
            prev.nextSibling = child;
        }
    }
    child.parent = parent;
}

// Method to count the number of parents (ancestors) of a node
static int countParents(String vertex) {
    MultiwayTreeNode node = findNode(mstRoot, vertex);
    int count = 0;
    while (node != null && node.parent != null) {
        count++;
        node = node.parent;
    }
    return count;
}

// Method to find a node in the MST
static MultiwayTreeNode findNode(MultiwayTreeNode root, String vertex) {
    if (root == null) return null;
    if (root.vertex.equals(vertex)) return root;
    MultiwayTreeNode found = findNode(root.firstChild, vertex);
    if (found != null) return found;
    return findNode(root.nextSibling, vertex);
}

// Method to cut a node from its parent
static void cut(MultiwayTreeNode node) {
    if (node == null || node.parent == null) return;

    MultiwayTreeNode parent = node.parent;
    if (parent.firstChild == node) {
        parent.firstChild = node.nextSibling;
    } else {
        MultiwayTreeNode sibling = parent.firstChild;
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
static void link(MultiwayTreeNode parent, MultiwayTreeNode child) {
    if (parent == null || child == null) return;

    child.parent = parent;
    child.nextSibling = parent.firstChild;
    parent.firstChild = child;
}

// Method to change the root of the MST
static void changeRoot(String newRoot) {
    MultiwayTreeNode newRootNode = findNode(mstRoot, newRoot);
    if (newRootNode == null) {
        System.out.println("Error: New root node not found.");
        return;
    }

    // Cut the new root node from its current parent
    cut(newRootNode);

    // Re-link the tree to make the new root the actual root
    MultiwayTreeNode current = newRootNode;
    while (current.parent != null) {
        MultiwayTreeNode oldParent = current.parent;
        cut(oldParent);
        //System.out.println("oldParent.vertex "+oldParent.vertex);//debugging
        link(current, oldParent);
        current = oldParent;
    }

    // Update the root reference
    mstRoot = newRootNode;
    System.out.println("Root changed to: " + newRoot);
}

// Method to print the MST
static void printMST() {
    if (mstRoot == null) {
        System.out.println("MST has not been constructed.");
        return;
    }
    printMSTNode(mstRoot, 0);
}

// Helper method to recursively print each node and its children
static void printMSTNode(MultiwayTreeNode node, int depth) {
    if (node == null){
        System.out.println("node is null");
        return;
    } 

    // Print the current node with indentation based on depth
    for (int i = 0; i < depth; i++) {
        System.out.print(".");
    }
    System.out.println(node.vertex);

    // Recursively print the first child and its siblings
    printMSTNode(node.firstChild, depth + 1);
    printMSTNode(node.nextSibling, depth);
}

// Method to print the order of vertices visited with indentation
static void printVisitedOrder() {
    System.out.println("Order of vertices visited:");
    for (String vertex : visitedOrder) {
        int depth = vertexDepth.get(vertex);
        for (int i = 0; i < depth; i++) {
            System.out.print(". "); // Two spaces per depth level
        }
        System.out.println(vertex);
    }
}

static void printPath(String u, String v) {
    MultiwayTreeNode nodeU = findNode(mstRoot, u);
    MultiwayTreeNode nodeV = findNode(mstRoot, v);

    if (nodeU == null || nodeV == null) {
        System.out.println("Error: One or both vertices not found in MST");
        return;
    }

    // Find the path from u to the root
    List<String> pathU = new ArrayList<>();
    while (nodeU != null) {
        pathU.add(nodeU.vertex);
        nodeU = nodeU.parent;
    }

    // Find the path from v to the root
    List<String> pathV = new ArrayList<>();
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

    // Print the path from u to the common ancestor
    for (int k = 0; k <= i + 1; k++) {
        System.out.print(pathU.get(k) + " ");
    }

    // Print the path from the common ancestor to v
    for (int k = j; k >= 0; k--) {
        System.out.print(pathV.get(k) + " ");
    }
    System.out.println();
}

// Method to evert the tree at a given node
static void evert(MultiwayTreeNode u) {
    if (u == null) return;

    // Cut the node u from its parent
    cut(u);

    // Traverse from the original root to the new root u
    MultiwayTreeNode current = u;
    while (current.parent != null) {
        MultiwayTreeNode oldParent = current.parent;
        cut(oldParent);
        link(current, oldParent);
        current = oldParent;
    }

    // Update the root reference to the new root u
    mstRoot = u;
}

// Class to represent a priority queue with decrease key operation
static class MinHeap {
    private List<Edge> heap;
    private Map<String, Integer> vertexIndexMap; // Cross-reference map

    public MinHeap() {
        heap = new ArrayList<>();
        vertexIndexMap = new HashMap<>();
    }

    public void add(Edge edge) {
        heap.add(edge);
        int index = heap.size() - 1;
        vertexIndexMap.put(edge.vertex, index); // Update map
        heapifyUp(index);
    }

    public Edge poll() {
        if (heap.isEmpty()) return null;
        Edge min = heap.get(0);
        Edge last = heap.remove(heap.size() - 1);
        vertexIndexMap.remove(min.vertex); // Remove from map
        if (!heap.isEmpty()) {
            heap.set(0, last);
            vertexIndexMap.put(last.vertex, 0); // Update map
            heapifyDown(0);
        }
        return min;
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public void decreaseKey(String vertex, double newWeight) {
        Integer index = vertexIndexMap.get(vertex);
        if (index == null) return; // Vertex not found
        Edge edge = heap.get(index);
        edge.weight = newWeight;
        heapifyUp(index);
    }

    private void heapifyUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (heap.get(index).weight >= heap.get(parentIndex).weight) break;
            swap(index, parentIndex);
            index = parentIndex;
        }
    }

    private void heapifyDown(int index) {
        int size = heap.size();
        while (index < size) {
            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;
            int smallest = index;
            if (leftChild < size && heap.get(leftChild).weight < heap.get(smallest).weight) {
                smallest = leftChild;
            }
            if (rightChild < size && heap.get(rightChild).weight < heap.get(smallest).weight) {
                smallest = rightChild;
            }
            if (smallest == index) break;
            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int i, int j) {
        Edge temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
        // Update the map with new indices
        vertexIndexMap.put(heap.get(i).vertex, i);
        vertexIndexMap.put(heap.get(j).vertex, j);
    }
}

}