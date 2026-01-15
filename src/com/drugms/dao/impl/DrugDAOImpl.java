package com.drugms.dao.impl;

import com.drugms.dao.DrugDAO;
import com.drugms.model.Drug;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date; // 导入sql.Date，区分util.Date
import java.util.ArrayList;
import java.util.List;

public class DrugDAOImpl implements DrugDAO {
    // 新增药品（适配is_deleted+Date类型转换）
    @Override
    public void addDrug(Drug drug) {
        String sql = "INSERT INTO drug_info (drug_id, drug_name, specification, dosage_form, manufacturer, batch_number, expiry_date, project_id, description, is_deleted) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, drug.getDrugId());
            ps.setString(2, drug.getDrugName());
            ps.setString(3, drug.getSpecification());
            ps.setString(4, drug.getDosageForm());
            ps.setString(5, drug.getManufacturer());
            ps.setString(6, drug.getBatchNumber());

            // util.Date 转 sql.Date，处理空值
            if (drug.getExpiryDate() != null) {
                ps.setDate(7, new Date(drug.getExpiryDate().getTime()));
            } else {
                ps.setDate(7, null);
            }

            ps.setString(8, drug.getProjectId());
            ps.setString(9, drug.getDescription());
            ps.setBoolean(10, false); // is_deleted默认0（false）
            ps.executeUpdate();
            System.out.println("新增药品成功，SQL：" + ps);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("新增失败：" + e.getMessage());
        }
    }

    // 修改药品（适配is_deleted+Date类型转换+主键精准更新）
    @Override
    public void updateDrug(Drug drug) {
        String sql = "UPDATE drug_info SET drug_name=?, specification=?, dosage_form=?, manufacturer=?, batch_number=?, expiry_date=?, project_id=?, description=?, is_deleted=? WHERE drug_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, drug.getDrugName());
            ps.setString(2, drug.getSpecification());
            ps.setString(3, drug.getDosageForm());
            ps.setString(4, drug.getManufacturer());
            ps.setString(5, drug.getBatchNumber());

            // util.Date 转 sql.Date，处理空值
            if (drug.getExpiryDate() != null) {
                ps.setDate(6, new Date(drug.getExpiryDate().getTime()));
            } else {
                ps.setDate(6, null);
            }

            ps.setString(7, drug.getProjectId());
            ps.setString(8, drug.getDescription());
            ps.setBoolean(9, false); // is_deleted固定0
            ps.setString(10, drug.getDrugId()); // 主键匹配

            System.out.println("执行修改SQL：" + ps);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("修改失败：未找到药品ID【" + drug.getDrugId() + "】");
            }
            System.out.println("修改影响行数：" + rows);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("修改失败：" + e.getMessage());
        }
    }

    // 删除药品（捕获外键约束，抛出精准异常）
    @Override
    public void deleteDrug(String drugId) {
        try (Connection conn = DBUtil.getConnection()) {
            // 步骤1：先删除关联的分配记录
            String delDistSql = "DELETE FROM distribution_records WHERE drug_id=?";
            PreparedStatement ps1 = conn.prepareStatement(delDistSql);
            ps1.setString(1, drugId);
            int distRows = ps1.executeUpdate();
            System.out.println("删除了 " + distRows + " 条关联的分配记录");

            // 步骤2：删除药品
            String delDrugSql = "DELETE FROM drug_info WHERE drug_id=?";
            PreparedStatement ps2 = conn.prepareStatement(delDrugSql);
            ps2.setString(1, drugId);
            int drugRows = ps2.executeUpdate();

            // 验证删除结果
            if (drugRows == 0) {
                throw new RuntimeException("删除失败：未找到药品ID【" + drugId + "】，或仍有其他关联数据");
            }
        } catch (SQLException e) {
            // 精准捕获外键约束异常
            if (e.getMessage().contains("foreign key constraint fails")) {
                throw new RuntimeException("删除失败：药品【" + drugId + "】存在关联的分配记录，无法直接删除！");
            } else {
                throw new RuntimeException("删除失败：" + e.getMessage());
            }
        }
    }

    // 查询药品（显示所有数据，包含is_deleted=1的）
    @Override
    public List<Drug> queryDrugs(String keyword) {
        String sql;
        if (keyword == null || keyword.trim().isEmpty()) {
            sql = "SELECT * FROM drug_info"; // 不过滤is_deleted，显示所有数据
        } else {
            sql = "SELECT * FROM drug_info WHERE drug_id LIKE ? OR drug_name LIKE ?";
        }
        List<Drug> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Drug drug = new Drug();
                    drug.setDrugId(rs.getString("drug_id"));
                    drug.setDrugName(rs.getString("drug_name"));
                    drug.setSpecification(rs.getString("specification"));
                    drug.setDosageForm(rs.getString("dosage_form"));
                    drug.setManufacturer(rs.getString("manufacturer"));
                    drug.setBatchNumber(rs.getString("batch_number"));

                    // sql.Date 转 util.Date
                    Date sqlDate = rs.getDate("expiry_date");
                    if (sqlDate != null) {
                        drug.setExpiryDate(new java.util.Date(sqlDate.getTime()));
                    } else {
                        drug.setExpiryDate(null);
                    }

                    drug.setProjectId(rs.getString("project_id"));
                    drug.setDescription(rs.getString("description"));
                    drug.setDeleted(rs.getBoolean("is_deleted")); // 读取is_deleted
                    list.add(drug);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
        return list;
    }

    // 根据ID查询药品
    @Override
    public Drug getDrugById(String drugId) {
        String sql = "SELECT * FROM drug_info WHERE drug_id=?";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, drugId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Drug drug = new Drug();
                    drug.setDrugId(rs.getString("drug_id"));
                    drug.setDrugName(rs.getString("drug_name"));
                    drug.setSpecification(rs.getString("specification"));
                    drug.setDosageForm(rs.getString("dosage_form"));
                    drug.setManufacturer(rs.getString("manufacturer"));
                    drug.setBatchNumber(rs.getString("batch_number"));

                    Date sqlDate = rs.getDate("expiry_date");
                    if (sqlDate != null) {
                        drug.setExpiryDate(new java.util.Date(sqlDate.getTime()));
                    } else {
                        drug.setExpiryDate(null);
                    }

                    drug.setProjectId(rs.getString("project_id"));
                    drug.setDescription(rs.getString("description"));
                    drug.setDeleted(rs.getBoolean("is_deleted"));
                    return drug;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
        return null;
    }
}