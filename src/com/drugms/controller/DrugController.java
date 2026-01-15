package com.drugms.controller;

import com.drugms.model.Drug;
import com.drugms.service.DrugService;
import com.drugms.service.impl.DrugServiceImpl;

import java.util.List;

public class DrugController {
    private DrugService drugService = new DrugServiceImpl();

    public void addDrug(Drug drug) {
        drugService.addDrug(drug);
    }

    public Drug getDrugById(String drugId) {
        return drugService.getDrugById(drugId);
    }

    public List<Drug> queryDrugs(String keyword) {
        return drugService.queryDrugs(keyword);
    }

    public void updateDrug(Drug drug) {
        drugService.updateDrug(drug);
    }

    public void deleteDrug(String drugId) {
        drugService.deleteDrug(drugId);
    }
}