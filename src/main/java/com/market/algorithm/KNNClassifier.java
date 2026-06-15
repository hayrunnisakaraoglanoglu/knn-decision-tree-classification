package com.market.algorithm;

import com.market.classifier.BaseAlgorithm;
import com.market.model.UserRecord;
import com.market.util.Constants;

import java.util.*;

public class KNNClassifier extends BaseAlgorithm {

    private int k;

    public KNNClassifier() {
        this.k = Constants.K_VALUE;
    }

    public KNNClassifier(int k) {
        this.k = k;
    }

    @Override
    public void train(List<UserRecord> trainingData) {
        this.trainingData = trainingData;
        System.out.println("KNN egitim tamamlandi. Kayit sayisi: " + trainingData.size());
    }

    @Override
    public String predict(UserRecord user) {
        // Her eğitim verisine olan mesafeyi hesapla
        PriorityQueue<double[]> pq = new PriorityQueue<>(
            (a, b) -> Double.compare(a[0], b[0])
        );

        for (int i = 0; i < trainingData.size(); i++) {
            double dist = euclideanDistance(user, trainingData.get(i));
            pq.offer(new double[]{dist, i});
        }

        // En yakın K komşuyu al
        Map<String, Integer> votes = new HashMap<>();
        for (int i = 0; i < k && !pq.isEmpty(); i++) {
            int idx = (int) pq.poll()[1];
            String category = trainingData.get(idx).getCategory();
            votes.put(category, votes.getOrDefault(category, 0) + 1);
        }

        // En çok oy alan kategoriyi döndür
        return Collections.max(votes.entrySet(),
                Map.Entry.comparingByValue()).getKey();
    }

    // Öklid mesafesi hesaplar
    private double euclideanDistance(UserRecord a, UserRecord b) {
        double diffGender    = a.getGenderEncoded()       - b.getGenderEncoded();
        double diffLineNet   = a.getLineNetNormalized()   - b.getLineNetNormalized();
        double diffBrandCode = a.getBrandCodeNormalized() - b.getBrandCodeNormalized();

        return Math.sqrt(diffGender    * diffGender +
                         diffLineNet   * diffLineNet +
                         diffBrandCode * diffBrandCode);
    }

    public int getK() { return k; }
}