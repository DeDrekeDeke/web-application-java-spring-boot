package ee.taltech.iti0302_backend.service;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Collections;
import java.util.Random;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import ee.taltech.iti0302_backend.model.*;
import ee.taltech.iti0302_backend.repository.*;
import ee.taltech.iti0302_backend.exception.CardOpenErrorException;
import ee.taltech.iti0302_backend.exception.CardTypeNotFoundException;
import ee.taltech.iti0302_backend.exception.NotEnoughCurrencyException;
import ee.taltech.iti0302_backend.mapper.CardPackTransactionMapper;
import jakarta.transaction.Transactional;
import ee.taltech.iti0302_backend.payload.BalanceUpdate;
import ee.taltech.iti0302_backend.payload.CardPackTransactionDto;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CardPackService {
    private static final Map<String, Integer> pricesOfCardPacks = Map.of(
        "Teachers", 400, 
        "Basketball", 400, 
        "Christmas", 400, 
        "Taltech", 0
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
    private static List<Character> rarityTable = new ArrayList<>();
    private static Random random = new Random();
    private static void generateTable() {
        for (int i = 0; i < 60; i++) {
            rarityTable.add('C');
        }
        for (int i = 0; i < 20; i++) {
            rarityTable.add('U');
        }
        for (int i = 0; i < 15; i++) {
            rarityTable.add('R');
        }
        for (int i = 0; i < 4; i++) {
            rarityTable.add('E');
        }
        for (int i = 0; i < 1; i++) {
            rarityTable.add('L');
        }
        Collections.shuffle(rarityTable);
    }
    private static Character randomRarity() {
        if (rarityTable.isEmpty()) {
            generateTable();
        }
        int index = random.nextInt(100);
        return rarityTable.get(index);
    }
    private static List<String> openRandomCards(String type, int amountToGenerate) {
        List<String> cards = cardsCatalogue.get(type);
        List<String> outcome = new ArrayList<>();
        for (int i = 0; i < amountToGenerate; i++) {
            Character rarity = randomRarity();
            List<String> selectedCards = new ArrayList<>();
            for (String card : cards) {
                if (card.length() <= type.length()+1) {
                    continue;
                }
                if (card.charAt(type.length()+1) == rarity) {
                    selectedCards.add(card);
                }
            }
            if (selectedCards.isEmpty()) {
                throw new CardOpenErrorException("Card opening had an error");
            }
            int index = random.nextInt(selectedCards.size());
            outcome.add(selectedCards.get(index));
        }
        return outcome;
    }

    private final UserRepository userRepository;
    private final CardPackTransactionMapper cardPackTransactionMapper;
    private final CardPackTransactionRepository cardPackTransactionRepository;
    private final InventoryItemRepository inventoryRepository;

    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public CardPackTransactionDto openCardPack(String type) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        if (!cardsCatalogue.containsKey(type)) {
            throw new CardTypeNotFoundException("That card pack type does not exist " + type);
        }   
        int price = pricesOfCardPacks.get(type);
        if (userRepository.getBalanceByUserId(user.getId())-price < 0) {
            throw new NotEnoughCurrencyException("User does not have enough balance to buy card pack " + type);
        }
        List<String> outcome = openRandomCards(type, 3);
        CardPackTransaction cardPackTransaction = new CardPackTransaction();
        cardPackTransaction.setUser(user);
        cardPackTransaction.setType(type);
        cardPackTransaction.setOutcome(outcome);
        cardPackTransaction.setValue(price);
        messagingTemplate.convertAndSendToUser(user.getUsername(),"/queue/balance", new BalanceUpdate(Long.valueOf(-price), true));
        for (String cardName : outcome) {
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
            inventoryItem.setQuantity(inventoryItem.getQuantity()+1);
            inventoryRepository.save(inventoryItem);
        }
        return cardPackTransactionMapper.toDto(cardPackTransactionRepository.save(cardPackTransaction));
    }
}
