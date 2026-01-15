package com.drugms.controller;

import com.drugms.dao.DistributionDAO;
import com.drugms.dao.MedicationRecordDAO;
import com.drugms.dao.impl.DistributionDAOImpl;
import com.drugms.dao.impl.MedicationRecordDAOImpl;
import com.drugms.model.Distribution;
import com.drugms.model.MedicationRecord;
import java.util.List;

public class MedicationRecordController {
    private MedicationRecordDAO medicationDAO = new MedicationRecordDAOImpl();
    private DistributionDAO distributionDAO = new DistributionDAOImpl();

    public void addMedicationRecord(MedicationRecord record) {
        // 校验分配ID是否存在
        Distribution distribution = distributionDAO.getDistributionById(record.getDistributionId());
        if (distribution == null) {
            throw new RuntimeException("分配ID【" + record.getDistributionId() + "】不存在！");
        }
        medicationDAO.addMedicationRecord(record);
    }

    public MedicationRecord getMedicationRecordById(String recordId) {
        return medicationDAO.getMedicationRecordById(recordId);
    }

    public List<MedicationRecord> queryMedicationRecords(String distributionId) {
        return medicationDAO.queryMedicationRecords(distributionId);
    }

    public void updateMedicationRecord(MedicationRecord record) {
        medicationDAO.updateMedicationRecord(record);
    }

    public void deleteMedicationRecord(String recordId) {
        medicationDAO.deleteMedicationRecord(recordId);
    }

    public List<MedicationRecord> queryMedicationRecordsByMultiCondition(String distributionId, String drugId,
            String startDate, String endDate) {
        return medicationDAO.queryMedicationRecordsByMultiCondition(distributionId, drugId, startDate, endDate);
    }

    // 用药依从性计算（计划用药次数/实际用药次数 * 100%）
    public double calculateCompliance(String distributionId) {
        Distribution distribution = distributionDAO.getDistributionById(distributionId);
        if (distribution == null) {
            throw new RuntimeException("分配ID不存在！");
        }
        // 计划用药次数 = 计划时长 * 频率（简化：假设频率是daily=1次/天）
        int planCount = distribution.getPlanDuration() != null ? distribution.getPlanDuration() : 0;
        if (planCount == 0) {
            return 0.0;
        }
        // 实际用药次数
        List<MedicationRecord> actualRecords = medicationDAO.queryMedicationRecords(distributionId);
        int actualCount = actualRecords.size();
        // 计算依从性（保留两位小数）
        return Math.round(((double) actualCount / planCount) * 10000) / 100.0;
    }
}