package com.drugms.model;

import java.util.Date;

public class StockInRecord {
    private String stockInId; // 入库ID（主键）
    private String drugId; // 药品ID
    private int quantity; // 入库数量
    private String batchNumber; // 批次号
    private Date stockInDate; // 入库时间
    private String handler; // 经手人
    private String notes; // 备注

    // 空构造
    public StockInRecord() {
    }

    // 全参构造
    public StockInRecord(String stockInId, String drugId, int quantity, String batchNumber, Date stockInDate,
            String handler, String notes) {
        this.stockInId = stockInId;
        this.drugId = drugId;
        this.quantity = quantity;
        this.batchNumber = batchNumber;
        this.stockInDate = stockInDate;
        this.handler = handler;
        this.notes = notes;
    }

    // getter/setter
    public String getStockInId() {
        return stockInId;
    }

    public void setStockInId(String stockInId) {
        this.stockInId = stockInId;
    }

    public String getDrugId() {
        return drugId;
    }

    public void setDrugId(String drugId) {
        this.drugId = drugId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public Date getStockInDate() {
        return stockInDate;
    }

    public void setStockInDate(Date stockInDate) {
        this.stockInDate = stockInDate;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}