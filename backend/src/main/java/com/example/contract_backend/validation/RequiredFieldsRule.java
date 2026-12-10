package com.example.contract_backend.validation;

import com.example.contract_backend.model.Contract;
import com.example.contract_backend.model.Severity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RequiredFieldsRule implements ValidationRule {

    @Override
    public List<Finding> check(Contract c) {
        List<Finding> out = new ArrayList<>();

        if (c.getParties() == null || c.getParties().isBlank()) {
            out.add(new Finding("MISSING_PARTIES", Severity.ERROR, "No contracting parties were found.", "parties"));
        } else if (c.getParties().split(",").length < 2) {
            out.add(new Finding("SINGLE_PARTY", Severity.WARNING, "Only one party was extracted; expected at least two.", "parties"));
        }
        if (c.getEffectiveDate() == null) {
            out.add(new Finding("MISSING_EFFECTIVE_DATE", Severity.ERROR, "Effective date is missing.", "effectiveDate"));
        }
        if (c.getEndDate() == null && !Boolean.TRUE.equals(c.getAutoRenew())) {
            out.add(new Finding("MISSING_END_DATE", Severity.WARNING, "No end date and no auto-renewal; term length is unclear.", "endDate"));
        }
        if (c.getPaymentTerms().isEmpty() && c.getRevenueShares().isEmpty()) {
            out.add(new Finding("NO_PAYMENT_OBLIGATIONS", Severity.ERROR,
                    "No payment terms or revenue shares were extracted.", "paymentTerms"));
        }
        if (c.getConfidence() != null && c.getConfidence() < 0.7) {
            out.add(new Finding("LOW_CONFIDENCE", Severity.WARNING,
                    "Extraction confidence is " + c.getConfidence() + "; verify every field manually.", "confidence"));
        }
        return out;
    }
}
