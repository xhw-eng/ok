package com.drugms.service;

import com.drugms.model.MedicationRecord;
import java.util.List;

/**
 * 用药记录业务层接口
 * 定义试验药物管理系统中用药记录的核心业务操作规范，包括增删改查、用药合规率计算等功能
 * 由MedicationRecordServiceImpl实现具体业务逻辑，统一约束业务层方法的入参、返回值和异常规则
 * 
 * @author 开发者标识（可自定义）
 * @date 2026-01-13
 */
public interface MedicationRecordService {

    /**
     * 添加用药记录
     * 执行新增用药记录的业务逻辑，需先校验记录参数的合法性
     * 
     * @param record 待添加的用药记录实体对象，包含记录ID、分配ID、用药时间等核心字段
     * @throws IllegalArgumentException 当记录必填字段为空（如记录ID、分配ID、用药时间）或用药剂量≤0时抛出
     */
    void addMedicationRecord(MedicationRecord record);

    /**
     * 根据用药记录ID查询单个记录
     * 用于获取指定ID的用药记录详情
     * 
     * @param recordId 用药记录ID（主键）
     * @return 匹配的MedicationRecord实体对象，无匹配数据时返回null
     */
    MedicationRecord getMedicationRecordById(String recordId);

    /**
     * 根据分配记录ID查询关联的用药记录列表
     * 用于展示某条药物分配记录下的所有用药明细
     * 
     * @param distributionId 分配记录ID（外键），关联distribution_records表的主键
     * @return 关联的MedicationRecord列表，无匹配数据时返回空列表
     */
    List<MedicationRecord> queryMedicationRecords(String distributionId);

    /**
     * 更新用药记录
     * 执行修改用药记录的业务逻辑，需先校验记录参数的合法性
     * 
     * @param record 待更新的用药记录实体对象，需包含有效记录ID及更新后的字段值
     * @throws IllegalArgumentException 当记录必填字段为空（如记录ID、分配ID、用药时间）或用药剂量≤0时抛出
     */
    void updateMedicationRecord(MedicationRecord record);

    /**
     * 根据用药记录ID删除记录
     * 执行删除用药记录的业务逻辑，直接删除指定ID的记录
     * 
     * @param recordId 用药记录ID（主键）
     */
    void deleteMedicationRecord(String recordId);

    /**
     * 计算指定分配记录下的用药合规率
     * 合规率计算公式：(实际用药次数 / 计划用药次数) * 100%
     * 计划用药次数根据分配记录的频次（daily/weekly）和计划用药时长计算
     * 
     * @param distributionId 分配记录ID，用于关联查询分配记录的计划频次、时长等信息
     * @return 用药合规率（百分比，保留小数），若计划用药次数为0则返回0
     * @throws IllegalArgumentException 当传入的分配记录ID不存在对应分配记录时抛出
     */
    double calculateCompliance(String distributionId);
}