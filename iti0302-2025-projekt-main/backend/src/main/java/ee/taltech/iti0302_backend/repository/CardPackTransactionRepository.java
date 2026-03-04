package ee.taltech.iti0302_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ee.taltech.iti0302_backend.model.CardPackTransaction;

import java.util.UUID;
public interface CardPackTransactionRepository extends JpaRepository<CardPackTransaction, UUID> {
    
}
