package Phylogeny;

import java.util.ArrayList;

/** Builds an all-vs-all distance matrix with the mash distances in PHYLIP-format
 * and builds a phylogenetic tree with UPGMA or NJ
 * <p>
 * Entrypoint for Phylogeny-related work.
 * @author Elias Riedling
 */
public class PhylogenyLauncher {
    /** Does the whole computation and uses the helper classes in this package
     *
     * @param saveLocation  the location where the PHYLIP matrix should be saved
     * @param taxa          the list of taxa, including names and sequences for the distance computation
     * @param lowerTriangle whether to only write the lower triangle of the PHYLIP matrix
     * @param method        which phylogenetic method to use: UPGMA, NJ, SLC
     * @param rootNJ        only relevant if tree is built with NJ: whether to root the tree
     *
     * @return the phylogenetic tree on the taxa in Newick-format
     */
    public static String computePhylogeny(String saveLocation, ArrayList<String> taxa, boolean lowerTriangle, String method, boolean rootNJ) {
        if (taxa.isEmpty()) throw new IllegalArgumentException("There has to be at least one taxon present");
        if (taxa.size() == 1) {
            return taxa.getFirst() + ";"; // TODO give back the name of the single taxon
        }

        double[][] distanceMatrix = DistanceMatrix.calculateDistanceMatrix(taxa);

        DistanceMatrix.writePHYLIP(saveLocation, distanceMatrix, taxa, lowerTriangle);

        AgglomerativeTree phylogeneticTree;
        Node root;
        StringBuilder newick = new StringBuilder();

        switch (method) {
            case "NJ":
                System.out.println("Building the " + (rootNJ ? "rooted" : "unrooted") + " phylogenetic tree with NJ...");
                phylogeneticTree = new NJ(rootNJ);
                root = phylogeneticTree.buildTree(distanceMatrix, taxa);
                newick = new StringBuilder(AgglomerativeTree.writeNewick(root));
                break;
            case "UPGMA":
                System.out.println("Building the rooted phylogenetic tree with UPGMA...");
                phylogeneticTree = new UPGMA();
                root = phylogeneticTree.buildTree(distanceMatrix, taxa);
                newick = new StringBuilder(AgglomerativeTree.writeNewick(root));
                break;
            case "SLC":
                System.out.println("Clustering the taxa with SLC with 0.05 distance threshold...");
                SLC phylogeneticClusters = new SLC(0.05);
                root = phylogeneticClusters.buildTree(distanceMatrix, taxa);
                ArrayList<SLC.SLCNode> clusters = phylogeneticClusters.getClusters((SLC.SLCNode) root);
                for (Node cluster : clusters) {
                    newick.append(AgglomerativeTree.writeNewick(cluster)).append("\n");
                }
                newick.setLength(newick.length()-1); // remove last newline
                break;
        }

        return newick.toString();
    }
}
