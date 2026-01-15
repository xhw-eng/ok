package com.drugms.model;

import java.util.Date;

public class StockOutRecord {
    private String stockOutId; // 出库ID（主键）
    private String drugId; // 药品ID
    private int quantity; // 出库数量
    private String purpose; // 出库用途
    private String relatedId; // 关联ID（如分配记录ID）
    private Date stockOutDate; // 出库时间
    private String handler; // 经手人
    private String receiver; // 接收人
    private String notes; // 备注

    // 空构造
    public StockOutRecord() {
    }

    // 全参构造
    public StockOutRecord(String stockOutId, String drugId, int quantity, String purpose, String relatedId,
            Date stockOutDate, String handler, String receiver, String notes) {
        this.stockOutId = stockOutId;
        this.drugId = drugId;
        this.quantity = quantity;
        this.purpose = purpose;
        this.relatedId = relatedId;
        this.stockOutDate = stockOutDate;
        this.handler = handler;
        this.receiver = receiver;
        this.notes = notes;
    }

    // getter/setter
    public String getStockOutId() {
        return stockOutId;
    }

    public void setStockOutId(String stockOutId) {
        this.stockOutId = stockOutId;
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

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }

    public Date getStockOutDate() {
        return stockOutDate;
    }

    public void setStockOutDate(Date stockOutDate) {
        this.stockOutDate = stockOutDate;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}