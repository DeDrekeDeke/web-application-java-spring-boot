package ee.taltech.iti0302_backend.mapper;

import ee.taltech.iti0302_backend.model.Bet;
import ee.taltech.iti0302_backend.payload.BetDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BetMapper {

    @Mapping(target = "topicId", source = "topic.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "description", source = "topic.description")
    BetDto toDto(Bet bet);

    @InheritInverseConfiguration
    Bet toEntity(BetDto dto);
}
