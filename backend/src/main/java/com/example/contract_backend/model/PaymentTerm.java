package com.example.contract_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payment_terms")
@Getter
@Setter
public class PaymentTerm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    @JsonIgnore
    private Contract contract;

    @Column(columnDefinition = "text")
    private String description;

    @Column(precision = 18, scale = 2)
    private BigDecimal amount;

    private String currency;
    private String frequency;
    private LocalDate dueDate;

    @Column(columnDefinition = "text")
    private String evidence;
}
