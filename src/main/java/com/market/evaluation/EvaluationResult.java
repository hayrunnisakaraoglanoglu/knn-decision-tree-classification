package com.market.evaluation;

public class EvaluationResult {

    private String algorithmName;
    private double accuracy;
    private long executionTimeMs;
    private int totalTest;
    private int correctPredictions;

    public EvaluationResult(String algorithmName, double accuracy,
                             long executionTimeMs, int totalTest, int correctPredictions) {
        this.algorithmName     = algorithmName;
        this.accuracy          = accuracy;
        this.executionTimeMs   = executionTimeMs;
        this.totalTest         = totalTest;
        this.correctPredictions = correctPredictions;
    }

    public String getAlgorithmName()    { return algorithmName; }
    public double getAccuracy()         { return accuracy; }
    public long getExecutionTimeMs()    { return executionTimeMs; }
    public int getTotalTest()           { return totalTest; }
    public int getCorrectPredictions()  { return correctPredictions; }

    @Override
    public String toString() {
        return "=== " + algorithmName + " ===\n" +
               "Dogruluk   : %" + String.format("%.2f", accuracy) + "\n" +
               "Sure       : " + executionTimeMs + " ms\n" +
               "Dogru / Top: " + correctPredictions + " / " + totalTest;
    }
}