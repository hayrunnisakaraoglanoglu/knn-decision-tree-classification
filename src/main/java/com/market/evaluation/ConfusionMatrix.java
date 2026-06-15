package com.market.evaluation;

import com.market.classifier.IClassifier;
import com.market.model.UserRecord;

import java.util.*;

public class ConfusionMatrix {

    private Map<String, Map<String, Integer>> matrix;
    private List<String> categories;

    public ConfusionMatrix(IClassifier classifier, List<UserRecord> testData) {
        this.matrix     = new LinkedHashMap<>();
        this.categories = new ArrayList<>();

        for (UserRecord r : testData) {
            String actual    = r.getCategory();
            String predicted = classifier.predict(r);

            if (!categories.contains(actual)) categories.add(actual);

            matrix.putIfAbsent(actual, new LinkedHashMap<>());
            matrix.get(actual).merge(predicted, 1, Integer::sum);
        }
    }

    // Belirli hücreyi döndürür
    public int get(String actual, String predicted) {
        return matrix.getOrDefault(actual, Map.of())
                     .getOrDefault(predicted, 0);
    }

    // Bir kategorideki toplam gerçek sayı
    public int getRowTotal(String category) {
        return matrix.getOrDefault(category, Map.of())
                     .values().stream().mapToInt(Integer::intValue).sum();
    }

    // Bir kategorideki doğru tahmin sayısı (diagonal)
    public int getCorrect(String category) {
        return get(category, category);
    }

    // Bir kategorinin doğruluk oranı
    public double getCategoryAccuracy(String category) {
        int total = getRowTotal(category);
        return total == 0 ? 0.0 : (double) getCorrect(category) / total * 100.0;
    }

    public Map<String, Map<String, Integer>> getMatrix()  { return matrix; }
    public List<String> getCategories()                    { return categories; }

    // Terminale yazdırır
    public void print() {
        System.out.println("\n--- Confusion Matrix ---");
        System.out.printf("%-20s", "Gercek \\ Tahmin");
        for (String cat : categories) System.out.printf("%-20s", cat);
        System.out.println();

        for (String actual : categories) {
            System.out.printf("%-20s", actual);
            for (String predicted : categories) {
                System.out.printf("%-20d", get(actual, predicted));
            }
            System.out.println();
        }
    }
}