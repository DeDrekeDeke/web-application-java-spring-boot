package ee.taltech.iti0302_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;


import ee.taltech.iti0302_backend.model.InventoryItem;
import ee.taltech.iti0302_backend.model.User;

import java.util.UUID;
import java.util.Optional;
import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID> {
    Optional<InventoryItem> findByUserAndCardName(User user, String cardName);
    List<InventoryItem> findByUserAndCardType(User user, String cardType);
}
