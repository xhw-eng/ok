package com.drugms.dao;

import com.drugms.model.Distribution;
import java.util.List;

public interface DistributionDAO {
    void addDistribution(Distribution distribution);

    Distribution getDistributionById(String distributionId);

    List<Distribution> queryDistributions(String drugId);

    void updateDistribution(Distribution distribution);

    void deleteDistribution(String distributionId);

    List<Distribution> queryDistributionsByMultiCondition(String subjectId, String drugId, String startDate,
            String endDate);
}