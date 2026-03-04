package ee.taltech.iti0302_backend.service;

import ee.taltech.iti0302_backend.exception.DeadlinePassedException;
import ee.taltech.iti0302_backend.exception.NotEnoughCurrencyException;
import ee.taltech.iti0302_backend.exception.TopicNotFoundException;
import ee.taltech.iti0302_backend.mapper.BetMapper;
import ee.taltech.iti0302_backend.model.Bet;
import ee.taltech.iti0302_backend.model.Topic;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.BalanceUpdate;
import ee.taltech.iti0302_backend.payload.BetDto;
import ee.taltech.iti0302_backend.payload.TopicDto;
import ee.taltech.iti0302_backend.payload.TopicUpdate;
import ee.taltech.iti0302_backend.repository.BetRepository;
import ee.taltech.iti0302_backend.repository.TopicRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BetService Tests")
class BetServiceTest {

    @Mock
    private BetRepository betRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TopicRepository topicRepository;

    @Mock
    private UserService userService;

    @Mock
    private BetMapper betMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private TopicService topicService;

    @InjectMocks
    private BetService betService;

    private User testUser;
    private Topic testTopic;
    private TopicDto testTopicDto;
    private Bet testBet;
    private BetDto testBetDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");

        testTopic = new Topic();
        testTopic.setId(UUID.randomUUID());
        testTopic.setBetDeadline(Instant.now().plusSeconds(3600));
        testTopic.setOutcome(null);

        testTopicDto = new TopicDto();
        testTopicDto.setTotalAmount(10);

        testBet = new Bet();
        testBet.setId(UUID.randomUUID());
        testBet.setUser(testUser);
        testBet.setTopic(testTopic);
        testBet.setAmount(100);
        testBet.setOutcome(true);


        testBetDto = new BetDto();
        testBetDto.setId(testBet.getId());
        testBetDto.setAmount(100);
    }

    @Test
    @DisplayName("makeBet should create bet successfully")
    void testMakeBetSuccess() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));
        when(topicService.getTopicById(testTopic.getId())).thenReturn(testTopicDto);
        when(userService.canPlaceBet(testUser.getId(), 100)).thenReturn(true);
        when(betRepository.saveAndFlush(any(Bet.class))).thenReturn(testBet);
        when(betMapper.toDto(testBet)).thenReturn(testBetDto);

        BetDto result = betService.makeBet("testuser", testTopic.getId(), 100, true);

        assertNotNull(result);
        assertEquals(100, result.getAmount());
        verify(betRepository, times(1)).saveAndFlush(any(Bet.class));
    }

    @Test
    @DisplayName("makeBet should throw exception if user not found")
    void testMakeBetUserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        UUID topicId = testTopic.getId();
        assertThrows(UsernameNotFoundException.class,
                () -> betService.makeBet("nonexistent", topicId, 100, true));
    }
    @Test
    @DisplayName("makeBet should throw exception if topic not found")
    void testMakeBetTopicNotFound() {
        UUID topicId = testTopic.getId();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(topicId)).thenReturn(Optional.empty());

        assertThrows(TopicNotFoundException.class,
                () -> betService.makeBet("testuser", topicId, 100, true));
    }
    @Test
    @DisplayName("makeBet should throw exception if outcome is already decided")
    void testMakeBetOutcomeAlreadyDecided() {
        testTopic.setOutcome(true);

        UUID topicId = testTopic.getId();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(testTopic));

        assertThrows(DeadlinePassedException.class,
                () -> betService.makeBet("testuser", topicId, 100, true));
    }
    @Test
    @DisplayName("makeBet should throw exception if deadline passed")
    void testMakeBetDeadlinePassed() {
        testTopic.setBetDeadline(Instant.now().minusSeconds(3600));

        UUID topicId = testTopic.getId();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(testTopic));

        assertThrows(DeadlinePassedException.class,
                () -> betService.makeBet("testuser", topicId, 100, true));
    }
    @Test
    @DisplayName("makeBet should throw exception if insufficient balance")
    void testMakeBetInsufficientBalance() {
        UUID topicId = testTopic.getId();
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(topicId)).thenReturn(Optional.of(testTopic));
        when(userService.canPlaceBet(testUser.getId(), 100)).thenReturn(false);

        assertThrows(NotEnoughCurrencyException.class,
                () -> betService.makeBet("testuser", topicId, 100, true));
    }

    @Test
    @DisplayName("getBetsByUser should return user bets")
    void testGetBetsByUser() {
        testUser.getBets().add(testBet);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        var result = betService.getBetsByUser("testuser");

        assertNotNull(result);
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("makeBet should send balance update via WebSocket")
    void testMakeBetSendsBalanceUpdate() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));
        when(topicService.getTopicById(testTopic.getId())).thenReturn(testTopicDto);
        when(userService.canPlaceBet(testUser.getId(), 100)).thenReturn(true);
        when(betRepository.saveAndFlush(any(Bet.class))).thenReturn(testBet);
        when(betMapper.toDto(testBet)).thenReturn(testBetDto);

        betService.makeBet("testuser", testTopic.getId(), 100, true);

        ArgumentCaptor<BalanceUpdate> balanceCaptor =
            ArgumentCaptor.forClass(BalanceUpdate.class);

        verify(messagingTemplate).convertAndSendToUser(
            eq("testuser"),
            eq("/queue/balance"),
            balanceCaptor.capture()
        );

        BalanceUpdate sentUpdate = balanceCaptor.getValue();
        assertEquals(-100L, sentUpdate.offset());
    }



    @Test
    @DisplayName("makeBet should send topic update via WebSocket")
    void testMakeBetSendsTopicUpdate() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));
        when(topicService.getTopicById(testTopic.getId())).thenReturn(testTopicDto);
        when(userService.canPlaceBet(testUser.getId(), 100)).thenReturn(true);
        when(betRepository.saveAndFlush(any(Bet.class))).thenReturn(testBet);
        when(betMapper.toDto(testBet)).thenReturn(testBetDto);


        betService.makeBet("testuser", testTopic.getId(), 100, true);

        ArgumentCaptor<TopicUpdate> topicCaptor =
            ArgumentCaptor.forClass(TopicUpdate.class);

        verify(messagingTemplate).convertAndSend(
            eq("/topic/" + testTopic.getId() + "/queue/messages"),
            topicCaptor.capture()
        );

        TopicUpdate sentUpdate = topicCaptor.getValue();
        assertNotNull(sentUpdate);
        assertEquals(testTopicDto.getTotalAmount(), sentUpdate.getTotalAmount());
    }
}