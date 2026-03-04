package ee.taltech.iti0302_backend.service;

import ee.taltech.iti0302_backend.exception.CardNotFoundException;
import ee.taltech.iti0302_backend.exception.InventoryItemEmptyQuantitySellException;
import ee.taltech.iti0302_backend.mapper.InventoryItemMapper;
import ee.taltech.iti0302_backend.model.InventoryItem;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.InventoryItemDto;
import ee.taltech.iti0302_backend.repository.CardTransactionRepository;
import ee.taltech.iti0302_backend.repository.InventoryItemRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryItemService Tests")
class InventoryItemServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private InventoryItemRepository inventoryRepository;

    @Mock
    private CardTransactionRepository cardTransactionRepository;

    @Mock
    private InventoryItemMapper inventoryItemMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private InventoryItemService inventoryItemService;

    private User testUser;
    private InventoryItem testInventoryItem;
    private InventoryItemDto testInventoryItemDto;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedpassword");

        testInventoryItem = new InventoryItem();
        testInventoryItem.setId(UUID.randomUUID());
        testInventoryItem.setUser(testUser);
        testInventoryItem.setCardName("Teachers-C-AgoLuberg");
        testInventoryItem.setCardType("Teachers");
        testInventoryItem.setQuantity(5);

        testInventoryItemDto = new InventoryItemDto();
        testInventoryItemDto.setCardName("Teachers-C-AgoLuberg");
        testInventoryItemDto.setCardType("Teachers");
        testInventoryItemDto.setQuantity(5);
    }

    // ============ getInventoryItems Tests ============

    @Test
    @DisplayName("getInventoryItems should return list of inventory items for valid type")
    void testGetInventoryItemsSuccess() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(inventoryRepository.findByUserAndCardType(testUser, "Teachers"))
                .thenReturn(Arrays.asList(testInventoryItem));
        when(inventoryItemMapper.toDto(testInventoryItem)).thenReturn(testInventoryItemDto);

        List<InventoryItemDto> result = inventoryItemService.getInventoryItems("Teachers");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Teachers-C-AgoLuberg", result.get(0).getCardName());
        verify(inventoryRepository, times(1)).findByUserAndCardType(testUser, "Teachers");
    }


    @ParameterizedTest
    @ValueSource(strings = {"Teachers", "Christmas", "Taltech"})
    @DisplayName("getInventoryItems should return empty list for various types when no inventory items exist")
    void testGetInventoryItemsEmptyForTypes(String cardType) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(inventoryRepository.findByUserAndCardType(testUser, cardType))
                .thenReturn(Arrays.asList());

        List<InventoryItemDto> result = inventoryItemService.getInventoryItems(cardType);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


    @Test
    @DisplayName("getInventoryItems should handle multiple inventory items")
    void testGetInventoryItemsMultiple() {
        InventoryItem item2 = new InventoryItem();
        item2.setCardName("Teachers-U-TanelTammet");
        item2.setCardType("Teachers");
        item2.setQuantity(3);

        InventoryItemDto dto2 = new InventoryItemDto();
        dto2.setCardName("Teachers-U-TanelTammet");
        dto2.setCardType("Teachers");
        dto2.setQuantity(3);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(inventoryRepository.findByUserAndCardType(testUser, "Teachers"))
                .thenReturn(Arrays.asList(testInventoryItem, item2));
        when(inventoryItemMapper.toDto(testInventoryItem)).thenReturn(testInventoryItemDto);
        when(inventoryItemMapper.toDto(item2)).thenReturn(dto2);

        List<InventoryItemDto> result = inventoryItemService.getInventoryItems("Teachers");

        assertNotNull(result);
        assertEquals(2, result.size());
    }



    @Test
    @DisplayName("sellCard should throw exception for non-existent card name")
    void testSellCardInvalidCardName() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        assertThrows(CardNotFoundException.class,
                () -> inventoryItemService.sellCard("Teachers-C-NonExistent"));
    }

    @Test
    @DisplayName("sellCard should throw exception when quantity is zero")
    void testSellCardZeroQuantity() {
        testInventoryItem.setQuantity(0);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(inventoryRepository.findByUserAndCardName(testUser, "Teachers-C-AgoLuberg"))
                .thenReturn(Optional.of(testInventoryItem));

        assertThrows(InventoryItemEmptyQuantitySellException.class,
                () -> inventoryItemService.sellCard("Teachers-C-AgoLuberg"));
    }

    @Test
    @DisplayName("sellCard should create new inventory item if it doesn't exist")
    void testSellCardNewInventoryItem() {
        InventoryItem newInventoryItem = new InventoryItem();
        newInventoryItem.setUser(testUser);
        newInventoryItem.setCardType("Teachers");
        newInventoryItem.setCardName("Teachers-C-AgoLuberg");
        newInventoryItem.setQuantity(0);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(inventoryRepository.findByUserAndCardName(testUser, "Teachers-C-AgoLuberg"))
                .thenReturn(Optional.empty());

        assertThrows(InventoryItemEmptyQuantitySellException.class,
                () -> inventoryItemService.sellCard("Teachers-C-AgoLuberg"));
    }







}