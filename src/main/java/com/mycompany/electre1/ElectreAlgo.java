package com.mycompany.electre1;

public class ElectreAlgo {
    String[] actions;
    String[] criteria;
    boolean[] isMax;
    double[] weights;
    double[][] matrix;
    double uC;
    double uD;

    double[] normWeights;
    double[][] normMatrix;

    double[][] concordance;
    double[][] discordance;
    boolean[][] surclassement;
    int[] kernel;

    public ElectreAlgo(String[] actions, String[] criteria, boolean[] isMax, double[] weights, double[][] matrix, double uC, double uD) {
        this.actions = actions;
        this.criteria = criteria;
        this.isMax = isMax;
        this.weights = weights;
        this.matrix = matrix;
        this.uC = uC;
        this.uD = uD;
    }

    public void solve() {
        String[] actions = this.actions;
        String[] criteria = this.criteria;
        boolean[] isMax = this.isMax;
        double uC = this.uC;
        double uD = this.uD;
        double[] weights = this.weights;
        double[][] matrix = this.matrix;

        // normalise the weights
        double sum = 0.0;
        for (int i=0; i<weights.length; i++){
            sum += weights[i];
        }
        if (sum > 0){
            double[] normWeights = new double[weights.length];
            for (int i=0; i<weights.length; i++){
                normWeights[i] = weights[i] / sum;
            }
            this.normWeights = normWeights;
        }else {
            System.out.println("invalid weights");
        }

        // normalise the matrix
        double[][] normMatrix = new double[actions.length][criteria.length];
        for (int i=0; i<actions.length; i++){
            for (int j=0; j<criteria.length; j++){
                double min = matrix[0][j];
                double max = matrix[0][j];
                for (int k=0; k<actions.length; k++){
                    if (matrix[k][j] > max){
                        max = matrix[k][j];
                    }
                    if (matrix[k][j] < min){
                        min = matrix[k][j];
                    }
                }
                if (min == max) {
                    normMatrix[i][j] = 0.0;
                }else {
                    if (isMax[j]){
                        normMatrix[i][j] = ((matrix[i][j] - min) / (max - min));
                    }else {
                        normMatrix[i][j] = ((max - matrix[i][j]) / (max - min));
                    }
                }
            }
        }
        this.normMatrix = normMatrix;

        //concordance matrix
        double[][] concordance = new double[actions.length][actions.length];
        for (int i=0; i<actions.length; i++){
            for (int j=0; j<actions.length; j++){
                if (i != j) {
                    sum = 0.0;
                    for (int k=0; k<criteria.length; k++){
                        if (normMatrix[i][k] >= normMatrix[j][k]){
                            sum += normWeights[k];
                        }
                    }
                    concordance[i][j] = sum;
                }
            }
        }
        this.concordance = concordance;

        
        //calculate delta
        double delta = 0.0;
        for (int i=0; i<criteria.length; i++){
            double min = normMatrix[0][i];
            double max = normMatrix[0][i];
            double diff = 0.0;
            for (int j=0; j<actions.length; j++){
                if (normMatrix[j][i] > max){
                    max = normMatrix[j][i];
                }
                if (normMatrix[j][i] < min){
                    min = normMatrix[j][i];
                }
            }
            diff = max - min;
            if (diff > delta){
                delta = diff;
            }
        }

        //discordance matrix
        double maxDiff = 0.0;
        double[][] discordance = new double[actions.length][actions.length];
        if (delta > 0){
            for (int i=0; i<actions.length; i++){
                for(int j=0; j<actions.length; j++){
                    if (i != j){
                        maxDiff = 0.0;
                        for (int k=0; k<criteria.length; k++){
                            double diff = 0.0;
                            if (normMatrix[j][k] > normMatrix[i][k]){
                                diff = normMatrix[j][k] - normMatrix[i][k];
                            }
                            if (diff > maxDiff){
                                maxDiff = diff;
                            }
                        }
                        discordance[i][j] = maxDiff / delta;
                    }
                }
            }
        }
        this.discordance = discordance;

        //surclassement(outranks)
        boolean[][] surclassement = new boolean[actions.length][actions.length];
        for (int i=0; i<actions.length; i++){
            for (int j=0; j<actions.length; j++){
                if (i == j){
                    surclassement[i][j] = false;
                }else {
                    if (concordance[i][j] >= uC && discordance[i][j] <= uD){
                        surclassement[i][j] = true;
                    }else {
                        surclassement[i][j] = false;
                    }
                }
            }
        }
        this.surclassement = surclassement;

        // the kernel
        boolean[] inKernel = new boolean[actions.length];
        boolean[] eliminated = new boolean[actions.length];
        boolean hasRemaining = true;
        while (hasRemaining) {
            for (int i = 0; i < actions.length; i++) {
                if (eliminated[i] == false) {
                    boolean beaten = false;
                    for (int j = 0; j < actions.length; j++) {
                        if (eliminated[j] == false && surclassement[j][i] == true) {
                            beaten = true;
                            break;
                        }
                    }
                    if (beaten == false) {
                        inKernel[i] = true;
                        eliminated[i] = true;
                    }
                }
            }
            for (int i = 0; i < actions.length; i++) {
                if (inKernel[i] == false) {
                    continue;
                }
                for (int j = 0; j < actions.length; j++) {
                    if (surclassement[i][j] == true && eliminated[j] == false) {
                        eliminated[j] = true;
                    }
                }
            }
            hasRemaining = false;
            for (int i = 0; i < actions.length; i++) {
                if (eliminated[i] == false) {
                    hasRemaining = true;
                    break;
                }
            }
        }

        int count = 0;
        for (int i = 0; i < actions.length; i++) {
            if (inKernel[i] == true) {
                count++;
            }
        }

        int[] kernel = new int[count];
        int idx = 0;
        for (int i = 0; i < actions.length; i++) {
            if (inKernel[i] == true) {
                kernel[idx] = i;
                idx++;
            }
        }
        this.kernel = kernel;
    }
}
