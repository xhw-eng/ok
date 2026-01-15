package com.drugms.dao;

import com.drugms.model.MedicationRecord;
import java.util.List;

/**
 * 用药记录数据访问层（DAO）接口
 * 定义medication_records表的核心数据库操作规范，由MedicationRecordDAOImpl实现具体逻辑
 * 所有方法均围绕用药记录实体（MedicationRecord）进行增删改查操作
 *
 * @author （可补充作者）
 * @date （可补充日期）
 * @see MedicationRecord 用药记录实体类
 * @see com.drugms.dao.impl.MedicationRecordDAOImpl 接口实现类
 */
public interface MedicationRecordDAO {

    /**
     * 新增用药记录
     * 向数据库中插入一条完整的用药记录，要求record参数包含有效的recordId（主键）
     *
     * @param record 用药记录实体对象（非null，需包含必要字段：recordId、distributionId等）
     * @throws RuntimeException 新增失败时抛出运行时异常（如主键重复、字段为空等）
     */
    void addMedicationRecord(MedicationRecord record);

    /**
     * 根据记录ID查询单个用药记录
     * 按主键record_id精准查询，返回完整的用药记录信息
     *
     * @param recordId 用药记录ID（主键，非null/空字符串）
     * @return 匹配的MedicationRecord对象；无匹配记录时返回null
     * @throws RuntimeException 查询失败时抛出运行时异常（如数据库连接异常）
     */
    MedicationRecord getMedicationRecordById(String recordId);

    /**
     * 根据分发记录ID模糊查询用药记录
     * 支持空值查询：distributionId为null/空时，查询所有用药记录
     *
     * @param distributionId 分发记录ID（可为null/空字符串，非空时进行模糊匹配）
     * @return 符合条件的用药记录列表；无结果时返回空列表（非null）
     * @throws RuntimeException 查询失败时抛出运行时异常
     */
    List<MedicationRecord> queryMedicationRecords(String distributionId);

    /**
     * 修改用药记录
     * 根据record对象中的recordId（主键）更新其他字段，要求record参数必须包含有效的recordId
     *
     * @param record 包含更新后数据的用药记录实体（非null，必须包含recordId）
     * @throws RuntimeException 修改失败时抛出运行时异常（如无匹配主键、字段非法等）
     */
    void updateMedicationRecord(MedicationRecord record);

    /**
     * 根据记录ID删除用药记录
     * 按主键record_id精准删除对应的记录
     *
     * @param recordId 用药记录ID（主键，非null/空字符串）
     * @throws RuntimeException 删除失败时抛出运行时异常（如无匹配主键、外键关联等）
     */
    void deleteMedicationRecord(String recordId);

    /**
     * 多条件联合查询用药记录（关联分发记录表）
     * 支持分发ID、药品ID、用药日期范围的组合查询，所有条件均为可选（可为null/空）
     *
     * @param distributionId 分发记录ID（模糊查询，可为null/空）
     * @param drugId         药品ID（关联distribution_records表的drug_id，模糊查询，可为null/空）
     * @param startDate      用药开始日期（格式：yyyy-MM-dd，可为null/空，匹配>=该日期的记录）
     * @param endDate        用药结束日期（格式：yyyy-MM-dd，可为null/空，匹配<=该日期的记录）
     * @return 符合条件的用药记录列表；无结果时返回空列表（非null）
     * @throws RuntimeException 多条件查询失败时抛出运行时异常（如SQL语法错误、连接异常）
     */
    List<MedicationRecord> queryMedicationRecordsByMultiCondition(String distributionId, String drugId,
            String startDate, String endDate);
}