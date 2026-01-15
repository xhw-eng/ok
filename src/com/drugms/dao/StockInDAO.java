package com.drugms.dao;

import com.drugms.model.StockInRecord;
import java.util.List;

public interface StockInDAO {
    // 添加入库记录
    void addStockInRecord(StockInRecord record);

    // 按药品ID查询入库记录
    List<StockInRecord> queryStockInRecords(String drugId);
}