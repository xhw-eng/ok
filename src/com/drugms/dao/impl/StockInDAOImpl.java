package com.drugms.dao.impl;

import com.drugms.dao.StockInDAO;
import com.drugms.model.StockInRecord;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class StockInDAOImpl implements StockInDAO {
    @Override
    public void addStockInRecord(StockInRecord record) {
        String sql = "INSERT INTO stock_in_records VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getStockInId());
            ps.setString(2, record.getDrugId());
            ps.setInt(3, record.getQuantity());
            ps.setString(4, record.getBatchNumber());
            ps.setTimestamp(5, record.getStockInDate() != null ? new Timestamp(record.getStockInDate().getTime())
                    : new Timestamp(System.currentTimeMillis()));
            ps.setString(6, record.getHandler());
            ps.setString(7, record.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("添加入库记录失败：" + e.getMessage());
        }
    }

    @Override
    public List<StockInRecord> queryStockInRecords(String drugId) {
        String sql;
        if (drugId == null || drugId.trim().isEmpty()) {
            sql = "SELECT * FROM stock_in_records ORDER BY stock_in_date DESC";
        } else {
            sql = "SELECT * FROM stock_in_records WHERE drug_id=? ORDER BY stock_in_date DESC";
        }
        List<StockInRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (drugId != null && !drugId.trim().isEmpty()) {
                ps.setString(1, drugId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StockInRecord record = new StockInRecord();
                    record.setStockInId(rs.getString("stock_in_id"));
                    record.setDrugId(rs.getString("drug_id"));
                    record.setQuantity(rs.getInt("quantity"));
                    record.setBatchNumber(rs.getString("batch_number"));
                    record.setStockInDate(rs.getTimestamp("stock_in_date"));
                    record.setHandler(rs.getString("handler"));
                    record.setNotes(rs.getString("notes"));
                    list.add(record);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询入库记录失败：" + e.getMessage());
        }
        return list;
    }
}