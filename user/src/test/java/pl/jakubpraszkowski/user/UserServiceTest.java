package pl.jakubpraszkowski.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.jakubpraszkowski.user.dto.RegisterRequest;
import pl.jakubpraszkowski.user.dto.UserResponse;
import pl.jakubpraszkowski.user.entity.Roles;
import pl.jakubpraszkowski.user.entity.User;
import pl.jakubpraszkowski.user.mapper.UserMapper;
import pl.jakubpraszkowski.user.repository.UserRepository;
import pl.jakubpraszkowski.user.service.UserService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;


    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private final User TEST_USER = User.builder()
            .id(1L)
            .username("jkowalski")
            .password("encodedPassword")
            .email("jan@example.com")
            .role(Roles.USER)
            .firstName("Jan")
            .lastName("Kowalski")
            .build();

    private final RegisterRequest TEST_REGISTER_USER = new RegisterRequest(
            "jkowalski",
            "rawPassword",
            "Jan",
            "Kowalski",
            "jan@example.com"
    );

    @Test
    public void shouldRegisterUser() {
        RegisterRequest registerRequest = TEST_REGISTER_USER;

        given(passwordEncoder.encode(registerRequest.password())).willReturn("encodedPassword");
        given(userMapper.toResponse(any(User.class)))
                .willAnswer(userResponse -> {
                    User user = userResponse.getArgument(0);
                    return new UserResponse(
                            1L,
                            user.getUsername(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getEmail(),
                            user.getRole()
                    );
                });

        UserResponse userResponse = userService.registerUser(registerRequest);

        then(userRepository).should().save(any(User.class));
        then(passwordEncoder).should().encode(registerRequest.password());

        assertUserResponse(
                userResponse,
                "jkowalski",
                "Jan",
                "Kowalski",
                "jan@example.com",
                Roles.USER
        );
    }

    private void assertUserResponse(
            UserResponse response,
            String username,
            String firstName,
            String lastName,
            String email,
            Roles role
    ) {
        assertThat(response).isNotNull();
        assertThat(response.username()).isEqualTo(username);
        assertThat(response.firstName()).isEqualTo(firstName);
        assertThat(response.lastName()).isEqualTo(lastName);
        assertThat(response.email()).isEqualTo(email);
        assertThat(response.role()).isEqualTo(role);
    }
}
