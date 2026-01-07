Jouman Hmeid 
211410033

/////////
COMPILATION: there is only 1 file. only the mstprogram.java file has to be compiled, the main method is also here. 
/////////

Graph Representation:
The graph is represented using an adjacency list stored in a Map<String, List<Edge>>, where each vertex maps to a list of its connected edges.

Multiway Tree:
The MST is stored as a multiway tree using the MultiwayTreeNode class. Each node has pointers to its firstChild, nextSibling, and parent.

Priority Queue:
A custom MinHeap class is used to manage edges during Prim's algorithm. It supports efficient decreaseKey operations using a cross-reference map for quick access to heap indices.


MAIN OPERATIONS:

->  The constructGraph method initializes the graph from a list of vertices and edges read from an input file.
->  The constructMST method applies Prim's algorithm to build the MST from a specified root vertex. It uses a priority queue to      select the minimum weight edges and constructs the tree incrementally.
->  The insertEdge method adds a new edge to the graph's edge list.
->  The decreaseWeight method updates the weight of an existing edge in the edge list.
->  The program includes methods to cut and link nodes in the tree, as well as an evert method to change the root of the tree.
->  The printPath method finds and prints the path between two vertices in the MST.
->  The printMST method outputs the structure of the MST, showing each node and its children with indentation based on depth.
->  The program processes a series of directives from the input file, executing commands such as print-mst, path, insert-edge, and decrease-weight.

Program Flow
The program takes the input file command-line argument. The vertices, edges and directives are then added to their correseponding arrays making them easier to process throughout the program.
Then directives are carried out one by one, each referencing the necessary parts of the code and carrying out the tasks requested.

///////////
BUGS: 
the output of the prims algorithm does not match the output files provided with the homework. I built the nodes without previoussibling implementation and afterwards adding previoussibling and implementing it into all of the other linked methods kept resulting in errors that i wasnt able to fix and the program became too problematic. Furthermore, because I tried to limit the amount of times that the mst is constructed by making incremental changes, the output and the order of the mst after changes are made has some errors. This has to do with my logic errors in the implementation of evert and making incremental updates to the tree by adjusting parents and siblings after the insert-edge and decrease-weight methods are implemented. 
////////////