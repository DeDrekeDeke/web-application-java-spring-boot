package ee.taltech.iti0302_backend.service;

import ee.taltech.iti0302_backend.exception.DeadlinePassedException;
import ee.taltech.iti0302_backend.exception.NotEnoughCurrencyException;
import ee.taltech.iti0302_backend.exception.TopicNotFoundException;
import ee.taltech.iti0302_backend.mapper.BetMapper;
import ee.taltech.iti0302_backend.model.*;
import ee.taltech.iti0302_backend.payload.BalanceUpdate;
import ee.taltech.iti0302_backend.payload.BetDto;
import ee.taltech.iti0302_backend.payload.TopicDto;
import ee.taltech.iti0302_backend.payload.TopicUpdate;
import ee.taltech.iti0302_backend.repository.*;
import lombok.RequiredArgsConstructor;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BetService {

    private final BetRepository betRepository;
    private final UserRepository userRepository;
    private final TopicRepository topicRepository;
    private final UserService userService;
    private final BetMapper betMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final TopicService topicService;



@Transactional
public BetDto makeBet(String username, UUID topicId, Integer amount, Boolean outcome) {

    User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(username));

    Topic topic = topicRepository.findById(topicId)
            .orElseThrow(() -> new TopicNotFoundException("Topic not found."));

    if (topic.getOutcome() != null) {
        throw new DeadlinePassedException(
                "Betting is closed for this topic (outcome already decided)"
        );
    }

    if (Instant.now().isAfter(topic.getBetDeadline())) {
        throw new DeadlinePassedException("Betting deadline has passed");
    }

    if (!userService.canPlaceBet(user.getId(), amount)) {
        throw new NotEnoughCurrencyException(
                "Not enough balance or free bet to place this amount"
        );
    }

    Bet bet = new Bet();
    bet.setUser(user);
    bet.setTopic(topic);
    bet.setAmount(amount);
    bet.setOutcome(outcome);

    Bet savedBet = betRepository.saveAndFlush(bet);
    BetDto betDto = betMapper.toDto(savedBet);

    TopicDto topicDto = topicService.getTopicById(topicId);

    TopicUpdate topicUpdate = new TopicUpdate();
    topicUpdate.setTotalAmount(topicDto.getTotalAmount());
    topicUpdate.setCoefficientFalse(topicDto.getCoefficientFalse());
    topicUpdate.setCoefficientTrue(topicDto.getCoefficientTrue());
    topicUpdate.setParticipants(topicDto.getParticipants());

    messagingTemplate.convertAndSend(
            "/topic/" + topicId + "/queue/messages",
            topicUpdate
    );

    messagingTemplate.convertAndSendToUser(
            username,
            "/queue/balance",
            new BalanceUpdate(-amount.longValue())
    );

    return betDto;
}

    public List<BetDto> getBetsByUser(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();


        return user.getBets().stream().map(betMapper::toDto).toList();
    }


}
