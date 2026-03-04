package ee.taltech.iti0302_backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import java.util.List;

import ee.taltech.iti0302_backend.model.User;
import ee.taltech.iti0302_backend.payload.UserDto;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    UserDto toDTO(User user);

    User toEntity(UserDto userDTO);

    List<UserDto> toDTO(List<User> userList);

    List<User> toEntity(List<UserDto> userDTOList);
}
