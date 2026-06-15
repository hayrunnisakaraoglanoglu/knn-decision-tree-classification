package com.market.evaluation;

import com.market.classifier.IClassifier;
import com.market.model.UserRecord;

import java.util.List;

public class Evaluator {

    public EvaluationResult evaluate(IClassifier classifier,
                                      String algorithmName,
                                      List<UserRecord> testData) {

        long start = System.currentTimeMillis();

        int correct = 0;
        for (UserRecord r : testData) {
            if (classifier.predict(r).equals(r.getCategory())) correct++;
        }

        long duration = System.currentTimeMillis() - start;
        double accuracy = (double) correct / testData.size() * 100.0;

        return new EvaluationResult(algorithmName, accuracy, duration,
                                    testData.size(), correct);
    }

    public void compare(EvaluationResult knn, EvaluationResult dt) {
        System.out.println("\n========== KARSILASTIRMA ==========");
        System.out.println(knn);
        System.out.println();
        System.out.println(dt);
        System.out.println("===================================");

        if (knn.getAccuracy() > dt.getAccuracy()) {
            System.out.println("Daha yuksek dogruluk: " + knn.getAlgorithmName());
        } else {
            System.out.println("Daha yuksek dogruluk: " + dt.getAlgorithmName());
        }

        if (knn.getExecutionTimeMs() < dt.getExecutionTimeMs()) {
            System.out.println("Daha hizli algoritma: " + knn.getAlgorithmName());
        } else {
            System.out.println("Daha hizli algoritma: " + dt.getAlgorithmName());
        }
    }
}