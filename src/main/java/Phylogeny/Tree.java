package Phylogeny;

import java.util.ArrayList;
import java.util.Locale;// so the newick tree has no german commas as decimal seperators

/** Builds a tree with NJ or UPGMA and their respective Node-classes.
 *  Writes the tree in Newick-format using in-order traversal
 *  @author Elias Riedling
 */
public abstract class Tree {
    protected Node root;

    public Node getRoot() {
        return this.root;
    }

    public Tree() {
        this.root = null;
    }

    /** builds the tree using UPGMA or NJ
     *
     * @return the root of the built tree
     */
    public abstract Node buildTree(double[][] matrix, ArrayList<String> taxa);

    /** write newick format recursively, call the recursive function*/
    public static String writeNewick(Node root) {
        StringBuilder sb = new StringBuilder();
        writeNode(root, null, null, sb);
        sb.append(';');
        return sb.toString();
    }

    /**
     * Appends the Newick representation of the subtree rooted at node to the stringbuilder.
     *
     * @param node         the node to write
     * @param cameFrom     the node we arrived from (null for the root); the edge back to it is skipped,
     *                     since edges are stored in both directions
     * @param branchLength length of the edge from `cameFrom` to `node` (null for the root, which has no branch length)
     * @param sb           the output buffer
     */
    private static void writeNode(Node node, Node cameFrom, Double branchLength, StringBuilder sb) {
        boolean first = true;        // true until the first child is written: decides between '(' and ','
        boolean hasChildren = false; // false for leaves: decides whether a closing ')' is needed

        // Step 1: write all children (every neighbor except the one we came from)
        for (Node.Edge edge : node.getEdges()) {
            if (edge.getTarget() == cameFrom) {
                continue; // this edge points back to the parent, so it's not a child
            }

            // The first child opens the group with '(', every further child is separated by ','
            sb.append(first ? '(' : ',');
            first = false;
            hasChildren = true;

            // Recurse into the child: this node becomes its cameFrom,
            // and the edge length becomes the child's branch length
            writeNode(edge.getTarget(), node, edge.getLength(), sb);
        }

        // Step 2: close the child group (only if there was one)
        if (hasChildren) {
            sb.append(')');
        }

        // Step 3: write the label, which comes after the children in Newick.
        // Internal nodes have a null label and write nothing here.
        if (node.getLabel() != null) {
            sb.append(node.getLabel());
        }

        // Step 4: write the branch length to the parent as ":length".
        // Locale.US forces a decimal point instead of a decimal comma.
        // The root has no parent, so branchLength is null and nothing is written.
        if (branchLength != null) {
            sb.append(':').append(String.format(Locale.US, "%.6f", branchLength));
        }
    }
}
