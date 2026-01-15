package com.drugms.service.impl;

import com.drugms.dao.DrugDAO;
import com.drugms.dao.InventoryDAO;
import com.drugms.dao.DistributionDAO;
import com.drugms.dao.MedicationRecordDAO;
import com.drugms.dao.impl.DrugDAOImpl;
import com.drugms.dao.impl.InventoryDAOImpl;
import com.drugms.dao.impl.DistributionDAOImpl;
import com.drugms.dao.impl.MedicationRecordDAOImpl;
import com.drugms.model.Drug;
import com.drugms.model.Inventory;
import com.drugms.model.Distribution;
import com.drugms.model.MedicationRecord;
import com.drugms.service.StatisticsService;
import com.drugms.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class StatisticsServiceImpl implements StatisticsService {
    private DrugDAO drugDAO = new DrugDAOImpl();
    private InventoryDAO inventoryDAO = new InventoryDAOImpl();
    private DistributionDAO distributionDAO = new DistributionDAOImpl();
    private MedicationRecordDAO medicationRecordDAO = new MedicationRecordDAOImpl();

    // ========== 原有基础列表查询（保留） ==========
    @Override
    public List<Map<String, Object>> getDrugStatistics() {
        List<Drug> drugs = drugDAO.queryDrugs("");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Drug drug : drugs) {
            Map<String, Object> map = new HashMap<>();
            map.put("drugId", drug.getDrugId());
            map.put("drugName", drug.getDrugName());
            map.put("specification", drug.getSpecification());
            map.put("manufacturer", drug.getManufacturer());
            map.put("batchNumber", drug.getBatchNumber());
            map.put("expiryDate", drug.getExpiryDate());
            map.put("projectId", drug.getProjectId());
            map.put("description", drug.getDescription());
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getInventoryStatistics() {
        List<Inventory> inventories = inventoryDAO.queryInventories("");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Inventory inventory : inventories) {
            Map<String, Object> map = new HashMap<>();
            map.put("inventoryId", inventory.getInventoryId());
            map.put("drugId", inventory.getDrugId());
            map.put("quantity", inventory.getQuantity());
            map.put("warehouse", inventory.getWarehouse());
            map.put("minStock", inventory.getMinStock());
            map.put("lastUpdated", inventory.getLastUpdated());
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getDistributionStatistics() {
        List<Distribution> distributions = distributionDAO.queryDistributions("");
        List<Map<String, Object>> result = new ArrayList<>();
        for (Distribution distribution : distributions) {
            Map<String, Object> map = new HashMap<>();
            map.put("distributionId", distribution.getDistributionId());
            map.put("drugId", distribution.getDrugId());
            map.put("subjectId", distribution.getSubjectId());
            map.put("quantity", distribution.getQuantity());
            map.put("distributeDate", distribution.getDistributeDate());
            map.put("planDosage", distribution.getPlanDosage());
            map.put("planFrequency", distribution.getPlanFrequency());
            map.put("planDuration", distribution.getPlanDuration());
            map.put("researcherId", distribution.getResearcherId());
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getMedicationStatistics() {
        List<MedicationRecord> records = medicationRecordDAO.queryMedicationRecords("");
        List<Map<String, Object>> result = new ArrayList<>();
        for (MedicationRecord record : records) {
            Map<String, Object> map = new HashMap<>();
            map.put("recordId", record.getRecordId());
            map.put("distributionId", record.getDistributionId());
            map.put("takeDate", record.getTakeDate());
            map.put("dosage", record.getDosage());
            map.put("batchNumber", record.getBatchNumber());
            map.put("operator", record.getOperator());
            map.put("reaction", record.getReaction());
            result.add(map);
        }
        return result;
    }

    // ========== 新增：聚合统计方法（核心） ==========
    // 统计库存总量
    @Override
    public int getInventoryTotal() {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM inventory"; // 空值返回0
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 统计各药品分配次数
    @Override
    public Map<String, Integer> getDistributionCountByDrug() {
        Map<String, Integer> result = new HashMap<>();
        String sql = "SELECT drug_id, COUNT(*) FROM distribution_records GROUP BY drug_id";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // 统计各药品用药总量
    @Override
    public Map<String, Double> getMedicationTotalByDrug() {
        Map<String, Double> result = new HashMap<>();
        String sql = "SELECT d.drug_id, COALESCE(SUM(m.dosage), 0) " +
                "FROM medication_records m LEFT JOIN distribution_records d ON m.distribution_id=d.distribution_id " +
                "GROUP BY d.drug_id";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String drugId = rs.getString(1);
                if (drugId != null) {
                    result.put(drugId, rs.getDouble(2));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // 低库存药品预警（quantity < minStock）
    @Override
    public List<String> getLowStockDrugs() {
        List<String> result = new ArrayList<>();
        String sql = "SELECT drug_id FROM inventory WHERE quantity < minStock";
        try (Connection conn = DBUtil.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}