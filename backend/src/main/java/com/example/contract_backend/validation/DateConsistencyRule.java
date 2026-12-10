package com.example.contract_backend.validation;

import com.example.contract_backend.model.Contract;
import com.example.contract_backend.model.PaymentTerm;
import com.example.contract_backend.model.Severity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DateConsistencyRule implements ValidationRule {

    @Override
    public List<Finding> check(Contract c) {
        List<Finding> out = new ArrayList<>();

        if (c.getEffectiveDate() != null && c.getEndDate() != null
                && !c.getEndDate().isAfter(c.getEffectiveDate())) {
            out.add(new Finding("END_BEFORE_START", Severity.ERROR,
                    "End date " + c.getEndDate() + " is not after effective date " + c.getEffectiveDate() + ".", "endDate"));
        }

        if (c.getRenewalDate() != null) {
            if (c.getEffectiveDate() != null && c.getRenewalDate().isBefore(c.getEffectiveDate())) {
                out.add(new Finding("RENEWAL_BEFORE_START", Severity.ERROR,
                        "Renewal date is before the effective date.", "renewalDate"));
            }
            if (c.getEndDate() != null && c.getRenewalDate().isAfter(c.getEndDate())) {
                out.add(new Finding("RENEWAL_AFTER_END", Severity.WARNING,
                        "Renewal date is after the end date.", "renewalDate"));
            }
        }

        for (PaymentTerm p : c.getPaymentTerms()) {
            if (p.getDueDate() == null) continue;
            if (c.getEffectiveDate() != null && p.getDueDate().isBefore(c.getEffectiveDate())) {
                out.add(new Finding("PAYMENT_BEFORE_START", Severity.ERROR,
                        "Payment '" + p.getDescription() + "' is due " + p.getDueDate() + ", before the contract starts.", "paymentTerms"));
            }
            if (c.getEndDate() != null && p.getDueDate().isAfter(c.getEndDate())) {
                out.add(new Finding("PAYMENT_AFTER_END", Severity.WARNING,
                        "Payment '" + p.getDescription() + "' is due " + p.getDueDate() + ", after the contract ends.", "paymentTerms"));
            }
        }
        return out;
    }
}
