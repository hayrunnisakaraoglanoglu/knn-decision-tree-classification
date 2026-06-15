package com.market.classifier;

import com.market.model.UserRecord;
import java.util.List;

public interface IClassifier {
    void train(List<UserRecord> trainingData);
    String predict(UserRecord user);
}