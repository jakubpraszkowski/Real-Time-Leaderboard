package pl.jakubpraszkowski.user.mapper;

import org.springframework.stereotype.Component;
import pl.jakubpraszkowski.user.dto.UserResponse;
import pl.jakubpraszkowski.user.entity.User;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
