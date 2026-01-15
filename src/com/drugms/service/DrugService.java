package com.drugms.service;

import com.drugms.model.Drug;
import java.util.List;

public interface DrugService {
    void addDrug(Drug drug);

    Drug getDrugById(String drugId);

    List<Drug> queryDrugs(String keyword);

    void updateDrug(Drug drug);

    void deleteDrug(String drugId);
}