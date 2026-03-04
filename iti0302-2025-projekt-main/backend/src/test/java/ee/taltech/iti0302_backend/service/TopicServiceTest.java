package ee.taltech.iti0302_backend.service;

import ee.taltech.iti0302_backend.exception.ActionForbiddenException;
import ee.taltech.iti0302_backend.exception.DeadlinePassedException;
import ee.taltech.iti0302_backend.mapper.BetMapper;
import ee.taltech.iti0302_backend.mapper.TopicMapper;
import ee.taltech.iti0302_backend.model.Bet;
import ee.taltech.iti0302_backend.model.Topic;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.TopicDto;
import ee.taltech.iti0302_backend.payload.request.CreateTopicRequest;
import ee.taltech.iti0302_backend.repository.TopicRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TopicService Tests")
class TopicServiceTest {

    @Mock
    private TopicRepository topicRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TopicMapper topicMapper;

    @Mock
    private BetMapper betMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private TopicService topicService;

    private User testUser;
    private Topic testTopic;
    private TopicDto testTopicDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setUsername("testuser");

        testTopic = new Topic();
        testTopic.setId(UUID.randomUUID());
        testTopic.setDescription("Test topic");
        testTopic.setAuthor(testUser);
        testTopic.setBetDeadline(Instant.now().plusSeconds(3600));

        testTopicDto = new TopicDto();
        testTopicDto.setId(testTopic.getId());
        testTopicDto.setDescription("Test topic");
    }

    @Test
    @DisplayName("createTopic should create topic with future deadline")
    void testCreateTopicSuccess() {
        CreateTopicRequest request = new CreateTopicRequest();
        request.setDescription("New topic");
        request.setBetDeadline(Instant.now().plusSeconds(3600));

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(topicRepository.saveAndFlush(any(Topic.class))).thenReturn(testTopic);
        when(topicMapper.toDto(testTopic)).thenReturn(testTopicDto);

        TopicDto result = topicService.createTopic("testuser", request);

        assertNotNull(result);
        verify(topicRepository, times(1)).saveAndFlush(any(Topic.class));
    }

    @Test
    @DisplayName("createTopic should throw exception if deadline is in past")
    void testCreateTopicPastDeadline() {
        CreateTopicRequest request = new CreateTopicRequest();
        request.setDescription("New topic");
        request.setBetDeadline(Instant.now().minusSeconds(3600));

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        assertThrows(DeadlinePassedException.class, () -> topicService.createTopic("testuser", request));
    }

    @Test
    @DisplayName("createTopic should throw exception if deadline is null")
    void testCreateTopicNullDeadline() {
        CreateTopicRequest request = new CreateTopicRequest();
        request.setDescription("New topic");
        request.setBetDeadline(null);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        assertThrows(DeadlinePassedException.class, () -> topicService.createTopic("testuser", request));
    }

    @Test
    @DisplayName("setTopicOutcome should set outcome successfully")
    void testSetTopicOutcomeSuccess() {
        testTopic.setBetDeadline(Instant.now().minusSeconds(3600));

        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));
        when(topicRepository.save(testTopic)).thenReturn(testTopic);
        when(topicMapper.toDto(testTopic)).thenReturn(testTopicDto);

        TopicDto result = topicService.setTopicOutcome("testuser", testTopic.getId(), true);

        assertNotNull(result);
        assertTrue(testTopic.getOutcome());
    }

    @Test
    @DisplayName("setTopicOutcome should throw exception if not author")
    void testSetTopicOutcomeNotAuthor() {
        testTopic.setBetDeadline(Instant.now().minusSeconds(3600));

        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));

        UUID topicId = testTopic.getId();
        assertThrows(ActionForbiddenException.class,
                () -> topicService.setTopicOutcome("differentuser", topicId, true));
    }
    @Test
    @DisplayName("setTopicOutcome should throw exception if deadline not passed")
    void testSetTopicOutcomeBeforeDeadline() {
        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));

        UUID topicId = testTopic.getId();
        assertThrows(DeadlinePassedException.class,
                () -> topicService.setTopicOutcome("testuser", topicId, true));
    }
    
    @Test
    @DisplayName("setTopicOutcome should throw exception if outcome already set")
    void testSetTopicOutcomeAlreadySet() {
        testTopic.setOutcome(true);
        testTopic.setBetDeadline(Instant.now().minusSeconds(3600));

        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));

        UUID topicId = testTopic.getId();
        assertThrows(ActionForbiddenException.class,
                () -> topicService.setTopicOutcome("testuser", topicId, false));
    }


    @Test
    @DisplayName("getTopicById should return topic")
    void testGetTopicById() {
        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));
        when(topicMapper.toDto(testTopic)).thenReturn(testTopicDto);

        TopicDto result = topicService.getTopicById(testTopic.getId());

        assertNotNull(result);
        assertEquals(testTopic.getId(), result.getId());
    }

    @Test
    @DisplayName("getBetsOfTopic should return list of bets")
    void testGetBetsOfTopic() {
        Bet bet = new Bet();
        bet.setUser(testUser);
        bet.setTopic(testTopic);
        testTopic.getBets().add(bet);

        when(topicRepository.findById(testTopic.getId())).thenReturn(Optional.of(testTopic));

        var result = topicService.getBetsOfTopic(testTopic.getId());

        assertNotNull(result);
        verify(topicRepository, times(1)).findById(testTopic.getId());
    }
}