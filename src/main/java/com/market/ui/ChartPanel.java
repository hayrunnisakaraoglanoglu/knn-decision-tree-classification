package com.market.ui;

import com.market.evaluation.ConfusionMatrix;
import com.market.evaluation.EvaluationResult;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ChartPanel extends JPanel {

    private EvaluationResult result;
    private List<String>     categories;
    private Map<String, Map<String, Integer>> matrix;
    private String chartType = "bar";

    private static final Color[] PALETTE = {
        new Color(70,130,180), new Color(60,179,113),
        new Color(255,165,0),  new Color(220,80,80),
        new Color(147,112,219),new Color(64,224,208),
        new Color(255,105,180),new Color(154,205,50),
        new Color(255,140,0),  new Color(100,149,237)
    };

    public ChartPanel() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        add(buildButtonRow(), BorderLayout.NORTH);
    }

    private JPanel buildButtonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        row.setBackground(new Color(245, 245, 250));
        addChartButton(row, "Kategori Dagilimi", "bar");
        addChartButton(row, "Dogruluk Ozeti",    "acc");
        addChartButton(row, "Diagonal Isabet",   "diag");
        return row;
    }

    private void addChartButton(JPanel row, String label, String type) {
        JButton btn = new JButton(label);
        btn.addActionListener(e -> { chartType = type; repaint(); });
        row.add(btn);
    }

    public void setData(EvaluationResult result, ConfusionMatrix confMatrix) {
        this.result     = result;
        this.categories = confMatrix.getCategories();
        this.matrix     = confMatrix.getMatrix();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (result == null) {
            drawPlaceholder(g);
            return;
        }
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        switch (chartType) {
            case "bar"  -> drawBarChart(g2);
            case "acc"  -> drawAccuracyPanel(g2);
            case "diag" -> drawDiagonalChart(g2);
        }
    }

    // ── Ortak yardımcılar ──────────────────────────────────
    private void drawPlaceholder(Graphics g) {
        g.setColor(Color.GRAY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString("Grafik icin once 'Egit ve Test Et' butonuna basin.",
                20, getHeight() / 2);
    }

    private void drawAxes(Graphics2D g, int mL, int mT, int cW, int cH) {
        g.setColor(Color.DARK_GRAY);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(mL, mT, mL, mT + cH);
        g.drawLine(mL, mT + cH, mL + cW, mT + cH);
    }

    private void drawTitle(Graphics2D g, String title, int x, int y) {
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(new Color(40, 40, 80));
        g.drawString(title, x, y);
    }

    private void drawGridLines(Graphics2D g, int mL, int mT,
                                int cW, int cH, int maxVal) {
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int tick = 0; tick <= 4; tick++) {
            int val = maxVal * tick / 4;
            int y   = mT + cH - (int) ((double) val / maxVal * cH);
            g.setColor(Color.GRAY);
            g.drawString(String.valueOf(val), mL - 36, y + 4);
            g.setColor(new Color(220, 220, 220));
            g.drawLine(mL, y, mL + cW, y);
        }
    }

    // ── Bar Chart ──────────────────────────────────────────
    private void drawBarChart(Graphics2D g) {
        int mL = 60, mT = 40, mB = 80;
        int cW = getWidth() - mL - 20;
        int cH = getHeight() - 60 - mT - mB;

        drawTitle(g, "Kategori Bazli Dogru Tahmin Sayilari", mL, mT - 10);
        drawAxes(g, mL, mT, cW, cH);

        int n      = categories.size();
        int barW   = Math.max(10, (cW / n) - 8);
        int[] correct = new int[n];
        int maxVal = 1;

        for (int i = 0; i < n; i++) {
            correct[i] = matrix.getOrDefault(categories.get(i), Map.of())
                               .getOrDefault(categories.get(i), 0);
            if (correct[i] > maxVal) maxVal = correct[i];
        }

        drawGridLines(g, mL, mT, cW, cH, maxVal);

        for (int i = 0; i < n; i++) {
            int x = mL + i * (cW / n) + 4;
            int h = (int) ((double) correct[i] / maxVal * cH);
            int y = mT + cH - h;

            g.setColor(PALETTE[i % PALETTE.length]);
            g.fillRoundRect(x, y, barW, h, 6, 6);
            g.setColor(PALETTE[i % PALETTE.length].darker());
            g.drawRoundRect(x, y, barW, h, 6, 6);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.drawString(String.valueOf(correct[i]), x + barW / 2 - 8, y - 4);

            Graphics2D gr = (Graphics2D) g.create();
            gr.setFont(new Font("SansSerif", Font.PLAIN, 10));
            gr.setColor(Color.DARK_GRAY);
            gr.translate(x + barW / 2, mT + cH + 10);
            gr.rotate(Math.toRadians(40));
            gr.drawString(categories.get(i), 0, 0);
            gr.dispose();
        }
    }

    // ── Doğruluk Özeti ─────────────────────────────────────
    private void drawAccuracyPanel(Graphics2D g) {
        int cx = getWidth() / 2, cy = getHeight() / 2;

        g.setColor(new Color(240, 248, 255));
        g.fillRoundRect(cx - 160, cy - 120, 320, 240, 20, 20);
        g.setColor(new Color(100, 149, 237));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(cx - 160, cy - 120, 320, 240, 20, 20);

        drawCentered(g, result.getAlgorithmName(),
                new Font("SansSerif", Font.BOLD, 15),
                new Color(40, 40, 100), cx, cy - 80);

        drawCentered(g, String.format("%%%5.2f", result.getAccuracy()),
                new Font("SansSerif", Font.BOLD, 42),
                new Color(30, 120, 30), cx, cy - 10);

        Font f = new Font("SansSerif", Font.PLAIN, 14);
        drawCentered(g, "Dogru : " + result.getCorrectPredictions()
                + " / " + result.getTotalTest(), f,
                new Color(60, 60, 60), cx, cy + 40);
        drawCentered(g, "Sure  : " + result.getExecutionTimeMs() + " ms",
                f, new Color(60, 60, 60), cx, cy + 65);
        drawCentered(g, "Yanlis: "
                + (result.getTotalTest() - result.getCorrectPredictions()),
                f, new Color(180, 40, 40), cx, cy + 90);
    }

    private void drawCentered(Graphics2D g, String text, Font font,
                               Color color, int cx, int y) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, cx - g.getFontMetrics().stringWidth(text) / 2, y);
    }

    // ── Diagonal Chart ─────────────────────────────────────
    private void drawDiagonalChart(Graphics2D g) {
        int mL = 130, mT = 40, mB = 40;
        int cW = getWidth() - mL - 20;
        int cH = getHeight() - 60 - mT - mB;

        drawTitle(g, "Kategori Bazli Dogruluk Orani (%)", mL, mT - 10);
        drawAxes(g, mL, mT, cW, cH);

        int n    = categories.size();
        int barH = Math.max(8, (cH / n) - 6);

        for (int i = 0; i < n; i++) {
            String cat = categories.get(i);
            Map<String, Integer> row = matrix.getOrDefault(cat, Map.of());
            int total   = row.values().stream().mapToInt(Integer::intValue).sum();
            int correct = row.getOrDefault(cat, 0);
            double pct  = total == 0 ? 0 : (double) correct / total * 100.0;

            int y = mT + i * (cH / n) + 2;
            int w = (int) (pct / 100.0 * cW);

            g.setColor(new Color(220, 220, 220));
            g.fillRoundRect(mL, y, cW, barH, 4, 4);

            Color fill = pct >= 75 ? new Color(60, 179, 113)
                       : pct >= 50 ? new Color(255, 165, 0)
                       :             new Color(220, 80, 80);
            g.setColor(fill);
            if (w > 0) g.fillRoundRect(mL, y, w, barH, 4, 4);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.drawString(String.format("%.1f%%", pct), mL + w + 4, y + barH - 3);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString(cat,
                    mL - g.getFontMetrics().stringWidth(cat) - 6, y + barH - 3);
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int tick : new int[]{0, 25, 50, 75, 100}) {
            int x = mL + (int) (tick / 100.0 * cW);
            g.setColor(Color.GRAY);
            g.drawString(tick + "%", x - 8, mT + cH + 14);
            g.setColor(new Color(210, 210, 210));
            g.drawLine(x, mT, x, mT + cH);
        }
    }
}