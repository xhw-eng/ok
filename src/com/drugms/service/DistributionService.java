package com.drugms.service;

import com.drugms.model.Distribution;
import java.util.List;

public interface DistributionService {
    void addDistribution(Distribution distribution);

    Distribution getDistributionById(String distributionId);

    List<Distribution> queryDistributions(String drugId);

    void updateDistribution(Distribution distribution);

    void deleteDistribution(String distributionId);
}