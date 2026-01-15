package com.drugms.service;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    // 基础列表查询（保留原有）
    List<Map<String, Object>> getDrugStatistics();

    List<Map<String, Object>> getInventoryStatistics();

    List<Map<String, Object>> getDistributionStatistics();

    List<Map<String, Object>> getMedicationStatistics();

    // 新增：聚合统计方法（核心）
    int getInventoryTotal(); // 库存总量

    Map<String, Integer> getDistributionCountByDrug(); // 各药品分配次数

    Map<String, Double> getMedicationTotalByDrug(); // 各药品用药总量

    List<String> getLowStockDrugs(); // 低库存药品预警
}