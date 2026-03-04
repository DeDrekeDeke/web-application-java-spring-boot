package ee.taltech.iti0302_backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ee.taltech.iti0302_backend.model.RecoveryToken;

import java.util.UUID;

public interface RecoveryTokenRepository extends JpaRepository<RecoveryToken, UUID>{
    Optional<RecoveryToken> findByToken(String token);
}
