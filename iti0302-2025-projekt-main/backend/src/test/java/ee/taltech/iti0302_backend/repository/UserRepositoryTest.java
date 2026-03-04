package ee.taltech.iti0302_backend.repository;

import ee.taltech.iti0302_backend.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository Tests")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private BetRepository betRepository;

    @Autowired
    private CardTransactionRepository cardTransactionRepository;

    @Autowired
    private CardPackTransactionRepository cardPackTransactionRepository;

    private User testUser;
    private User anotherUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("testuser@example.com");
        testUser.setPassword("hashedpassword");
        testUser.setEnabled(true);
        testUser = userRepository.save(testUser);

        anotherUser = new User();
        anotherUser.setUsername("anotheruser");
        anotherUser.setEmail("another@example.com");
        anotherUser.setPassword("hashedpassword");
        anotherUser.setEnabled(true);
        anotherUser = userRepository.save(anotherUser);
    }

    @Test
    @DisplayName("findByUsername should return user when username exists")
    void testFindByUsernameExists() {
        Optional<User> result = userRepository.findByUsername("testuser");
        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUsername());
        assertEquals("testuser@example.com", result.get().getEmail());
    }

    @Test
    @DisplayName("findByUsername should return empty when username does not exist")
    void testFindByUsernameNotExists() {
        Optional<User> result = userRepository.findByUsername("nonexistentuser");
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("findByEmail should return user when email exists")
    void testFindByEmailExists() {
        Optional<User> result = userRepository.findByEmail("testuser@example.com");
        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUsername());
    }

    @Test
    @DisplayName("findByEmail should return empty when email does not exist")
    void testFindByEmailNotExists() {
        Optional<User> result = userRepository.findByEmail("nonexistent@example.com");
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("existsByUsername should return true when username exists")
    void testExistsByUsernameTrue() {
        boolean result = userRepository.existsByUsername("testuser");
        assertTrue(result);
    }

    @Test
    @DisplayName("existsByUsername should return false when username does not exist")
    void testExistsByUsernameFalse() {
        boolean result = userRepository.existsByUsername("nonexistentuser");
        assertFalse(result);
    }

    @Test
    @DisplayName("existsByEmail should return true when email exists")
    void testExistsByEmailTrue() {
        boolean result = userRepository.existsByEmail("testuser@example.com");
        assertTrue(result);
    }

    @Test
    @DisplayName("existsByEmail should return false when email does not exist")
    void testExistsByEmailFalse() {
        boolean result = userRepository.existsByEmail("nonexistent@example.com");
        assertFalse(result);
    }

    @Test
    @DisplayName("findByUsernameWithBetsAndTopics should return empty when user not found")
    void testFindByUsernameWithBetsAndTopicsNotFound() {
        Optional<User> result = userRepository.findByUsernameWithBetsAndTopics("nonexistent");
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("getBalanceByUserId should return 0 for user with no transactions")
    void testGetBalanceByUserIdNoTransactions() {
        int balance = userRepository.getBalanceByUserId(testUser.getId());
        assertEquals(0, balance);
    }

    @Test
    @DisplayName("getBalanceByUserId should include card transaction gains")
    void testGetBalanceByUserIdWithCardTransactionGain() {
        CardTransaction cardTransaction = new CardTransaction();
        cardTransaction.setUser(testUser);
        cardTransaction.setCardName("TestCard");
        cardTransaction.setValue(500);
        cardTransactionRepository.save(cardTransaction);

        int balance = userRepository.getBalanceByUserId(testUser.getId());
        assertEquals(500, balance);
    }

    @Test
    @DisplayName("getBalanceByUserId should deduct card pack transaction costs")
    void testGetBalanceByUserIdWithCardPackTransactionCost() {
        CardPackTransaction cardPackTransaction = new CardPackTransaction();
        cardPackTransaction.setUser(testUser);
        cardPackTransaction.setType("Teachers");
        cardPackTransaction.setValue(400);
        cardPackTransaction.setOutcome(Arrays.asList("Card1", "Card2"));
        cardPackTransactionRepository.save(cardPackTransaction);

        int balance = userRepository.getBalanceByUserId(testUser.getId());
        assertEquals(-400, balance);
    }

    @Test
    @DisplayName("getBalanceByUserId should calculate combined balance correctly")
    void testGetBalanceByUserIdCombinedTransactions() {
        CardTransaction cardTransaction = new CardTransaction();
        cardTransaction.setUser(testUser);
        cardTransaction.setCardName("TestCard");
        cardTransaction.setValue(1000);
        cardTransactionRepository.save(cardTransaction);

        CardPackTransaction cardPackTransaction = new CardPackTransaction();
        cardPackTransaction.setUser(testUser);
        cardPackTransaction.setType("Teachers");
        cardPackTransaction.setValue(400);
        cardPackTransaction.setOutcome(Arrays.asList("Card1"));
        cardPackTransactionRepository.save(cardPackTransaction);

        int balance = userRepository.getBalanceByUserId(testUser.getId());
        assertEquals(600, balance);
    }

    @Test
    @DisplayName("getBalanceByUserId should only count transactions for specific user")
    void testGetBalanceByUserIdUserIsolation() {
        CardTransaction cardTransaction = new CardTransaction();
        cardTransaction.setUser(testUser);
        cardTransaction.setCardName("TestCard");
        cardTransaction.setValue(500);
        cardTransactionRepository.save(cardTransaction);

        CardTransaction anotherCardTransaction = new CardTransaction();
        anotherCardTransaction.setUser(anotherUser);
        anotherCardTransaction.setCardName("AnotherCard");
        anotherCardTransaction.setValue(1000);
        cardTransactionRepository.save(anotherCardTransaction);

        int testUserBalance = userRepository.getBalanceByUserId(testUser.getId());
        int anotherUserBalance = userRepository.getBalanceByUserId(anotherUser.getId());

        assertEquals(500, testUserBalance);
        assertEquals(1000, anotherUserBalance);
    }

    @Test
    @DisplayName("getFreeAmountPerTodayByUserId should return 1000 for user with no bets today")
    void testGetFreeAmountPerTodayByUserIdNoBeetsToday() {
        int freeAmount = userRepository.getFreeAmountPerTodayByUserId(testUser.getId());
        assertEquals(1000, freeAmount);
    }

    @Test
    @DisplayName("getFreeAmountPerTodayByUserId should deduct bet amount from free amount")
    void testGetFreeAmountPerTodayByUserIdWithBetsToday() {
        Topic topic = createTestTopic(testUser);
        Bet bet = new Bet();
        bet.setUser(testUser);
        bet.setTopic(topic);
        bet.setAmount(300);
        bet.setOutcome(true);
        betRepository.save(bet);

        int freeAmount = userRepository.getFreeAmountPerTodayByUserId(testUser.getId());
        assertEquals(700, freeAmount);
    }

    @Test
    @DisplayName("getFreeAmountPerTodayByUserId should return 0 when free amount is exhausted")
    void testGetFreeAmountPerTodayByUserIdExhausted() {
        Topic topic = createTestTopic(testUser);
        Bet bet = new Bet();
        bet.setUser(testUser);
        bet.setTopic(topic);
        bet.setAmount(1000);
        bet.setOutcome(true);
        betRepository.save(bet);

        int freeAmount = userRepository.getFreeAmountPerTodayByUserId(testUser.getId());
        assertEquals(0, freeAmount);
    }

    private Topic createTestTopic(User author) {
        Topic topic = new Topic();
        topic.setDescription("Test topic");
        topic.setAuthor(author);
        topic.setBetDeadline(Instant.now().plusSeconds(3600));
        return topicRepository.saveAndFlush(topic);
    }
}
