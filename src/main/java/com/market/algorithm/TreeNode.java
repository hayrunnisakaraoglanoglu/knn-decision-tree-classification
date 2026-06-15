package com.market.algorithm;

public class TreeNode {

    // Yaprak düğüm için
    private String label;

    // İç düğüm için
    private int featureIndex;
    private double threshold;
    private TreeNode left;
    private TreeNode right;
    private boolean isLeaf;

    // Yaprak düğüm oluşturucu
    public TreeNode(String label) {
        this.label  = label;
        this.isLeaf = true;
    }

    // İç düğüm oluşturucu
    public TreeNode(int featureIndex, double threshold,
                    TreeNode left, TreeNode right) {
        this.featureIndex = featureIndex;
        this.threshold    = threshold;
        this.left         = left;
        this.right        = right;
        this.isLeaf       = false;
    }

    public boolean isLeaf()        { return isLeaf; }
    public String getLabel()       { return label; }
    public int getFeatureIndex()   { return featureIndex; }
    public double getThreshold()   { return threshold; }
    public TreeNode getLeft()      { return left; }
    public TreeNode getRight()     { return right; }
}