package com.bai_02.entity;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String refreshTokenValue;
    private boolean isRevoked;
    private boolean isExpired;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
}
