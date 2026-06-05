package com.bai_02.service;

import com.bai_02.entity.Account;
import com.bai_02.entity.Artwork;
import com.bai_02.dto.ArtworkDTO;
import com.bai_02.repository.AccountRepository;
import com.bai_02.repository.ArtworkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtworkService {

    @Autowired
    private ArtworkRepository artworkRepository;
    @Autowired
    private AccountRepository accountRepository;

    public List<ArtworkDTO> getArtworks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        Account currentUser = accountRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản đăng nhập"));

        List<String> authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        boolean isAdmin = authorities.contains("ROLE_ADMIN");

        List<Artwork> allArtworks = artworkRepository.findAll();

        return allArtworks.stream()
                .filter(artwork -> {
                    if (isAdmin) {
                        return true;
                    } else {
                        return artwork.isPublished() || artwork.getOwner().getId().equals(currentUser.getId());
                    }
                })
                .map(artwork -> new ArtworkDTO(
                        artwork.getId(),
                        artwork.getTitle(),
                        artwork.getDescription(),
                        artwork.isPublished()
                ))
                .toList();
    }
}