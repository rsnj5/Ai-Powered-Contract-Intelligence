package com.example.contract_backend.service;

import com.example.contract_backend.dto.ExtractionResult;
import com.example.contract_backend.model.*;
import com.example.contract_backend.repository.ContractRepository;
import com.example.contract_backend.validation.ValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ContractService {

    private final ContractRepository repository;
    private final AiServiceClient aiClient;
    private final ValidationService validationService;

    public ContractService(ContractRepository repository, AiServiceClient aiClient,
                           ValidationService validationService) {
        this.repository = repository;
        this.aiClient = aiClient;
        this.validationService = validationService;
    }

    // No @Transactional: don't hold a DB connection during the slow AI call.
    public Contract uploadAndExtract(String fileName, byte[] pdfBytes) {
        ExtractionResult r = aiClient.extract(fileName, pdfBytes);

        Contract c = new Contract();
        c.setFileName(fileName);
        c.setTitle(r.contractTitle());
        c.setParties(String.join(", ", r.parties()));
        c.setEffectiveDate(r.effectiveDate());
        c.setEndDate(r.endDate());
        c.setRenewalDate(r.renewalDate());
        c.setAutoRenew(r.autoRenew());
        c.setConfidence(r.confidence());
        c.setMissingFields(String.join(", ", r.missingFields()));
        c.setStatus(ContractStatus.EXTRACTED);

        for (var p : r.paymentTerms()) {
            PaymentTerm pt = new PaymentTerm();
            pt.setContract(c);
            pt.setDescription(p.description());
            pt.setAmount(p.amount());
            pt.setCurrency(p.currency());
            pt.setFrequency(p.frequency());
            pt.setDueDate(p.dueDate());
            pt.setEvidence(p.evidence());
            c.getPaymentTerms().add(pt);
        }
        for (var s : r.revenueShares()) {
            RevenueShare rs = new RevenueShare();
            rs.setContract(c);
            rs.setParty(s.party());
            rs.setPercentage(s.percentage());
            rs.setBasis(s.basis());
            rs.setEvidence(s.evidence());
            c.getRevenueShares().add(rs);
        }

        validationService.validate(c);
        return repository.save(c);
    }

    @Transactional(readOnly = true)
    public List<Contract> list() {
        List<Contract> all = repository.findAll();
        all.forEach(this::initialize);
        return all;
    }

    @Transactional(readOnly = true)
    public Contract get(Long id) {
        Contract c = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Contract " + id + " not found"));
        initialize(c);
        return c;
    }

    @Transactional
    public Contract revalidate(Long id) {
        Contract c = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Contract " + id + " not found"));
        validationService.validate(c);
        initialize(c);
        return c;
    }

    private void initialize(Contract c) {
        c.getPaymentTerms().size();
        c.getRevenueShares().size();
        c.getValidationIssues().size();
    }
}
