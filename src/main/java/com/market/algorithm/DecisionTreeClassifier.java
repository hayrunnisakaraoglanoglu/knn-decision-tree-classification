package com.market.algorithm;

import com.market.classifier.BaseAlgorithm;
import com.market.model.UserRecord;
import com.market.util.Constants;

import java.util.*;

public class DecisionTreeClassifier extends BaseAlgorithm {

    private TreeNode root;
    private int maxDepth;
    private int minSamplesSplit;

    public DecisionTreeClassifier() {
        this.maxDepth       = Constants.MAX_DEPTH;
        this.minSamplesSplit = Constants.MIN_SAMPLES_SPLIT;
    }

    public DecisionTreeClassifier(int maxDepth, int minSamplesSplit) {
        this.maxDepth        = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
    }

    @Override
    public void train(List<UserRecord> trainingData) {
        this.trainingData = trainingData;
        root = buildTree(trainingData, 0);
        System.out.println("Karar Agaci egitim tamamlandi.");
    }

    @Override
    public String predict(UserRecord user) {
        return traverse(root, user);
    }

    // Ağacı recursive olarak inşa eder
    private TreeNode buildTree(List<UserRecord> data, int depth) {

        // Durdurma koşulları
        if (data.isEmpty()) return new TreeNode("Unknown");
        if (depth >= maxDepth || data.size() < minSamplesSplit || isPure(data)) {
            return new TreeNode(majorityClass(data));
        }

        // En iyi bölünmeyi bul
        int bestFeature      = -1;
        double bestThreshold = 0;
        double bestGini      = Double.MAX_VALUE;

        int featureCount = 3; // genderEncoded, lineNetNormalized, brandCodeNormalized

        for (int f = 0; f < featureCount; f++) {
            List<Double> values = getFeatureValues(data, f);
            Collections.sort(values);

            for (int i = 0; i < values.size() - 1; i++) {
                double threshold = (values.get(i) + values.get(i + 1)) / 2.0;
                double gini      = weightedGini(data, f, threshold);

                if (gini < bestGini) {
                    bestGini      = gini;
                    bestFeature   = f;
                    bestThreshold = threshold;
                }
            }
        }

        if (bestFeature == -1) return new TreeNode(majorityClass(data));

        // Veriyi böl
        List<UserRecord> leftData  = new ArrayList<>();
        List<UserRecord> rightData = new ArrayList<>();

        for (UserRecord r : data) {
            if (getFeature(r, bestFeature) <= bestThreshold) {
                leftData.add(r);
            } else {
                rightData.add(r);
            }
        }

        if (leftData.isEmpty() || rightData.isEmpty()) {
            return new TreeNode(majorityClass(data));
        }

        TreeNode leftChild  = buildTree(leftData,  depth + 1);
        TreeNode rightChild = buildTree(rightData, depth + 1);

        return new TreeNode(bestFeature, bestThreshold, leftChild, rightChild);
    }

    // Ağaçta tahmin için dolaşır
    private String traverse(TreeNode node, UserRecord user) {
        if (node.isLeaf()) return node.getLabel();

        double value = getFeature(user, node.getFeatureIndex());

        if (value <= node.getThreshold()) {
            return traverse(node.getLeft(), user);
        } else {
            return traverse(node.getRight(), user);
        }
    }

    // Gini impurity hesaplar
    private double gini(List<UserRecord> data) {
        if (data.isEmpty()) return 0;

        Map<String, Integer> counts = new HashMap<>();
        for (UserRecord r : data) {
            counts.put(r.getCategory(),
                       counts.getOrDefault(r.getCategory(), 0) + 1);
        }

        double impurity = 1.0;
        for (int count : counts.values()) {
            double prob = (double) count / data.size();
            impurity -= prob * prob;
        }
        return impurity;
    }

    // Ağırlıklı Gini hesaplar
    private double weightedGini(List<UserRecord> data, int feature, double threshold) {
        List<UserRecord> left  = new ArrayList<>();
        List<UserRecord> right = new ArrayList<>();

        for (UserRecord r : data) {
            if (getFeature(r, feature) <= threshold) {
                left.add(r);
            } else {
                right.add(r);
            }
        }

        double total = data.size();
        return (left.size()  / total) * gini(left) +
               (right.size() / total) * gini(right);
    }

    // Tüm kayıtlar aynı kategorideyse true
    private boolean isPure(List<UserRecord> data) {
        String first = data.get(0).getCategory();
        for (UserRecord r : data) {
            if (!r.getCategory().equals(first)) return false;
        }
        return true;
    }

    // En çok tekrar eden kategoriyi döndürür
    private String majorityClass(List<UserRecord> data) {
        Map<String, Integer> counts = new HashMap<>();
        for (UserRecord r : data) {
            counts.put(r.getCategory(),
                       counts.getOrDefault(r.getCategory(), 0) + 1);
        }
        return Collections.max(counts.entrySet(),
                Map.Entry.comparingByValue()).getKey();
    }

    // Feature index'e göre değer döndürür
    // 0 → genderEncoded
    // 1 → lineNetNormalized
    // 2 → brandCodeNormalized
    private double getFeature(UserRecord r, int index) {
        return switch (index) {
            case 0  -> r.getGenderEncoded();
            case 1  -> r.getLineNetNormalized();
            case 2  -> r.getBrandCodeNormalized();
            default -> 0;
        };
    }

    private List<Double> getFeatureValues(List<UserRecord> data, int feature) {
        List<Double> values = new ArrayList<>();
        for (UserRecord r : data) {
            values.add(getFeature(r, feature));
        }
        return values;
    }
}