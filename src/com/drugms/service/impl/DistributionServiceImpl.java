package com.drugms.service.impl;

import com.drugms.dao.DistributionDAO;
import com.drugms.dao.impl.DistributionDAOImpl;
import com.drugms.model.Distribution;
import com.drugms.service.DistributionService;

import java.util.List;

public class DistributionServiceImpl implements DistributionService {
    private DistributionDAO distributionDAO = new DistributionDAOImpl();

    @Override
    public void addDistribution(Distribution distribution) {
        validateDistribution(distribution);
        distributionDAO.addDistribution(distribution);
    }

    @Override
    public Distribution getDistributionById(String distributionId) {
        return distributionDAO.getDistributionById(distributionId);
    }

    @Override
    public List<Distribution> queryDistributions(String drugId) {
        return distributionDAO.queryDistributions(drugId);
    }

    @Override
    public void updateDistribution(Distribution distribution) {
        validateDistribution(distribution);
        distributionDAO.updateDistribution(distribution);
    }

    @Override
    public void deleteDistribution(String distributionId) {
        distributionDAO.deleteDistribution(distributionId);
    }

    private void validateDistribution(Distribution distribution) {
        if (distribution.getDistributionId() == null || distribution.getDistributionId().trim().isEmpty()) {
            throw new IllegalArgumentException("分配ID不能为空");
        }
        if (distribution.getDrugId() == null || distribution.getDrugId().trim().isEmpty()) {
            throw new IllegalArgumentException("药物ID不能为空");
        }
        if (distribution.getSubjectId() == null || distribution.getSubjectId().trim().isEmpty()) {
            throw new IllegalArgumentException("受试者ID不能为空");
        }
        if (distribution.getQuantity() == null || distribution.getQuantity() <= 0) {
            throw new IllegalArgumentException("分配数量必须大于0");
        }
    }
}