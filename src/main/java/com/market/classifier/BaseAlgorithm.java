package com.market.classifier;

import com.market.model.UserRecord;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class BaseAlgorithm implements IClassifier {

    protected List<UserRecord> trainingData;
    protected List<UserRecord> testData;

    // Veriyi %80 train, %20 test olarak böler
    public void splitData(List<UserRecord> allData) {
        List<UserRecord> shuffled = new ArrayList<>(allData);
        Collections.shuffle(shuffled);

        int trainSize = (int) (shuffled.size() * 0.80);

        trainingData = new ArrayList<>(shuffled.subList(0, trainSize));
        testData     = new ArrayList<>(shuffled.subList(trainSize, shuffled.size()));
    }

    // Doğruluk hesaplar: doğru tahmin / toplam test sayısı
    public double calculateAccuracy(List<String> predicted, List<String> actual) {
        if (predicted.size() != actual.size()) return 0.0;

        int correct = 0;
        for (int i = 0; i < actual.size(); i++) {
            if (predicted.get(i).equals(actual.get(i))) {
                correct++;
            }
        }
        return (double) correct / actual.size() * 100.0;
    }

    public List<UserRecord> getTrainingData() { return trainingData; }
    public List<UserRecord> getTestData()     { return testData; }
}