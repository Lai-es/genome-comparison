package Phylogeny;

import Phylogeny.SLC.SLCNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

/** Builds an all-vs-all distance matrix with the mash distances in PHYLIP-format
 * and builds a phylogenetic tree with UPGMA or NJ
 * <p>
 * Entrypoint for Phylogeny-related work.
 * @author Elias Riedling
 */
public class PhylogenyLauncher {

    public enum Method { UPGMA, NJ, SLC }

    /** Stores the newick-format and the ascii of the computed tree
     * @param newick newick-format of the tree(s).
     * @param asciiTrees ascii drawing of the tree(s)
     */
    public record ComputedTree(String newick, String asciiTrees) {}

    private static final double SLC_THRESHOLD = 0.05;

    /** Computes the phylogenetic tree from the sequence data
     *
     * @param saveLocation  the location where the PHYLIP matrix should be saved
     * @param taxa          the list of taxa, including names and sequences for the distance computation
     * @param lowerTriangle whether to only write the lower triangle of the PHYLIP matrix
     * @param method        which phylogenetic method to use
     * @param rootNJ        when the tree is built with NJ: whether to root the tree
     *
     * @return the phylogenetic tree on the taxa in Newick-format and as ASCII
     */
    public static ComputedTree computePhylogeny(String saveLocation, ArrayList<String> taxa,
                                                boolean lowerTriangle, Method method, boolean rootNJ) {
        // check first, so the matrix computation never sees empty or trivial input
        Optional<ComputedTree> trivial = handleTrivialCases(taxa);
        if (trivial.isPresent()) return trivial.get();

        double[][] distanceMatrix = DistanceMatrix.calculateDistanceMatrix(taxa);
        return computePhylogenyFromMatrix(saveLocation, taxa, distanceMatrix, lowerTriangle, method, rootNJ);
    }

    /** Computes the phylogenetic tree from a precomputed distance matrix
     *
     * @param saveLocation   the location where the PHYLIP matrix should be saved
     * @param taxa           the list of taxa, including names
     * @param distanceMatrix the pre-computed distance matrix. Order and length of distances HAS to match {@code taxa}
     * @param lowerTriangle  whether to only write the lower triangle of the PHYLIP matrix
     * @param method         which phylogenetic method to use
     * @param rootNJ         when the tree is built with NJ: whether to root the tree
     *
     * @return the phylogenetic tree on the taxa in Newick-format and as ASCII
     */
    public static ComputedTree computePhylogenyFromMatrix(String saveLocation, ArrayList<String> taxa,
                                                          double[][] distanceMatrix, boolean lowerTriangle,
                                                          Method method, boolean rootNJ) {
        // check first, so the matrix computation never sees empty or trivial input
        Optional<ComputedTree> trivial = handleTrivialCases(taxa);
        if (trivial.isPresent()) return trivial.get();
        if (taxa.size() != distanceMatrix.length) throw new IllegalArgumentException("Internal error: Phylogeny: taxa list and distance matrix have to be equal size");

        DistanceMatrix.writePHYLIP(saveLocation, distanceMatrix, taxa, lowerTriangle);

        return switch (method) {
            case NJ -> {
                System.out.println("Building the " + (rootNJ ? "rooted" : "unrooted") + " phylogenetic tree with NJ...");
                yield buildSingleTree(new NJ(rootNJ), distanceMatrix, taxa);
            }
            case UPGMA -> {
                System.out.println("Building the rooted phylogenetic tree with UPGMA...");
                yield buildSingleTree(new UPGMA(), distanceMatrix, taxa);
            }
            case SLC -> {
                System.out.println("Clustering the taxa with single-linkage at a " + SLC_THRESHOLD + " distance threshold...");
                yield buildClusters(distanceMatrix, taxa);
            }
        };
    }

    /** Single place for the empty / single-taxon guards. */
    private static Optional<ComputedTree> handleTrivialCases(ArrayList<String> taxa) {
        if (taxa.isEmpty()) throw new IllegalArgumentException("Internal error: Phylogeny: There has to be at least one taxon present");
        if (taxa.size() == 1) {
            return Optional.of(new ComputedTree(taxa.getFirst() + ";", taxa.getFirst()));
        }
        return Optional.empty();
    }

    /** NJ and UPGMA: build one tree, write its Newick, draw it. */
    private static ComputedTree buildSingleTree(AgglomerativeTree tree, double[][] distanceMatrix, ArrayList<String> taxa) {
        Node root = tree.buildTree(distanceMatrix, taxa);
        String newick = AgglomerativeTree.writeNewick(root);
        String ascii = TreeDrawer.draw(root);
        return new ComputedTree(newick, ascii);
    }

    /** SLC: one Newick line and one drawing per cluster. */
    private static ComputedTree buildClusters(double[][] distanceMatrix, ArrayList<String> taxa) {
        SLC slc = new SLC(SLC_THRESHOLD);
        Node root = slc.buildTree(distanceMatrix, taxa);
        List<SLCNode> clusters = slc.getClusters((SLCNode) root);

        StringJoiner newick = new StringJoiner("\n");
        StringBuilder asciiTrees = new StringBuilder();
        for (SLCNode cluster : clusters) {
            newick.add(AgglomerativeTree.writeNewick(cluster));
            asciiTrees.append(TreeDrawer.draw(cluster));
        }
        return new ComputedTree(newick.toString(), asciiTrees.toString());
    }
}
