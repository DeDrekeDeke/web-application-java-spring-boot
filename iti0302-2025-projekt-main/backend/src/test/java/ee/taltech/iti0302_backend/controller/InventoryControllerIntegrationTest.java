package ee.taltech.iti0302_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import ee.taltech.iti0302_backend.model.InventoryItem;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.request.LoginRequest;
import ee.taltech.iti0302_backend.payload.request.SignupRequest;
import ee.taltech.iti0302_backend.repository.InventoryItemRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("InventoryController Integration Tests")
@Transactional
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InventoryItemRepository inventoryItemRepository;

    private String token;
    private User testUser;

    @BeforeEach
    void setUp() throws Exception {
        inventoryItemRepository.deleteAll();
        userRepository.deleteAll();

        SignupRequest signup = new SignupRequest();
        signup.setUsername("testuser3");
        signup.setEmail("test@example.com");
        signup.setPassword("password123");

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signup)));

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser3");
        login.setPassword("password123");

        String response = mockMvc.perform(post("/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Extract token - handle both "token" and "accessToken" field names
        var jsonNode = objectMapper.readTree(response);
        token = jsonNode.get("token").asText();


        testUser = userRepository.findByUsername("testuser3").orElseThrow();

        // Add test inventory items
        InventoryItem item1 = new InventoryItem();
        item1.setUser(testUser);
        item1.setCardName("Teachers-C-AgoLuberg");
        item1.setCardType("Teachers");
        item1.setQuantity(5);
        inventoryItemRepository.save(item1);

        InventoryItem item2 = new InventoryItem();
        item2.setUser(testUser);
        item2.setCardName("Teachers-U-TanelTammet");
        item2.setCardType("Teachers");
        item2.setQuantity(3);
        inventoryItemRepository.save(item2);
    }

    @Test
    @DisplayName("GET /inventories/cards should return inventory items for valid type")
    void testGetInventoryItemsSuccess() throws Exception {
        mockMvc.perform(get("/inventories/cards?type=Teachers")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cardName").value("Teachers-C-AgoLuberg"))
                .andExpect(jsonPath("$[0].quantity").value(5))
                .andExpect(jsonPath("$[1].cardName").value("Teachers-U-TanelTammet"))
                .andExpect(jsonPath("$[1].quantity").value(3));
    }

    @Test
    @DisplayName("GET /inventories/cards should fail without authentication")
    void testGetInventoryItemsNoAuth() throws Exception {
        mockMvc.perform(get("/inventories/cards?type=Teachers"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /inventories/cards should return empty list for empty inventory")
    void testGetInventoryItemsEmpty() throws Exception {
        mockMvc.perform(get("/inventories/cards?type=Basketball")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /inventories/cards should fail with invalid type")
    void testGetInventoryItemsInvalidType() throws Exception {
        mockMvc.perform(get("/inventories/cards?type=InvalidType")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /inventories/cards/sell should sell card successfully")
    void testSellCardSuccess() throws Exception {
        InventoryItem initialItem = inventoryItemRepository
                .findByUserAndCardName(testUser, "Teachers-C-AgoLuberg")
                .orElseThrow();
        int initialQuantity = initialItem.getQuantity();

        mockMvc.perform(post("/inventories/cards/sell?cardname=Teachers-C-AgoLuberg")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardName").value("Teachers-C-AgoLuberg"));

        InventoryItem updatedItem = inventoryItemRepository
                .findByUserAndCardName(testUser, "Teachers-C-AgoLuberg")
                .orElseThrow();

        assertEquals(initialQuantity - 1, updatedItem.getQuantity());
    }

    @Test
    @DisplayName("POST /inventories/cards/sell should fail without authentication")
    void testSellCardNoAuth() throws Exception {
        mockMvc.perform(post("/inventories/cards/sell?cardname=Teachers-C-AgoLuberg"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /inventories/cards/sell should fail with invalid card name")
    void testSellCardInvalidCardName() throws Exception {
        mockMvc.perform(post("/inventories/cards/sell?cardname=Teachers-C-NonExistent")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }



    @Test
    @DisplayName("POST /inventories/cards/sell should handle Basketball cards")
    void testSellBasketballCard() throws Exception {
        InventoryItem basketballItem = new InventoryItem();
        basketballItem.setUser(testUser);
        basketballItem.setCardName("Basketball-R-Andre");
        basketballItem.setCardType("Basketball");
        basketballItem.setQuantity(4);
        inventoryItemRepository.save(basketballItem);

        mockMvc.perform(post("/inventories/cards/sell?cardname=Basketball-R-Andre")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardName").value("Basketball-R-Andre"));

        InventoryItem updated = inventoryItemRepository
                .findByUserAndCardName(testUser, "Basketball-R-Andre")
                .orElseThrow();

        assertEquals(3, updated.getQuantity());
    }

    @Test
    @DisplayName("POST /inventories/cards/sell should handle Taltech cards")
    void testSellTaltechCard() throws Exception {
        InventoryItem taltechItem = new InventoryItem();
        taltechItem.setUser(testUser);
        taltechItem.setCardName("Taltech-C-Loodusteaduskond");
        taltechItem.setCardType("Taltech");
        taltechItem.setQuantity(1);
        inventoryItemRepository.save(taltechItem);

        mockMvc.perform(post("/inventories/cards/sell?cardname=Taltech-C-Loodusteaduskond")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        InventoryItem updated = inventoryItemRepository
                .findByUserAndCardName(testUser, "Taltech-C-Loodusteaduskond")
                .orElseThrow();

        assertEquals(0, updated.getQuantity());
    }

    @Test
    @DisplayName("GET /inventories/cards should handle Taltech type")
    void testGetTaltechInventoryItems() throws Exception {
        InventoryItem taltechItem = new InventoryItem();
        taltechItem.setUser(testUser);
        taltechItem.setCardName("Taltech-C-Loodusteaduskond");
        taltechItem.setCardType("Taltech");
        taltechItem.setQuantity(2);
        inventoryItemRepository.save(taltechItem);

        mockMvc.perform(get("/inventories/cards?type=Taltech")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cardName").value("Taltech-C-Loodusteaduskond"))
                .andExpect(jsonPath("$[0].quantity").value(2));
    }

    @Test
    @DisplayName("GET /inventories/cards should handle Christmas type")
    void testGetChristmasInventoryItems() throws Exception {
        InventoryItem christmasItem = new InventoryItem();
        christmasItem.setUser(testUser);
        christmasItem.setCardName("Christmas-C-Taltech");
        christmasItem.setCardType("Christmas");
        christmasItem.setQuantity(3);
        inventoryItemRepository.save(christmasItem);

        mockMvc.perform(get("/inventories/cards?type=Christmas")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cardName").value("Christmas-C-Taltech"))
                .andExpect(jsonPath("$[0].quantity").value(3));
    }

    @Test
    @DisplayName("POST /inventories/cards/sell should sell multiple cards sequentially")
    void testSellMultipleCardsSequentially() throws Exception {
        mockMvc.perform(post("/inventories/cards/sell?cardname=Teachers-C-AgoLuberg")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/inventories/cards/sell?cardname=Teachers-C-AgoLuberg")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        InventoryItem updated = inventoryItemRepository
                .findByUserAndCardName(testUser, "Teachers-C-AgoLuberg")
                .orElseThrow();

        assertEquals(3, updated.getQuantity());
    }
}