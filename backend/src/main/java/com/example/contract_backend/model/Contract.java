package com.example.contract_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contracts")
@Getter
@Setter
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private String title;

    @Column(columnDefinition = "text")
    private String parties;

    private LocalDate effectiveDate;
    private LocalDate endDate;
    private LocalDate renewalDate;
    private Boolean autoRenew;

    private Double confidence;

    @Column(columnDefinition = "text")
    private String missingFields;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status = ContractStatus.EXTRACTED;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PaymentTerm> paymentTerms = new ArrayList<>();

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RevenueShare> revenueShares = new ArrayList<>();

        @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ValidationIssue> validationIssues = new ArrayList<>();
}
