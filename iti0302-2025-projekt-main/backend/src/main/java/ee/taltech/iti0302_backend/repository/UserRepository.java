package ee.taltech.iti0302_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ee.taltech.iti0302_backend.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.bets b LEFT JOIN FETCH b.topic WHERE u.username = :username")
    Optional<User> findByUsernameWithBetsAndTopics(String username);

    @Query("""
    SELECT
        COALESCE((
            SELECT COALESCE(SUM(
                CASE
                    WHEN b.outcome = t.outcome AND t.outcome IS NOT NULL THEN (
                        FLOOR(b.amount * (
                            CASE
                                WHEN b.outcome = true THEN (
                                    (1.0 * COALESCE((SELECT SUM(b3.amount) FROM Bet b3 WHERE b3.topic.id = t.id), 0)) /
                                    NULLIF((SELECT SUM(b4.amount) FROM Bet b4 WHERE b4.topic.id = t.id AND b4.outcome = true), 0)
                                )
                                WHEN b.outcome = false THEN (
                                    (1.0 * COALESCE((SELECT SUM(b3.amount) FROM Bet b3 WHERE b3.topic.id = t.id), 0)) /
                                    NULLIF((SELECT SUM(b4.amount) FROM Bet b4 WHERE b4.topic.id = t.id AND b4.outcome = false), 0)
                                )
                                ELSE 1.0
                            END
                        ))
                        -
                        GREATEST(b.amount - (
                            1000 - COALESCE((
                                SELECT SUM(b2.amount)
                                FROM Bet b2
                                WHERE b2.user.id = :userId
                                AND FUNCTION('DATE', b2.createdAt) = FUNCTION('DATE', b.createdAt)
                                AND b2.createdAt < b.createdAt
                            ), 0)
                        ), 0)
                    )
                    ELSE (
                        0 -
                        GREATEST(b.amount - (
                            1000 - COALESCE((
                                SELECT SUM(b2.amount)
                                FROM Bet b2
                                WHERE b2.user.id = :userId
                                AND FUNCTION('DATE', b2.createdAt) = FUNCTION('DATE', b.createdAt)
                                AND b2.createdAt < b.createdAt
                            ), 0)
                        ), 0)
                    )
                END
            ), 0)
            FROM Bet b
            JOIN b.topic t
            WHERE b.user.id = :userId
        ), 0)

        + COALESCE((
            SELECT SUM(ct.value)
            FROM CardTransaction ct
            WHERE ct.user.id = :userId
        ), 0)

        - COALESCE((
            SELECT SUM(cpt.value)
            FROM CardPackTransaction cpt
            WHERE cpt.user.id = :userId
        ), 0)
    """)
    int getBalanceByUserId(@Param("userId") UUID userId);

    @Query("""
                   SELECT GREATEST(1000 - COALESCE((
                   SELECT SUM(b.amount)
                   FROM Bet b
                   WHERE b.user.id = :userId
                   AND FUNCTION('DATE', b.createdAt) = CURRENT_DATE
                   ), 0), 0)
            """)
    int getFreeAmountPerTodayByUserId(@Param("userId") UUID userId);

}