package com.bai_02.service;

import com.bai_02.entity.Account;
import com.bai_02.entity.Role;
import com.bai_02.entity.TokenSession;
import com.bai_02.repository.AccountRepository;
import com.bai_02.repository.TokenSessionRepository;
import com.bai_02.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TokenSessionRepository tokenSessionRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public Map<String, String> login(String username, String password) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));

        if (!passwordEncoder.matches(password, account.getPassword())) {
            throw new RuntimeException("Mật khẩu không chính xác");
        }

        // DÙNG STREAM API: Chuyển Set<Role> sang List<String>
        List<String> roles = account.getRoles().stream()
                .map(Role::getRoleName)
                .toList();

        String accessToken = jwtUtil.generateAccessToken(account.getUsername(), roles);
        String refreshToken = jwtUtil.generateRefreshToken(account.getUsername());

        TokenSession session = new TokenSession();
        session.setRefreshTokenValue(refreshToken);
        session.setRevoked(false);
        session.setExpired(false);
        session.setAccount(account);
        tokenSessionRepository.save(session);

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    public Map<String, String> refresh(String refreshToken) {
        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Token không hợp lệ"));

        if (session.isRevoked() || !jwtUtil.isTokenValid(refreshToken)) {
            throw new RuntimeException("Token đã hết hạn hoặc bị thu hồi");
        }

        Account account = session.getAccount();
        List<String> roles = account.getRoles().stream()
                .map(Role::getRoleName)
                .toList();

        String newAccessToken = jwtUtil.generateAccessToken(account.getUsername(), roles);
        return Map.of("accessToken", newAccessToken, "refreshToken", refreshToken);
    }

    public void logout(String username) {
        Account account = accountRepository.findByUsername(username).orElseThrow();
        List<TokenSession> activeSessions = tokenSessionRepository.findByAccount(account);

        // DÙNG STREAM API: Duyệt tìm và thu hồi phiên làm việc
        activeSessions.stream()
                .filter(session -> !session.isRevoked())
                .forEach(session -> session.setRevoked(true));

        tokenSessionRepository.saveAll(activeSessions);
    }
}