package ee.taltech.iti0302_backend.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import ee.taltech.iti0302_backend.model.Bet;

import java.util.List;


public interface BetRepository extends JpaRepository<Bet, UUID>{

    List<Bet> findByTopicId(UUID topicId);
}
