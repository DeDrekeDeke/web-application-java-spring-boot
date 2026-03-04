package ee.taltech.iti0302_backend.mapper;

import ee.taltech.iti0302_backend.model.Topic;
import ee.taltech.iti0302_backend.payload.TopicDto;
import ee.taltech.iti0302_backend.payload.BetDto;

import java.util.List;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TopicMapper {

    @Mapping(source = "author.username", target = "authorUsername")
    @Mapping(source = "participants", target = "participants")
    @Mapping(source = "trueBets", target = "trueBets")
    @Mapping(source = "falseBets", target = "falseBets")
    @Mapping(source = "totalAmount", target = "totalAmount")
    @Mapping(source = "coefficientTrue", target = "coefficientTrue")
    @Mapping(source = "coefficientFalse", target = "coefficientFalse")
    TopicDto toDto(Topic topic);

    default TopicDto toDto(Topic topic, String userId, BetMapper betMapper) {
        TopicDto dto = toDto(topic);
        if (topic.getBets() != null && userId != null) {
            List<BetDto> userBets = topic.getBets().stream()
                    .filter(b -> b.getUser() != null && b.getUser().getUsername().equals(userId))
                    .map(betMapper::toDto).toList();
            dto.setStakes(userBets);
        }
        return dto;
    }
}
