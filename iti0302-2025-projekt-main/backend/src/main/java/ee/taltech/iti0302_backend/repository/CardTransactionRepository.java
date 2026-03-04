package ee.taltech.iti0302_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ee.taltech.iti0302_backend.model.CardTransaction;

import java.util.UUID;
public interface CardTransactionRepository extends JpaRepository<CardTransaction, UUID> {
    
}
