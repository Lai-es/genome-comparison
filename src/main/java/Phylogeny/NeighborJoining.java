package Phylogeny;

import java.util.ArrayList;

/** Implementation of the Neighbor-Joining algorithm with midpoint-rooting
 * @author Elias Riedling
 */
public class NeighborJoining extends Tree {

    public class NJNode extends Node {

        /** Leaf constructor. */
        public NJNode(String label) {
            super(label);
        }

        /** Internal node constructor: joins i and j with their computed branch lengths. */
        public NJNode(NJNode i, NJNode j, double lengthToI, double lengthToJ) {
            super(null);
            connect(this, i, lengthToI);
            connect(this, j, lengthToJ);
        }
    }

    public NeighborJoining() {
        super();
    }

    @Override
    public Node buildTree(double[][] matrix, ArrayList<String> taxa) {
        return null;
    }

    private Node rootNJTree(Node root) {

        return root;
    }
}
