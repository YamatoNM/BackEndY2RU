package md.impact.ecommerce.repositories;

import io.lettuce.core.dynamic.annotation.Param;
import md.impact.ecommerce.entities.RefreshToken;

import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

  @Modifying(clearAutomatically = true)
@Query("update RefreshToken t set t.revoked = true where t.familyId= :familyId")
            int revokeFamily(@Param("familyId") UUID familyId);

    void deleteByExpiresAtBefore(LocalDateTime cutoff);


    void save(RefreshToken refreshToken);
}
