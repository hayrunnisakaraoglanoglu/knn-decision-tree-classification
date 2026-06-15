package com.market.ui;

import com.market.algorithm.DecisionTreeClassifier;
import com.market.algorithm.KNNClassifier;
import com.market.classifier.IClassifier;
import com.market.data.DataLoader;
import com.market.data.PreProcessor;
import com.market.evaluation.ConfusionMatrix;
import com.market.evaluation.EvaluationResult;
import com.market.evaluation.Evaluator;
import com.market.model.UserRecord;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private JTextField      filePathField;
    private JRadioButton    knnRadio, dtRadio;
    private JSpinner        kSpinner, depthSpinner;
    private JButton         runButton;
    private JLabel          accuracyLabel, timeLabel, correctLabel;
    private JTable          confusionTable;
    private DefaultTableModel tableModel;
    private ChartPanel      chartPanel;
    private List<UserRecord> allData;

    public MainFrame() {
        setTitle("Market Satis Tahmin Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        add(buildTopPanel(),    BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildStatusBar(),   BorderLayout.SOUTH);
    }

    // ── Üst Panel ──────────────────────────────────────────
    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(titledBorder("Ayarlar"));
        panel.setBackground(new Color(245, 245, 250));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // Dosya satırı
        addLabel(panel, "Veri Dosyasi:", g, 0, 0);
        filePathField = new JTextField(
                "src/main/resources/MarketSalesKocaeli.xlsx", 30);
        filePathField.setEditable(false);
        g.gridx = 1; g.gridy = 0; g.weightx = 1.0;
        panel.add(filePathField, g);
        JButton browseBtn = new JButton("Dosya Sec");
        browseBtn.addActionListener(e -> chooseFile());
        g.gridx = 2; g.weightx = 0;
        panel.add(browseBtn, g);

        // Algoritma satırı
        addLabel(panel, "Algoritma:", g, 0, 1);
        knnRadio = new JRadioButton("KNN", true);
        dtRadio  = new JRadioButton("Karar Agaci");
        ButtonGroup bg = new ButtonGroup();
        bg.add(knnRadio); bg.add(dtRadio);
        JPanel rp = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rp.setOpaque(false);
        rp.add(knnRadio);
        rp.add(Box.createHorizontalStrut(20));
        rp.add(dtRadio);
        g.gridx = 1; g.gridy = 1; g.gridwidth = 2;
        panel.add(rp, g);
        g.gridwidth = 1;

        // Parametre satırları
        addLabel(panel, "K Degeri (KNN):", g, 0, 2);
        kSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        g.gridx = 1; g.gridy = 2;
        panel.add(kSpinner, g);

        addLabel(panel, "Max Derinlik (Karar Agaci):", g, 0, 3);
        depthSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
        g.gridx = 1; g.gridy = 3;
        panel.add(depthSpinner, g);

        // Çalıştır butonu
        runButton = new JButton("Egit ve Test Et");
        runButton.setBackground(new Color(70, 130, 180));
        runButton.setForeground(Color.WHITE);
        runButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        runButton.addActionListener(e -> runAlgorithm());
        g.gridx = 1; g.gridy = 4;
        panel.add(runButton, g);

        return panel;
    }

    // ── Orta Panel ─────────────────────────────────────────
    private JSplitPane buildCenterPanel() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildResultPanel(), buildChartArea());
        split.setDividerLocation(450);
        split.setResizeWeight(0.55);
        return split;
    }

    private JPanel buildResultPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(titledBorder("Sonuclar"));

        JPanel metricRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        metricRow.setBackground(new Color(235, 245, 255));
        accuracyLabel = makeMetricLabel("Dogruluk: -");
        timeLabel     = makeMetricLabel("Sure: -");
        correctLabel  = makeMetricLabel("Dogru/Toplam: -");
        metricRow.add(accuracyLabel);
        metricRow.add(timeLabel);
        metricRow.add(correctLabel);
        panel.add(metricRow, BorderLayout.NORTH);

        tableModel     = new DefaultTableModel();
        confusionTable = new JTable(tableModel);
        confusionTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        confusionTable.setFont(new Font("Monospaced", Font.PLAIN, 12));
        confusionTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12));
        confusionTable.setRowHeight(24);
        JScrollPane sp = new JScrollPane(confusionTable);
        sp.setBorder(BorderFactory.createTitledBorder("Confusion Matrix"));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildChartArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(titledBorder("Grafik"));
        chartPanel = new ChartPanel();
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private JLabel buildStatusBar() {
        JLabel s = new JLabel("  Hazir. Dosya yukleyip algoritma secin.");
        s.setBorder(BorderFactory.createEtchedBorder());
        s.setFont(new Font("SansSerif", Font.PLAIN, 11));
        return s;
    }

    // ── Yardımcı UI ────────────────────────────────────────
    private void addLabel(JPanel p, String text,
                           GridBagConstraints g, int x, int y) {
        g.gridx = x; g.gridy = y; g.weightx = 0;
        p.add(new JLabel(text), g);
    }

    private JLabel makeMetricLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(new Color(30, 80, 160));
        return lbl;
    }

    private TitledBorder titledBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), title,
                TitledBorder.LEFT, TitledBorder.TOP);
    }

    // ── Dosya Seçimi ───────────────────────────────────────
    private void chooseFile() {
        JFileChooser fc = new JFileChooser(".");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Excel Dosyasi (*.xlsx)", "xlsx"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            filePathField.setText(fc.getSelectedFile().getAbsolutePath());
    }

    // ── Algoritma Çalıştır ─────────────────────────────────
    private void runAlgorithm() {
        runButton.setEnabled(false);
        runButton.setText("Calisıyor...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            EvaluationResult result;
            ConfusionMatrix  confMatrix;

            @Override
            protected Void doInBackground() {
                allData = new DataLoader().loadFromXlsx(filePathField.getText());
                if (allData.isEmpty()) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Veri yuklenemedi!", "Hata",
                            JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                new PreProcessor().process(allData);

                IClassifier clf = buildClassifier();
                clf.train(getTraining(clf));
                result     = new Evaluator().evaluate(
                        clf, getAlgorithmName(), getTest(clf));
                confMatrix = new ConfusionMatrix(clf, getTest(clf));
                return null;
            }

            @Override
            protected void done() {
                if (result == null) { resetButton(); return; }
                updateMetrics(result);
                updateTable(confMatrix);
                chartPanel.setData(result, confMatrix);
                resetButton();
            }
        };
        worker.execute();
    }

    private IClassifier buildClassifier() {
        int k     = (int) kSpinner.getValue();
        int depth = (int) depthSpinner.getValue();
        IClassifier clf = knnRadio.isSelected()
                ? new KNNClassifier(k)
                : new DecisionTreeClassifier(depth, 5);
        ((com.market.classifier.BaseAlgorithm) clf).splitData(allData);
        return clf;
    }

    private List<UserRecord> getTraining(IClassifier clf) {
        return ((com.market.classifier.BaseAlgorithm) clf).getTrainingData();
    }

    private List<UserRecord> getTest(IClassifier clf) {
        return ((com.market.classifier.BaseAlgorithm) clf).getTestData();
    }

    private String getAlgorithmName() {
        return knnRadio.isSelected()
                ? "KNN (k=" + kSpinner.getValue() + ")"
                : "Karar Agaci";
    }

    // ── Güncelleme Metodları ───────────────────────────────
    private void updateMetrics(EvaluationResult r) {
        accuracyLabel.setText(String.format("Dogruluk: %%%.2f", r.getAccuracy()));
        timeLabel.setText("Sure: " + r.getExecutionTimeMs() + " ms");
        correctLabel.setText("Dogru/Toplam: "
                + r.getCorrectPredictions() + "/" + r.getTotalTest());
    }

    private void updateTable(ConfusionMatrix cm) {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        List<String> cats = cm.getCategories();
        tableModel.addColumn("Gercek \\ Tahmin");
        cats.forEach(tableModel::addColumn);
        for (String actual : cats) {
            Object[] row = new Object[cats.size() + 1];
            row[0] = actual;
            for (int i = 0; i < cats.size(); i++)
                row[i + 1] = cm.get(actual, cats.get(i));
            tableModel.addRow(row);
        }
        for (int i = 0; i < confusionTable.getColumnCount(); i++)
            confusionTable.getColumnModel().getColumn(i).setPreferredWidth(100);
    }

    private void resetButton() {
        runButton.setEnabled(true);
        runButton.setText("Egit ve Test Et");
    }
}