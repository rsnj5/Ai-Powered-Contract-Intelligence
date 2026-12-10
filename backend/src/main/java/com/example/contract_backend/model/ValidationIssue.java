package com.example.contract_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "validation_issues")
@Getter
@Setter
public class ValidationIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contract_id")
    @JsonIgnore
    private Contract contract;

    @Column(nullable = false)
    private String code;            // e.g. MISSING_END_DATE

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(columnDefinition = "text", nullable = false)
    private String message;

    private String field;           // which field it relates to
    private boolean resolved = false;
}
