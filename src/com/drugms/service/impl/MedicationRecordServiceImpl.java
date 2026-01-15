package com.drugms.service.impl;

import com.drugms.dao.MedicationRecordDAO;
import com.drugms.dao.impl.MedicationRecordDAOImpl;
import com.drugms.model.Distribution;
import com.drugms.model.MedicationRecord;
import com.drugms.service.DistributionService;
import com.drugms.service.MedicationRecordService;
import com.drugms.service.impl.DistributionServiceImpl;

import java.util.List;

/**
 * 用药记录业务层实现类
 * 实现MedicationRecordService接口，封装用药记录的增删改查、用药合规率计算等核心业务逻辑
 * 包含参数合法性校验、关联分配记录数据交互等业务规则处理
 * 
 * @author 开发者标识（可自定义）
 * @date 2026-01-13
 */
public class MedicationRecordServiceImpl implements MedicationRecordService {
    /**
     * 用药记录数据访问层对象，用于数据库交互
     */
    private MedicationRecordDAO medicationRecordDAO = new MedicationRecordDAOImpl();

    /**
     * 分配记录业务层对象，用于关联查询分配记录信息
     */
    private DistributionService distributionService = new DistributionServiceImpl();

    /**
     * 添加用药记录
     * 先校验记录合法性，再调用DAO层完成数据插入
     * 
     * @param record 待添加的用药记录实体对象
     * @throws IllegalArgumentException 当记录必填字段为空或剂量不合法时抛出
     */
    @Override
    public void addMedicationRecord(MedicationRecord record) {
        // 校验用药记录参数合法性
        validateMedicationRecord(record);
        // 调用DAO层执行添加操作
        medicationRecordDAO.addMedicationRecord(record);
    }

    /**
     * 根据记录ID查询单个用药记录
     * 
     * @param recordId 用药记录ID（主键）
     * @return 匹配的用药记录实体对象，无匹配数据时返回null
     */
    @Override
    public MedicationRecord getMedicationRecordById(String recordId) {
        return medicationRecordDAO.getMedicationRecordById(recordId);
    }

    /**
     * 根据分配记录ID查询关联的用药记录列表
     * 用于展示某条药物分配记录下的所有用药明细
     * 
     * @param distributionId 分配记录ID（外键）
     * @return 关联的用药记录列表，无数据时返回空列表
     */
    @Override
    public List<MedicationRecord> queryMedicationRecords(String distributionId) {
        return medicationRecordDAO.queryMedicationRecords(distributionId);
    }

    /**
     * 更新用药记录
     * 先校验记录合法性，再调用DAO层完成数据更新
     * 
     * @param record 待更新的用药记录实体对象
     * @throws IllegalArgumentException 当记录必填字段为空或剂量不合法时抛出
     */
    @Override
    public void updateMedicationRecord(MedicationRecord record) {
        // 校验用药记录参数合法性
        validateMedicationRecord(record);
        // 调用DAO层执行更新操作
        medicationRecordDAO.updateMedicationRecord(record);
    }

    /**
     * 根据记录ID删除用药记录
     * 
     * @param recordId 用药记录ID（主键）
     */
    @Override
    public void deleteMedicationRecord(String recordId) {
        medicationRecordDAO.deleteMedicationRecord(recordId);
    }

    /**
     * 计算指定分配记录下的用药合规率
     * 合规率 = (实际用药次数 / 计划用药次数) * 100%
     * 计划用药次数根据分配记录的频次（daily/weekly）和时长计算
     * 
     * @param distributionId 分配记录ID
     * @return 用药合规率（百分比），计划次数为0时返回0
     * @throws IllegalArgumentException 当分配记录不存在时抛出
     */
    @Override
    public double calculateCompliance(String distributionId) {
        // 根据分配记录ID查询关联的分配信息
        Distribution distribution = distributionService.getDistributionById(distributionId);
        // 校验分配记录是否存在
        if (distribution == null) {
            throw new IllegalArgumentException("分配记录不存在");
        }
        // 查询该分配记录下的所有用药记录（实际用药次数）
        List<MedicationRecord> records = medicationRecordDAO.queryMedicationRecords(distributionId);
        // 计算计划用药次数
        int planTimes = 0;
        if ("daily".equals(distribution.getPlanFrequency())) {
            // 每日频次：计划次数 = 计划用药时长（天）
            planTimes = distribution.getPlanDuration();
        } else if ("weekly".equals(distribution.getPlanFrequency())) {
            // 每周频次：计划次数 = 计划用药时长（天） / 7
            planTimes = distribution.getPlanDuration() / 7;
        }
        // 实际用药次数 = 用药记录条数
        int actualTimes = records.size();
        // 计算合规率（避免除零异常）
        return planTimes > 0 ? (double) actualTimes / planTimes * 100 : 0;
    }

    /**
     * 私有方法：校验用药记录必填字段和数据合法性
     * 校验维度：记录ID、分配ID、用药时间非空；用药剂量大于0
     * 
     * @param record 待校验的用药记录实体对象
     * @throws IllegalArgumentException 当任一校验项不通过时抛出
     */
    private void validateMedicationRecord(MedicationRecord record) {
        // 校验记录ID非空
        if (record.getRecordId() == null || record.getRecordId().trim().isEmpty()) {
            throw new IllegalArgumentException("记录ID不能为空");
        }
        // 校验分配ID非空
        if (record.getDistributionId() == null || record.getDistributionId().trim().isEmpty()) {
            throw new IllegalArgumentException("分配ID不能为空");
        }
        // 校验用药时间非空
        if (record.getTakeDate() == null) {
            throw new IllegalArgumentException("用药时间不能为空");
        }
        // 校验用药剂量大于0
        if (record.getDosage() == null || record.getDosage() <= 0) {
            throw new IllegalArgumentException("用药剂量必须大于0");
        }
    }
}