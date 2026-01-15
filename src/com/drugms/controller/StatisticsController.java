package com.drugms.controller;

import com.drugms.service.StatisticsService;
import com.drugms.service.impl.StatisticsServiceImpl;

import java.util.List;
import java.util.Map;

public class StatisticsController {
    private StatisticsService statisticsService = new StatisticsServiceImpl();

    // 原有基础列表查询（保留）
    public List<Map<String, Object>> getDrugStatistics() {
        return statisticsService.getDrugStatistics();
    }

    public List<Map<String, Object>> getInventoryStatistics() {
        return statisticsService.getInventoryStatistics();
    }

    public List<Map<String, Object>> getDistributionStatistics() {
        return statisticsService.getDistributionStatistics();
    }

    public List<Map<String, Object>> getMedicationStatistics() {
        return statisticsService.getMedicationStatistics();
    }

    // 新增：聚合统计方法（核心）
    public int getInventoryTotal() {
        return statisticsService.getInventoryTotal();
    }

    public Map<String, Integer> getDistributionCountByDrug() {
        return statisticsService.getDistributionCountByDrug();
    }

    public Map<String, Double> getMedicationTotalByDrug() {
        return statisticsService.getMedicationTotalByDrug();
    }

    public List<String> getLowStockDrugs() {
        return statisticsService.getLowStockDrugs();
    }
}