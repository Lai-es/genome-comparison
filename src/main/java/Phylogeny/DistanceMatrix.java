package Phylogeny;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.text.DecimalFormat;

public class DistanceMatrix {

    /** Writes a distance matrix in PHYLIP-format
     * @param location the file location where the PHYLIP matrix should be saved
     * @param matrix the calculated distance matrix
     * @param taxa parsed taxa, important for the names
     * @param lowerTriangle if the PHYLIP-matrix should only use a lower triangle
     */
    public static void writePHYLIP(String location, double[][] matrix, ArrayList<String> taxa, boolean lowerTriangle) {
        if (matrix.length != taxa.size()) throw new IllegalArgumentException("Tried supplying a distance matrix and taxa-list of unequal length");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(location))) {
            writer.write(String.valueOf(matrix.length)); //first line: number taxa, nothing else
            for (int i = 0; i < taxa.size(); i++) {
                StringBuilder line = new StringBuilder();
                String name = String.format("%-10s", taxa.get(i)).substring(0, 10); //truncate to the first ten characters and pad to the right
                line.append(name);
                //write distances to other taxa (same row in matrix)
                for (int j = 0; j < (lowerTriangle ? i : matrix[i].length); j++) { //ternary to check how many columns should be written
                    line.append(" ").append(roundTo5SignificantDigits(matrix[i][j]));
                }
                writer.newLine();
                writer.write(line.toString());
            }
        } catch (IOException e) {
            //maybe implement a catch so a half-writted file is not left behind later...
            e.printStackTrace();
        }
    }

    public static double[][] calculateDistanceMatrix(ArrayList<String> taxa) {
        int numberTaxa = taxa.size();
        double[][] matrix = new double[numberTaxa][numberTaxa];

        return matrix;
    }

    public static String roundTo5SignificantDigits(double number) {
        DecimalFormat df = new DecimalFormat("#.####");
        return df.format(number);
    }
}
