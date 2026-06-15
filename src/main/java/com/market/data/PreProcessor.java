package com.market.data;

import com.market.model.UserRecord;
import java.util.List;

public class PreProcessor {

    private double minLineNet;
    private double maxLineNet;
    private double minBrandCode;
    private double maxBrandCode;

    // Encoding + Normalizasyon uygular
    public void process(List<UserRecord> records) {
        encodeGender(records);
        findMinMax(records);
        normalize(records);
    }

    // Female → 0.0, Male → 1.0
    private void encodeGender(List<UserRecord> records) {
        for (UserRecord r : records) {
            if (r.getGender().equalsIgnoreCase("Male")) {
                r.setGenderEncoded(1.0);
            } else {
                r.setGenderEncoded(0.0);
            }
        }
    }

    // Min-Max değerlerini bul
    private void findMinMax(List<UserRecord> records) {
        minLineNet   = Double.MAX_VALUE;
        maxLineNet   = Double.MIN_VALUE;
        minBrandCode = Double.MAX_VALUE;
        maxBrandCode = Double.MIN_VALUE;

        for (UserRecord r : records) {
            if (r.getLineNetTotal() < minLineNet)   minLineNet   = r.getLineNetTotal();
            if (r.getLineNetTotal() > maxLineNet)   maxLineNet   = r.getLineNetTotal();
            if (r.getBrandCode()    < minBrandCode) minBrandCode = r.getBrandCode();
            if (r.getBrandCode()    > maxBrandCode) maxBrandCode = r.getBrandCode();
        }
    }

    // Min-Max normalizasyonu [0, 1] arasına çeker
    private void normalize(List<UserRecord> records) {
        for (UserRecord r : records) {

            double lineNetNorm = (maxLineNet - minLineNet) == 0 ? 0 :
                    (r.getLineNetTotal() - minLineNet) / (maxLineNet - minLineNet);

            double brandCodeNorm = (maxBrandCode - minBrandCode) == 0 ? 0 :
                    (r.getBrandCode() - minBrandCode) / (maxBrandCode - minBrandCode);

            r.setLineNetNormalized(lineNetNorm);
            r.setBrandCodeNormalized(brandCodeNorm);
        }
    }

    // Getter'lar (Evaluator veya UI için gerekirse)
    public double getMinLineNet()   { return minLineNet; }
    public double getMaxLineNet()   { return maxLineNet; }
    public double getMinBrandCode() { return minBrandCode; }
    public double getMaxBrandCode() { return maxBrandCode; }
}