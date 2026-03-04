package ee.taltech.iti0302_backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import ee.taltech.iti0302_backend.model.*;
import ee.taltech.iti0302_backend.repository.*;
import jakarta.transaction.Transactional;
import ee.taltech.iti0302_backend.exception.CardNotFoundException;
import ee.taltech.iti0302_backend.exception.CardTypeNotFoundException;
import ee.taltech.iti0302_backend.exception.InventoryItemEmptyQuantitySellException;
import ee.taltech.iti0302_backend.mapper.InventoryItemMapper;
import ee.taltech.iti0302_backend.payload.BalanceUpdate;
import ee.taltech.iti0302_backend.payload.InventoryItemDto;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class InventoryItemService {
    private static final Map<String, Integer> pricesOfRarities = Map.of(
        "L", 800, 
        "E", 400, 
        "R", 200, 
        "U", 100,
        "C", 50
    );
    private static final Map<String, List<String>> cardsCatalogue = Map.of(
        "Teachers", List.of(
            "Teachers-C-AgoLuberg",
            "Teachers-C-TanelTammet",
            "Teachers-C-JaanPenjam",
            "Teachers-C-MohammadTariqMeeran",
            "Teachers-U-AgoLuberg",
            "Teachers-U-TanelTammet",
            "Teachers-U-JaanPenjam",
            "Teachers-U-MohammadTariqMeeran",
            "Teachers-R-AgoLuberg",
            "Teachers-R-TanelTammet",
            "Teachers-R-JaanPenjam",
            "Teachers-R-MohammadTariqMeeran",
            "Teachers-E-AgoLuberg",
            "Teachers-E-TanelTammet",
            "Teachers-E-JaanPenjam",
            "Teachers-E-MohammadTariqMeeran",
            "Teachers-L-AgoLuberg",
            "Teachers-L-TanelTammet",
            "Teachers-L-JaanPenjam",
            "Teachers-L-MohammadTariqMeeran"
        ), 
        "Basketball", List.of(
            "Basketball-R-Andre",
            "Basketball-C-Arop",
            "Basketball-R-Jurgens",
            "Basketball-U-Jurkatamm",
            "Basketball-U-Killing",
            "Basketball-E-Kitsing",
            "Basketball-L-Metsalu",
            "Basketball-C-Pehka",
            "Basketball-E-Post",
            "Basketball-C-Tassa",
            "Basketball-U-Valb",
            "Basketball-R-Varrak"
        ), 
        "Christmas", List.of(
            "Christmas-C-Taltech",
            "Christmas-C-Spordiklubi",
            "Christmas-U-Tipikas",
            "Christmas-U-Voll",
            "Christmas-R-Kitsing",
            "Christmas-R-Tux",
            "Christmas-E-Luberg",
            "Christmas-L-Land"
        ), 
        "Taltech", List.of(
            "Taltech-C-Loodusteaduskond",
            "Taltech-C-Majandusteaduskond",
            "Taltech-U-Mereakadeemia",
            "Taltech-R-Inseneeriateaduskond",
            "Taltech-R-Taltech",
            "Taltech-E-Tux",
            "Taltech-E-IT",
            "Taltech-L-Tipikas"
        ));

    private String getType(String cardName) {
        StringBuilder typeBuilder = new StringBuilder();
        for (char c : cardName.toCharArray()) {
            if (c == '-') {
                break;
            }
            typeBuilder.append(c);
        }
        return typeBuilder.toString();
    }
    private String getRarity(String cardName) {
        StringBuilder typeBuilder = new StringBuilder();
        Boolean flag = false;
        for (char c : cardName.toCharArray()) {
            if (c == '-' && Boolean.TRUE.equals(flag)) {
                break;
            }
            if (Boolean.TRUE.equals(flag)) {
                typeBuilder.append(c);
            }
            if (c == '-' && Boolean.TRUE.equals(!flag)) {
                flag = true;
            }
        }
        return typeBuilder.toString();
    }
    private final UserRepository userRepository;
    private final InventoryItemMapper inventoryItemMapper;
    private final InventoryItemRepository inventoryRepository;
    private final CardTransactionRepository cardTransactionRepository;

    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public InventoryItemDto sellCard(String cardName) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        String type = getType(cardName);
        if (!cardsCatalogue.containsKey(type)) {
            throw new CardTypeNotFoundException("That card pack type does not exist " + type);
        }   
        if (!cardsCatalogue.get(type).contains(cardName)) {
            throw new CardNotFoundException("That card name does not exist " + cardName);
        }
        String rarity = getRarity(cardName);
        Optional<InventoryItem> inventoryItemAnswer = inventoryRepository.findByUserAndCardName(user, cardName);
        InventoryItem inventoryItem;
        if (inventoryItemAnswer.isEmpty()) {
            inventoryItem = new InventoryItem();
            inventoryItem.setUser(user);
            inventoryItem.setCardType(type);
            inventoryItem.setCardName(cardName);
            inventoryItem.setQuantity(0);
        } else {
            inventoryItem = inventoryItemAnswer.get();
        }
        if (inventoryItem.getQuantity() <= 0) {
            throw new InventoryItemEmptyQuantitySellException("Not enough quantity to sell " + cardName);
        }
        inventoryItem.setQuantity(inventoryItem.getQuantity()-1);
        CardTransaction cardTransaction = new CardTransaction();
        cardTransaction.setUser(user);
        cardTransaction.setCardName(cardName);
        int value = pricesOfRarities.get(rarity);
        cardTransaction.setValue(value);

        messagingTemplate.convertAndSendToUser(user.getUsername(),"/queue/balance", new BalanceUpdate(Long.valueOf(value), true));

        cardTransactionRepository.save(cardTransaction);
        return inventoryItemMapper.toDto(inventoryItem);
    }
    @Transactional
    public List<InventoryItemDto> getInventoryItems(String type) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        if (!cardsCatalogue.containsKey(type)) {
            throw new CardTypeNotFoundException("That card pack type does not exist " + type);
        }   
        List<InventoryItem> inventory = inventoryRepository.findByUserAndCardType(user, type);
        List<InventoryItemDto> output = new ArrayList<>();
        for (InventoryItem x : inventory) {
            output.add(inventoryItemMapper.toDto(x));
        }
        return output;
    }
}
