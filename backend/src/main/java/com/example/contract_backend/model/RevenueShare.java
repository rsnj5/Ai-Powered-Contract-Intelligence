package com.example.contract_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "revenue_shares")
@Getter
@Setter
public class RevenueShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    @JsonIgnore
    private Contract contract;

    private String party;

    @Column(precision = 7, scale = 3)
    private BigDecimal percentage;

    private String basis;

    @Column(columnDefinition = "text")
    private String evidence;
}
