package com.drugms.controller;

import com.drugms.dao.DistributionDAO;
import com.drugms.dao.impl.DistributionDAOImpl;
import com.drugms.model.Distribution;
import java.util.List;

public class DistributionController {
    private DistributionDAO distributionDAO = new DistributionDAOImpl();

    public void addDistribution(Distribution distribution) {
        distributionDAO.addDistribution(distribution);
    }

    public Distribution getDistributionById(String distributionId) {
        return distributionDAO.getDistributionById(distributionId);
    }

    public List<Distribution> queryDistributions(String drugId) {
        return distributionDAO.queryDistributions(drugId);
    }

    public void updateDistribution(Distribution distribution) {
        distributionDAO.updateDistribution(distribution);
    }

    public void deleteDistribution(String distributionId) {
        distributionDAO.deleteDistribution(distributionId);
    }

    public List<Distribution> queryDistributionsByMultiCondition(String subjectId, String drugId, String startDate,
            String endDate) {
        return distributionDAO.queryDistributionsByMultiCondition(subjectId, drugId, startDate, endDate);
    }
}