package md.impact.ecommerce.services;

import md.impact.ecommerce.repositories.RefreshTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RefreshTokenCleanupService {
    private  final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenCleanupService(
            RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpired(){
    refreshTokenRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }


}
