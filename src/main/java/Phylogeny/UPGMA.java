package Phylogeny;

import java.util.ArrayList;
import java.util.List;

/** Implementation of the Unweighted Pair Group method with Arithmetic mean
 * @author Elias Riedling
 */
public class UPGMA extends Tree {
    // can be implemented in O(n²) time?
    // Gronau I, Moran S (2007) Optimal implementations of UPGMA and other common clustering algorithms
    public static class UPGMANode extends Node {

        private final double height;
        private final int size;

        /** Leaf constructor. */
        public UPGMANode(String label) {
            super(label);
            this.height = 0.0;
            this.size = 1;
        }

        /** Merge constructor: joins two clusters at the given distance. */
        public UPGMANode(UPGMANode a, UPGMANode b, double distance) {
            super(null);
            this.height = distance / 2.0;
            this.size = a.size + b.size;
            connect(this, a, this.height - a.height);
            connect(this, b, this.height - b.height);
        }

        public double getHeight() { return height; }
        public int getSize() { return size; }
    }

    public UPGMA() {
        super();
    }

    @Override
    public Node buildTree(double[][] matrix, ArrayList<String> taxa) {
        // Active clusters, same order as the rows/columns of the working matrix
        List<UPGMANode> clusters = new ArrayList<>();
        for (String taxon : taxa) {
            clusters.add(new UPGMANode(taxon));
        }

        double[][] workingMatrix = matrix;

        while (clusters.size() > 1) {
            // 1. Find the pair (i, j), i < j, with the minimum distance
            int minI = -1, minJ = -1;
            double minDist = Double.MAX_VALUE;
            for (int i = 0; i < workingMatrix.length; i++) {
                for (int j = i+1; j < workingMatrix[i].length; j++) {//scan only the upper triangle
                    if (workingMatrix[i][j] < minDist) {
                        minDist = workingMatrix[i][j];
                        minI = i;
                        minJ = j;
                    }
                }
            }

            // 2. Create the parent node
            UPGMANode a = clusters.get(minI);
            UPGMANode b = clusters.get(minJ);
            UPGMANode merged = new UPGMANode(a, b, minDist);

            // 3. Compute the distances from the new cluster to all remaining clusters k:
            //    d(new,k) = (size_a * d(i,k) + size_b * d(j,k)) / (size_a + size_b)
            double[] mergedDistances = new double[workingMatrix.length-2];
            for (int i = 0, counter = 0; i < workingMatrix.length; i++) {
                if (i == minI || i == minJ) continue;
                mergedDistances[counter] = (a.getSize()*workingMatrix[minI][i] + b.getSize()*workingMatrix[minJ][i])/(a.getSize() + b.getSize());
                counter++;
            }

            // 4. Update the working matrix and the cluster list
            //    (remove i and j, append merged and its new row/column at the end)
            workingMatrix = reduceMatrix(workingMatrix, minI, minJ, mergedDistances);
            clusters.remove(minJ);
            clusters.remove(minI);
            clusters.add(merged);
        }

        return clusters.getFirst();
    }

    private static double[][] reduceMatrix(double[][] originalMatrix, int indexToRemove1, int indexToRemove2, double[] appendage) {
        int dims = originalMatrix.length;

        // Create new matrix with reduced dimensions
        double[][] result = new double[dims - 1][dims - 1];
        int lastResultIndex = result.length-1;

        //copy the elements from the old matrix, skipping rows and columns which should be removed
        for (int i = 0, row = 0; i < dims; i++) {
            if (i == indexToRemove1 || i == indexToRemove2) continue;
            for (int j = 0, col = 0; j < dims; j++) {
                if (j == indexToRemove1 || j == indexToRemove2) continue;
                result[row][col] = originalMatrix[i][j];
                col++;
            }
            result[row][lastResultIndex] = appendage[row];
            row++;
        }
        System.arraycopy(appendage, 0, result[lastResultIndex], 0, appendage.length);

        return result;
    }
}
