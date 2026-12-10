package com.example.contract_backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExtractionResult(
        @JsonProperty("contract_title") String contractTitle,
        List<String> parties,
        @JsonProperty("effective_date") LocalDate effectiveDate,
        @JsonProperty("end_date") LocalDate endDate,
        @JsonProperty("renewal_date") LocalDate renewalDate,
        @JsonProperty("auto_renew") Boolean autoRenew,
        @JsonProperty("payment_terms") List<PaymentTermDto> paymentTerms,
        @JsonProperty("revenue_shares") List<RevenueShareDto> revenueShares,
        @JsonProperty("missing_fields") List<String> missingFields,
        Double confidence
) {
    public ExtractionResult {
        parties = parties == null ? new ArrayList<>() : parties;
        paymentTerms = paymentTerms == null ? new ArrayList<>() : paymentTerms;
        revenueShares = revenueShares == null ? new ArrayList<>() : revenueShares;
        missingFields = missingFields == null ? new ArrayList<>() : missingFields;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PaymentTermDto(
            String description,
            BigDecimal amount,
            String currency,
            String frequency,
            @JsonProperty("due_date") LocalDate dueDate,
            String evidence
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RevenueShareDto(
            String party,
            BigDecimal percentage,
            String basis,
            String evidence
    ) {}
}
