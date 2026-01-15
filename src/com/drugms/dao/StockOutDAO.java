package com.drugms.dao;

import com.drugms.model.StockOutRecord;
import java.util.List;

public interface StockOutDAO {
    // 添加出库记录
    void addStockOutRecord(StockOutRecord record);

    // 按药品ID查询出库记录
    List<StockOutRecord> queryStockOutRecords(String drugId);
}