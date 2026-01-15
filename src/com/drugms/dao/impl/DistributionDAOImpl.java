package com.drugms.dao.impl;

import com.drugms.dao.DistributionDAO;
import com.drugms.model.Distribution;
import com.drugms.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DistributionDAOImpl implements DistributionDAO {
    @Override
    public void addDistribution(Distribution distribution) {
        String sql = "INSERT INTO distribution_records VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, distribution.getDistributionId());
            ps.setString(2, distribution.getDrugId());
            ps.setString(3, distribution.getSubjectId());
            ps.setInt(4, distribution.getQuantity() != null ? distribution.getQuantity() : 0);
            ps.setTimestamp(5,
                    distribution.getDistributeDate() != null ? new Timestamp(distribution.getDistributeDate().getTime())
                            : null);
            ps.setDouble(6, distribution.getPlanDosage() != null ? distribution.getPlanDosage() : 0);
            ps.setString(7, distribution.getPlanFrequency());
            ps.setInt(8, distribution.getPlanDuration() != null ? distribution.getPlanDuration() : 0);
            ps.setString(9, distribution.getResearcherId());
            ps.setString(10, distribution.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("添加分配记录失败：" + e.getMessage());
        }
    }

    @Override
    public Distribution getDistributionById(String distributionId) {
        String sql = "SELECT * FROM distribution_records WHERE distribution_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, distributionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Distribution distribution = new Distribution();
                    distribution.setDistributionId(rs.getString("distribution_id"));
                    distribution.setDrugId(rs.getString("drug_id"));
                    distribution.setSubjectId(rs.getString("subject_id"));
                    distribution.setQuantity(rs.getInt("quantity"));
                    distribution.setDistributeDate(rs.getTimestamp("distribute_date"));
                    distribution.setPlanDosage(rs.getDouble("plan_dosage"));
                    distribution.setPlanFrequency(rs.getString("plan_frequency"));
                    distribution.setPlanDuration(rs.getInt("plan_duration"));
                    distribution.setResearcherId(rs.getString("researcher_id"));
                    distribution.setNotes(rs.getString("notes"));
                    return distribution;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询分配记录失败：" + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Distribution> queryDistributions(String drugId) {
        String sql = drugId == null || drugId.trim().isEmpty() ? "SELECT * FROM distribution_records"
                : "SELECT * FROM distribution_records WHERE drug_id LIKE ?";
        List<Distribution> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (drugId != null && !drugId.trim().isEmpty()) {
                ps.setString(1, "%" + drugId + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Distribution distribution = new Distribution();
                    distribution.setDistributionId(rs.getString("distribution_id"));
                    distribution.setDrugId(rs.getString("drug_id"));
                    distribution.setSubjectId(rs.getString("subject_id"));
                    distribution.setQuantity(rs.getInt("quantity"));
                    distribution.setDistributeDate(rs.getTimestamp("distribute_date"));
                    distribution.setPlanDosage(rs.getDouble("plan_dosage"));
                    distribution.setPlanFrequency(rs.getString("plan_frequency"));
                    distribution.setPlanDuration(rs.getInt("plan_duration"));
                    distribution.setResearcherId(rs.getString("researcher_id"));
                    distribution.setNotes(rs.getString("notes"));
                    list.add(distribution);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询分配记录失败：" + e.getMessage());
        }
        return list;
    }

    @Override
    public void updateDistribution(Distribution distribution) {
        String sql = "UPDATE distribution_records SET drug_id=?, subject_id=?, quantity=?, distribute_date=?, plan_dosage=?, plan_frequency=?, plan_duration=?, researcher_id=?, notes=? WHERE distribution_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, distribution.getDrugId());
            ps.setString(2, distribution.getSubjectId());
            ps.setInt(3, distribution.getQuantity() != null ? distribution.getQuantity() : 0);
            ps.setTimestamp(4,
                    distribution.getDistributeDate() != null ? new Timestamp(distribution.getDistributeDate().getTime())
                            : null);
            ps.setDouble(5, distribution.getPlanDosage() != null ? distribution.getPlanDosage() : 0);
            ps.setString(6, distribution.getPlanFrequency());
            ps.setInt(7, distribution.getPlanDuration() != null ? distribution.getPlanDuration() : 0);
            ps.setString(8, distribution.getResearcherId());
            ps.setString(9, distribution.getNotes());
            ps.setString(10, distribution.getDistributionId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("修改分配记录失败：" + e.getMessage());
        }
    }

    // 保留方法（面板已移除删除功能，不影响使用）
    @Override
    public void deleteDistribution(String distributionId) {
        String sql = "DELETE FROM distribution_records WHERE distribution_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, distributionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("删除分配记录失败：" + e.getMessage());
        }
    }

    @Override
    public List<Distribution> queryDistributionsByMultiCondition(String subjectId, String drugId, String startDate,
            String endDate) {
        StringBuilder sql = new StringBuilder("SELECT * FROM distribution_records WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // 筛选受试者ID
        if (subjectId != null && !subjectId.trim().isEmpty()) {
            sql.append(" AND subject_id LIKE ?");
            params.add("%" + subjectId + "%");
        }
        // 筛选药品ID
        if (drugId != null && !drugId.trim().isEmpty()) {
            sql.append(" AND drug_id LIKE ?");
            params.add("%" + drugId + "%");
        }
        // 筛选分配开始日期：分配时间 >= 开始日期
        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append(" AND distribute_date >= ?");
            params.add(startDate + " 00:00:00");
        }
        // 核心修改：筛选分配结束日期（分配时间 + 计划时长天 <= 结束日期）
        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append(" AND DATE_ADD(distribute_date, INTERVAL plan_duration DAY) <= ?");
            params.add(endDate + " 23:59:59");
        }

        List<Distribution> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            // 设置查询参数
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Distribution distribution = new Distribution();
                    distribution.setDistributionId(rs.getString("distribution_id"));
                    distribution.setDrugId(rs.getString("drug_id"));
                    distribution.setSubjectId(rs.getString("subject_id"));
                    distribution.setQuantity(rs.getInt("quantity"));
                    distribution.setDistributeDate(rs.getTimestamp("distribute_date"));
                    distribution.setPlanDosage(rs.getDouble("plan_dosage"));
                    distribution.setPlanFrequency(rs.getString("plan_frequency"));
                    distribution.setPlanDuration(rs.getInt("plan_duration"));
                    distribution.setResearcherId(rs.getString("researcher_id"));
                    distribution.setNotes(rs.getString("notes"));
                    list.add(distribution);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("多条件查询分配记录失败：" + e.getMessage());
        }
        return list;
    }
}