package Phylogeny;

import java.util.ArrayList;

/** Builds an all-vs-all distance matrix with the mash distances in PHYLIP-format
 * and builds a phylogenetic tree with UPGMA or NJ
 * <p>
 * Entrypoint for Phylogeny-related work.
 * @author Elias Riedling
 */
public class Phylogeny {
    /** Does the whole computation and uses the helper classes in this package
     *
     * @param saveLocation  the location where the PHYLIP matrix should be saved
     * @param taxa          the list of taxa, including names and sequences for the distance computation
     * @param lowerTriangle whether to only write the lower triangle of the PHYLIP matrix
     * @param useNJ         whether to use neighbor-joining or UPGMA for the phylogenetic tree
     *
     * @return the phylogenetic tree on the taxa in Newick-format
     */
    public static String computePhylogeny(String saveLocation, ArrayList<String> taxa, boolean lowerTriangle, boolean useNJ) {
        if (taxa.isEmpty()) throw new IllegalArgumentException("There has to be at least one taxon present");

        double[][] distanceMatrix = DistanceMatrix.calculateDistanceMatrix(taxa);

        DistanceMatrix.writePHYLIP(saveLocation, distanceMatrix, taxa, lowerTriangle);

        if (taxa.size() == 1) {
            return taxa.getFirst(); // TODO give back the name of the single taxon
        }
        Tree phylogeneticTree;
        if (useNJ) {
            phylogeneticTree = new NeighborJoining();
        } else {
            phylogeneticTree = new UPGMA();
        }
        phylogeneticTree.buildTree(distanceMatrix, taxa);
        String newick = Tree.writeNewick(phylogeneticTree.getRoot());

        return newick;
    }
}
