package com.example.contract_backend.validation;

import com.example.contract_backend.model.Contract;
import com.example.contract_backend.model.PaymentTerm;
import com.example.contract_backend.model.RevenueShare;
import com.example.contract_backend.model.Severity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class PaymentTermsRule implements ValidationRule {

    private static final Set<String> ISO_CURRENCIES = Set.of(
            "USD", "EUR", "GBP", "INR", "JPY", "CAD", "AUD", "CHF", "CNY", "SGD", "AED");

    @Override
    public List<Finding> check(Contract c) {
        List<Finding> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (PaymentTerm p : c.getPaymentTerms()) {
            String label = "'" + p.getDescription() + "'";

            if (p.getAmount() == null) {
                out.add(new Finding("PAYMENT_NO_AMOUNT", Severity.ERROR, "Payment " + label + " has no amount.", "paymentTerms"));
            } else if (p.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                out.add(new Finding("PAYMENT_NON_POSITIVE", Severity.ERROR, "Payment " + label + " has a non-positive amount.", "paymentTerms"));
            }

            if (p.getCurrency() == null || p.getCurrency().isBlank()) {
                if (p.getAmount() != null) {
                    out.add(new Finding("PAYMENT_NO_CURRENCY", Severity.ERROR, "Payment " + label + " has no currency.", "paymentTerms"));
                }
            } else if (!ISO_CURRENCIES.contains(p.getCurrency().toUpperCase())) {
                out.add(new Finding("PAYMENT_UNKNOWN_CURRENCY", Severity.WARNING,
                        "Currency '" + p.getCurrency() + "' on " + label + " is not in the supported list.", "paymentTerms"));
            }

            if (p.getFrequency() == null) {
                out.add(new Finding("PAYMENT_NO_FREQUENCY", Severity.WARNING, "Payment " + label + " has no frequency.", "paymentTerms"));
            }

            String key = (p.getDescription() + "|" + p.getAmount() + "|" + p.getCurrency() + "|" + p.getFrequency()).toLowerCase();
            if (!seen.add(key)) {
                out.add(new Finding("DUPLICATE_PAYMENT", Severity.WARNING, "Payment " + label + " appears more than once.", "paymentTerms"));
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (RevenueShare r : c.getRevenueShares()) {
            if (r.getPercentage() == null) {
                out.add(new Finding("SHARE_NO_PERCENTAGE", Severity.ERROR, "Revenue share for " + r.getParty() + " has no percentage.", "revenueShares"));
                continue;
            }
            if (r.getPercentage().compareTo(BigDecimal.ZERO) <= 0 || r.getPercentage().compareTo(new BigDecimal("100")) > 0) {
                out.add(new Finding("SHARE_OUT_OF_RANGE", Severity.ERROR,
                        "Revenue share for " + r.getParty() + " is " + r.getPercentage() + "%, which is outside 0-100.", "revenueShares"));
            }
            if (r.getBasis() == null || r.getBasis().isBlank()) {
                out.add(new Finding("SHARE_NO_BASIS", Severity.WARNING,
                        "Revenue share for " + r.getParty() + " does not say what it is calculated on.", "revenueShares"));
            }
            total = total.add(r.getPercentage());
        }
        if (total.compareTo(new BigDecimal("100")) > 0) {
            out.add(new Finding("SHARES_EXCEED_100", Severity.ERROR,
                    "Revenue shares add up to " + total + "%, which exceeds 100%.", "revenueShares"));
        }
        return out;
    }
}
