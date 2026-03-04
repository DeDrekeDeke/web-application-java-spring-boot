package ee.taltech.iti0302_backend.service;

import ee.taltech.iti0302_backend.exception.ActionForbiddenException;
import ee.taltech.iti0302_backend.exception.DeadlinePassedException;
import ee.taltech.iti0302_backend.mapper.BetMapper;
import ee.taltech.iti0302_backend.mapper.TopicMapper;
import ee.taltech.iti0302_backend.model.Bet;
import ee.taltech.iti0302_backend.model.Topic;
import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.BalanceUpdate;
import ee.taltech.iti0302_backend.payload.BetDto;
import ee.taltech.iti0302_backend.payload.TopicDto;
import ee.taltech.iti0302_backend.payload.TopicUpdate;
import ee.taltech.iti0302_backend.payload.request.CreateTopicRequest;
import ee.taltech.iti0302_backend.payload.request.GetTopicRequest;
import ee.taltech.iti0302_backend.repository.TopicRepository;
import ee.taltech.iti0302_backend.repository.UserRepository;
import ee.taltech.iti0302_backend.specification.TopicSpecification;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final TopicMapper topicMapper;
    private final BetMapper betMapper;
    private final SimpMessagingTemplate messagingTemplate;


    @Transactional
    public TopicDto createTopic(String username, CreateTopicRequest request) {
        User author = userRepository.findByUsername(username).orElseThrow();
        if (request.getBetDeadline() == null || request.getBetDeadline().isBefore(Instant.now())) {
            throw new DeadlinePassedException("Bet deadline must be in the future");
        }
        Topic topic = new Topic();
        topic.setDescription(request.getDescription());
        topic.setBetDeadline(request.getBetDeadline());
        topic.setAuthor(author);

        return topicMapper.toDto(topicRepository.saveAndFlush(topic));
    }

    public Page<TopicDto> getTopics(
            String username,
            Boolean participating,
            Boolean ended,
            Boolean created,
            GetTopicRequest.Sort sort,
            Boolean descending,
            Pageable pageable) {

        Specification<Topic> specification = Specification.unrestricted();
        specification = specification.and(TopicSpecification.participantStatus(username, participating));
        specification = specification.and(TopicSpecification.ended(ended));
        specification = specification.and(TopicSpecification.createdByUser(username, created));
        specification = specification.and(TopicSpecification.sortBy(sort, descending));

        Page<Topic> topicsPage = topicRepository.findAll(specification, pageable);

        List<UUID> topicIds = topicsPage.stream()
                .map(Topic::getId)
                .toList();

        List<Topic> topicsWithBets = topicRepository.findAllByIdInWithBetsAndUsers(topicIds);

        Map<UUID, Topic> topicMap = topicsWithBets.stream()
                .collect(Collectors.toMap(Topic::getId, t -> t));

        return topicsPage.map(topic -> {
            Topic fullTopic = topicMap.get(topic.getId());
            return topicMapper.toDto(fullTopic, username, betMapper);
        });

    }

    public TopicDto getTopicById(UUID id) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        return topicMapper.toDto(topic);
    }

    @Transactional
    public TopicDto setTopicOutcome(String username, UUID topicId, Boolean outcome) {

        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        if (!topic.getAuthor().getUsername().equals(username)) {
            throw new ActionForbiddenException("Only the topic author can set the outcome");
        }

        if (Instant.now().isBefore(topic.getBetDeadline())) {
            throw new DeadlinePassedException("Cannot set outcome before the betting deadline");
        }

        if (topic.getOutcome() != null) {
            throw new ActionForbiddenException("Outcome has already been set");
        }

        topic.setOutcome(outcome);
        Topic saved = topicRepository.save(topic);
        TopicDto topicDto = topicMapper.toDto(saved);

        TopicUpdate topicUpdate = new TopicUpdate();
        topicUpdate.setOutcome(outcome);

        messagingTemplate.convertAndSend(
                "/topic/" + topicId + "/queue/messages",
                topicUpdate
        );

        List<Bet> bets = saved.getBets();

        Map<UUID, Integer> winningsByUser = new HashMap<>();

        for (Bet bet : bets) {
            winningsByUser.put(
                    bet.getUser().getId(),
                    winningsByUser.getOrDefault(bet.getUser().getId(), 0) + bet.getWinnings()
            );
        }

        List<User> users = userRepository.findAllById(winningsByUser.keySet());

        for (User user : users) {
            Integer winnings = winningsByUser.get(user.getId());
            messagingTemplate.convertAndSendToUser(
                    user.getUsername(),
                    "/queue/balance",
                    new BalanceUpdate(winnings.longValue())
            );
        }

        return topicDto;
    }

    public List<BetDto> getBetsOfTopic(UUID topicId) {
        Topic topic = topicRepository.findById(topicId).orElseThrow();
        return topic.getBets().stream().map(betMapper::toDto).toList();
    }
}
