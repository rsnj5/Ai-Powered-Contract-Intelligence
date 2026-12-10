package com.example.contract_backend.validation;

import com.example.contract_backend.model.Contract;
import com.example.contract_backend.model.Severity;
import com.example.contract_backend.model.ValidationIssue;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ValidationService {

    private final List<ValidationRule> rules;

    public ValidationService(List<ValidationRule> rules) {
        this.rules = rules;
    }

    /** Replaces the contract's unresolved issues with a fresh run. Caller saves the contract. */
    public void validate(Contract contract) {
        contract.getValidationIssues().removeIf(i -> !i.isResolved());

        for (ValidationRule rule : rules) {
            for (Finding f : rule.check(contract)) {
                ValidationIssue issue = new ValidationIssue();
                issue.setContract(contract);
                issue.setCode(f.code());
                issue.setSeverity(f.severity());
                issue.setMessage(f.message());
                issue.setField(f.field());
                contract.getValidationIssues().add(issue);
            }
        }
    }

    public boolean hasBlockingErrors(Contract contract) {
        return contract.getValidationIssues().stream()
                .anyMatch(i -> !i.isResolved() && i.getSeverity() == Severity.ERROR);
    }
}
