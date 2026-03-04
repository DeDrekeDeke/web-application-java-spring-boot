package ee.taltech.iti0302_backend.mapper;

import ee.taltech.iti0302_backend.model.CardPackTransaction;
import ee.taltech.iti0302_backend.payload.CardPackTransactionDto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CardPackTransactionMapper {
    
    @Mapping(target = "userId", source = "user.id")
    CardPackTransactionDto toDto(CardPackTransaction cardTransaction);

    @InheritInverseConfiguration
    CardPackTransaction toEntity(CardPackTransactionDto dto);
}
