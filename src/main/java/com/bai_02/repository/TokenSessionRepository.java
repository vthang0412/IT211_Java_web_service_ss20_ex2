package com.bai_02.repository;

import com.bai_02.entity.Account;
import com.bai_02.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    List<TokenSession> findByAccount(Account account);
    Optional<TokenSession> findByRefreshTokenValue(String token);
}