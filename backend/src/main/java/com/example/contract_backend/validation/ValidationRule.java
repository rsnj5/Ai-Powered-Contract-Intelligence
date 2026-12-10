package com.example.contract_backend.validation;

import com.example.contract_backend.model.Contract;

import java.util.List;

public interface ValidationRule {
    List<Finding> check(Contract contract);
}
