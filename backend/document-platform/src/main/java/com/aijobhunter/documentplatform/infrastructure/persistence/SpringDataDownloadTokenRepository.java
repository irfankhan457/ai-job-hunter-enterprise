package com.aijobhunter.documentplatform.infrastructure.persistence;

import com.aijobhunter.documentplatform.domain.model.DownloadToken;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDownloadTokenRepository extends JpaRepository<DownloadToken, UUID> {

    Optional<DownloadToken> findByTokenHash(String tokenHash);
}
