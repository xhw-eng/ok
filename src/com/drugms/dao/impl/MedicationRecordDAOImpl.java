package com.drugms.dao.impl;

import com.drugms.dao.MedicationRecordDAO;
import com.drugms.model.MedicationRecord;
import com.drugms.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 用药记录DAO实现类
 * 实现MedicationRecordDAO接口，负责数据库中medication_records表的增删改查操作
 * 基于JDBC实现，使用DBUtil工具类管理数据库连接，保证资源自动关闭（try-with-resources语法）
 * 
 * @author （可补充作者）
 * @date （可补充日期）
 */
public class MedicationRecordDAOImpl implements MedicationRecordDAO {

    /**
     * 新增用药记录
     * 
     * @param record 用药记录实体对象（包含记录ID、分发ID、用药时间等完整信息）
     * @throws RuntimeException 新增失败时抛出运行时异常，包含具体错误信息
     */
    @Override
    public void addMedicationRecord(MedicationRecord record) {
        // 插入SQL：字段顺序对应record_id, distribution_id, take_date, dosage, batch_number,
        // operator, reaction
        String sql = "INSERT INTO medication_records VALUES (?, ?, ?, ?, ?, ?, ?)";

        // try-with-resources语法：自动关闭Connection和PreparedStatement，无需手动close
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            // 1. 给SQL占位符赋值，与实体类字段一一对应
            ps.setString(1, record.getRecordId()); // 用药记录ID（主键）
            ps.setString(2, record.getDistributionId()); // 关联的分发记录ID
            // 处理日期：null时设为null，非null则转为Timestamp（适配数据库datetime类型）
            ps.setTimestamp(3, record.getTakeDate() != null ? new Timestamp(record.getTakeDate().getTime()) : null);
            // 处理剂量：null时默认设为0，避免数据库字段为空
            ps.setDouble(4, record.getDosage() != null ? record.getDosage() : 0);
            ps.setString(5, record.getBatchNumber()); // 药品批次号
            ps.setString(6, record.getOperator()); // 操作人
            ps.setString(7, record.getReaction()); // 用药反应

            // 执行插入操作（executeUpdate返回受影响行数，此处无需接收）
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace(); // 控制台打印异常栈，便于调试
            throw new RuntimeException("添加用药记录失败：" + e.getMessage()); // 向上抛异常，外层统一处理
        }
    }

    /**
     * 根据记录ID查询单个用药记录
     * 
     * @param recordId 用药记录ID（主键）
     * @return 匹配的MedicationRecord对象，无匹配则返回null
     * @throws RuntimeException 查询失败时抛出运行时异常
     */
    @Override
    public MedicationRecord getMedicationRecordById(String recordId) {
        // 查询SQL：根据主键record_id精准查询
        String sql = "SELECT * FROM medication_records WHERE record_id=?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recordId); // 赋值主键参数

            // 执行查询并获取结果集（ResultSet也用try-with-resources自动关闭）
            try (ResultSet rs = ps.executeQuery()) {
                // 判断是否有查询结果
                if (rs.next()) {
                    // 封装结果集到MedicationRecord实体对象
                    MedicationRecord record = new MedicationRecord();
                    record.setRecordId(rs.getString("record_id"));
                    record.setDistributionId(rs.getString("distribution_id"));
                    record.setTakeDate(rs.getTimestamp("take_date")); // 数据库datetime转Java Timestamp
                    record.setDosage(rs.getDouble("dosage"));
                    record.setBatchNumber(rs.getString("batch_number"));
                    record.setOperator(rs.getString("operator"));
                    record.setReaction(rs.getString("reaction"));
                    return record; // 返回封装好的对象
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询用药记录失败：" + e.getMessage());
        }
        return null; // 无匹配记录返回null
    }

    /**
     * 根据分发记录ID模糊查询用药记录（支持空值，空值则查全部）
     * 
     * @param distributionId 分发记录ID（可为null/空字符串）
     * @return 符合条件的用药记录列表，无结果则返回空列表（非null）
     * @throws RuntimeException 查询失败时抛出运行时异常
     */
    @Override
    public List<MedicationRecord> queryMedicationRecords(String distributionId) {
        // 动态拼接SQL：distributionId为空则查全部，否则模糊查询
        String sql = distributionId == null || distributionId.trim().isEmpty()
                ? "SELECT * FROM medication_records"
                : "SELECT * FROM medication_records WHERE distribution_id LIKE ?";

        List<MedicationRecord> list = new ArrayList<>(); // 初始化返回列表，避免返回null

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            // 仅当distributionId非空时，给模糊查询参数赋值（%表示任意字符）
            if (distributionId != null && !distributionId.trim().isEmpty()) {
                ps.setString(1, "%" + distributionId + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                // 遍历结果集，封装每个记录到实体对象并加入列表
                while (rs.next()) {
                    MedicationRecord record = new MedicationRecord();
                    record.setRecordId(rs.getString("record_id"));
                    record.setDistributionId(rs.getString("distribution_id"));
                    record.setTakeDate(rs.getTimestamp("take_date"));
                    record.setDosage(rs.getDouble("dosage"));
                    record.setBatchNumber(rs.getString("batch_number"));
                    record.setOperator(rs.getString("operator"));
                    record.setReaction(rs.getString("reaction"));
                    list.add(record);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询用药记录失败：" + e.getMessage());
        }
        return list; // 返回结果列表（空列表/有数据的列表）
    }

    /**
     * 修改用药记录（根据record_id主键更新）
     * 
     * @param record 包含更新后数据的用药记录实体（必须包含record_id）
     * @throws RuntimeException 修改失败时抛出运行时异常
     */
    @Override
    public void updateMedicationRecord(MedicationRecord record) {
        // 更新SQL：更新除record_id外的所有字段，WHERE条件为主键
        String sql = "UPDATE medication_records SET distribution_id=?, take_date=?, dosage=?, batch_number=?, operator=?, reaction=? WHERE record_id=?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            // 赋值更新字段（顺序与SET后的字段一致）
            ps.setString(1, record.getDistributionId());
            ps.setTimestamp(2, record.getTakeDate() != null ? new Timestamp(record.getTakeDate().getTime()) : null);
            ps.setDouble(3, record.getDosage() != null ? record.getDosage() : 0);
            ps.setString(4, record.getBatchNumber());
            ps.setString(5, record.getOperator());
            ps.setString(6, record.getReaction());
            // WHERE条件：主键record_id（最后一个参数）
            ps.setString(7, record.getRecordId());

            // 执行更新操作
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("修改用药记录失败：" + e.getMessage());
        }
    }

    /**
     * 根据记录ID删除用药记录
     * 
     * @param recordId 用药记录ID（主键）
     * @throws RuntimeException 删除失败时抛出运行时异常
     */
    @Override
    public void deleteMedicationRecord(String recordId) {
        // 删除SQL：根据主键精准删除
        String sql = "DELETE FROM medication_records WHERE record_id=?";

        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recordId); // 赋值主键参数
            ps.executeUpdate(); // 执行删除操作
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("删除用药记录失败：" + e.getMessage());
        }
    }

    /**
     * 多条件联合查询用药记录（关联分发记录表）
     * 支持的条件：分发ID、药品ID、用药开始日期、用药结束日期（均可为空）
     * 
     * @param distributionId 分发记录ID（模糊查询，可为null）
     * @param drugId         药品ID（关联distribution_records表，模糊查询，可为null）
     * @param startDate      用药开始日期（格式：yyyy-MM-dd，可为null）
     * @param endDate        用药结束日期（格式：yyyy-MM-dd，可为null）
     * @return 符合条件的用药记录列表，无结果则返回空列表
     * @throws RuntimeException 多条件查询失败时抛出运行时异常
     */
    @Override
    public List<MedicationRecord> queryMedicationRecordsByMultiCondition(String distributionId, String drugId,
            String startDate, String endDate) {
        // 动态拼接SQL：LEFT JOIN关联分发记录表（dr），保证无关联分发记录的用药记录也能查出
        // WHERE 1=1 是为了方便拼接AND条件（无需判断第一个条件是否加AND）
        StringBuilder sql = new StringBuilder(
                "SELECT mr.* FROM medication_records mr LEFT JOIN distribution_records dr ON mr.distribution_id=dr.distribution_id WHERE 1=1");
        List<Object> params = new ArrayList<>(); // 存储动态条件的参数，避免SQL注入

        // 1. 拼接分发ID条件（模糊查询）
        if (distributionId != null && !distributionId.trim().isEmpty()) {
            sql.append(" AND mr.distribution_id LIKE ?");
            params.add("%" + distributionId + "%");
        }
        // 2. 拼接药品ID条件（关联分发表的drug_id）
        if (drugId != null && !drugId.trim().isEmpty()) {
            sql.append(" AND dr.drug_id LIKE ?");
            params.add("%" + drugId + "%");
        }
        // 3. 拼接开始日期条件（>= 开始日期 00:00:00）
        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append(" AND mr.take_date >= ?");
            params.add(startDate + " 00:00:00"); // 补全时间，确保包含当天所有记录
        }
        // 4. 拼接结束日期条件（<= 结束日期 23:59:59）
        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append(" AND mr.take_date <= ?");
            params.add(endDate + " 23:59:59"); // 补全时间，确保包含当天所有记录
        }

        List<MedicationRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            // 给动态条件的占位符赋值（按拼接顺序）
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                // 遍历结果集，封装实体对象
                while (rs.next()) {
                    MedicationRecord record = new MedicationRecord();
                    record.setRecordId(rs.getString("record_id"));
                    record.setDistributionId(rs.getString("distribution_id"));
                    record.setTakeDate(rs.getTimestamp("take_date"));
                    record.setDosage(rs.getDouble("dosage"));
                    record.setBatchNumber(rs.getString("batch_number"));
                    record.setOperator(rs.getString("operator"));
                    record.setReaction(rs.getString("reaction"));
                    list.add(record);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("多条件查询用药记录失败：" + e.getMessage());
        }
        return list;
    }
}