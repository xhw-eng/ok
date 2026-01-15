package com.drugms.dao.impl;

import com.drugms.dao.StockOutDAO;
import com.drugms.model.StockOutRecord;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class StockOutDAOImpl implements StockOutDAO {
    @Override
    public void addStockOutRecord(StockOutRecord record) {
        String sql = "INSERT INTO stock_out_records VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getStockOutId());
            ps.setString(2, record.getDrugId());
            ps.setInt(3, record.getQuantity());
            ps.setString(4, record.getPurpose());
            ps.setString(5, record.getRelatedId());
            ps.setTimestamp(6, record.getStockOutDate() != null ? new Timestamp(record.getStockOutDate().getTime())
                    : new Timestamp(System.currentTimeMillis()));
            ps.setString(7, record.getHandler());
            ps.setString(8, record.getReceiver());
            ps.setString(9, record.getNotes());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("添加出库记录失败：" + e.getMessage());
        }
    }

    @Override
    public List<StockOutRecord> queryStockOutRecords(String drugId) {
        String sql;
        if (drugId == null || drugId.trim().isEmpty()) {
            sql = "SELECT * FROM stock_out_records ORDER BY stock_out_date DESC";
        } else {
            sql = "SELECT * FROM stock_out_records WHERE drug_id=? ORDER BY stock_out_date DESC";
        }
        List<StockOutRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (drugId != null && !drugId.trim().isEmpty()) {
                ps.setString(1, drugId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StockOutRecord record = new StockOutRecord();
                    record.setStockOutId(rs.getString("stock_out_id"));
                    record.setDrugId(rs.getString("drug_id"));
                    record.setQuantity(rs.getInt("quantity"));
                    record.setPurpose(rs.getString("purpose"));
                    record.setRelatedId(rs.getString("related_id"));
                    record.setStockOutDate(rs.getTimestamp("stock_out_date"));
                    record.setHandler(rs.getString("handler"));
                    record.setReceiver(rs.getString("receiver"));
                    record.setNotes(rs.getString("notes"));
                    list.add(record);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("查询出库记录失败：" + e.getMessage());
        }
        return list;
    }
}