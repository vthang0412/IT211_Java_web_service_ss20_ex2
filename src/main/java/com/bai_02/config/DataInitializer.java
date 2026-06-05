package com.bai_02.config;

import com.bai_02.entity.Account;
import com.bai_02.entity.Artwork;
import com.bai_02.entity.Role;
import com.bai_02.repository.AccountRepository;
import com.bai_02.repository.ArtworkRepository;
import com.bai_02.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
    }

    @Component
    public static class InitRunner implements CommandLineRunner {
        private final RoleRepository roleRepo;
        private final AccountRepository accountRepo;
        private final ArtworkRepository artworkRepo;
        private final PasswordEncoder encoder;

        public InitRunner(RoleRepository roleRepo, AccountRepository accountRepo, ArtworkRepository artworkRepo, PasswordEncoder encoder) {
            this.roleRepo = roleRepo;
            this.accountRepo = accountRepo;
            this.artworkRepo = artworkRepo;
            this.encoder = encoder;
        }

        @Override
        public void run(String... args) {
            Role adminRole = new Role(); adminRole.setRoleName("ROLE_ADMIN");
            Role artistRole = new Role(); artistRole.setRoleName("ROLE_ARTIST");
            roleRepo.save(adminRole);
            roleRepo.save(artistRole);

            Account admin = new Account();
            admin.setUsername("admin_user");
            admin.setPassword(encoder.encode("123"));
            admin.setActive(true);
            admin.setRoles(Set.of(adminRole));
            accountRepo.save(admin);

            Account artist = new Account();
            artist.setUsername("artist_user");
            artist.setPassword(encoder.encode("123"));
            artist.setActive(true);
            artist.setRoles(Set.of(artistRole));
            accountRepo.save(artist);

            Artwork art1 = new Artwork();
            art1.setTitle("Bình Minh Trên Biển");
            art1.setDescription("Tranh phong cảnh công khai");
            art1.setPublished(true);
            art1.setOwner(artist);
            artworkRepo.save(art1);

            Artwork art2 = new Artwork();
            art2.setTitle("Bí Mật Đêm Khuya");
            art2.setDescription("Tranh riêng tư của Artist này");
            art2.setPublished(false);
            art2.setOwner(artist);
            artworkRepo.save(art2);
        }
    }
}