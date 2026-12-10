package com.mycompany.electre1;

public class ElectreAlgo {
    String[] actions;
    String[] criteria;
    boolean[] isMax;
    double[] weights;
    double[][] matrix;
    double muC;
    double muD;

    double[] normWeights;
    double[][] normMatrix;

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

    public void solve() {
        String[] actions = this.actions;
        String[] criteria = this.criteria;
        boolean[] isMax = this.isMax;
        double muC = this.muC;
        double muD = this.muD;
        double[] weights = this.weights;
        double[][] matrix = this.matrix;

        // normalise the weights
        double sum = 0.0;
        for (int i=0; i<weights.length; i++){
            sum += weights[i];
        }
        if (sum > 0) {
            double[] normWeights = new double[weights.length];
            for (int i=0; i<weights.length; i++){
                normWeights[i] = weights[i] / sum;
            }
            this.normWeights = normWeights;
        }else {
            System.out.println("invalid weights");
        }
    }
}
