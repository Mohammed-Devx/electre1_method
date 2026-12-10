package com.mycompany.electre1;

public class ElectreAlgo {
    String[] actions;
    String[] criteria;
    boolean[] isMax;
    double[] weights;
    double[][] matrix;
    double muC;
    double muD;

    double[][] concordance;
    double[][] discordance;
    boolean[][] outranks;
    int[] kernel;

    public ElectreAlgo(String[] actions, String[] criteria, boolean[] isMax, double[] weights, double[][] matrix, double muC, double muD) {
        this.actions = actions;
        this.criteria = criteria;
        this.isMax = isMax;
        this.weights = weights;
        this.matrix = matrix;
        this.muC = muC;
        this.muD = muD;
    }
}
