package com.drugms.service.impl;

import com.drugms.dao.DrugDAO;
import com.drugms.dao.impl.DrugDAOImpl;
import com.drugms.model.Drug;
import com.drugms.service.DrugService;

import java.util.List;
import java.util.regex.Pattern;

public class DrugServiceImpl implements DrugService {
    private DrugDAO drugDAO = new DrugDAOImpl();
    private static final Pattern DRUG_ID_PATTERN = Pattern.compile("^D\\d{3}$");

    @Override
    public void addDrug(Drug drug) {
        validateDrug(drug);
        drugDAO.addDrug(drug);
    }

    @Override
    public Drug getDrugById(String drugId) {
        return drugDAO.getDrugById(drugId);
    }

    @Override
    public List<Drug> queryDrugs(String keyword) {
        return drugDAO.queryDrugs(keyword);
    }

    @Override
    public void updateDrug(Drug drug) {
        validateDrug(drug);
        drugDAO.updateDrug(drug);
    }

    @Override
    public void deleteDrug(String drugId) {
        drugDAO.deleteDrug(drugId);
    }

    private void validateDrug(Drug drug) {
        if (drug.getDrugId() == null || !DRUG_ID_PATTERN.matcher(drug.getDrugId()).matches()) {
            throw new IllegalArgumentException("药物编号格式错误，必须是D+3位数字");
        }
        if (drug.getDrugName() == null || drug.getDrugName().trim().isEmpty()) {
            throw new IllegalArgumentException("药物名称不能为空");
        }
        if (drug.getExpiryDate() == null) {
            throw new IllegalArgumentException("有效期不能为空");
        }
    }
}