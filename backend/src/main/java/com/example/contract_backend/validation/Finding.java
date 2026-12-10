package com.example.contract_backend.validation;

import com.example.contract_backend.model.Severity;

public record Finding(String code, Severity severity, String message, String field) {}
