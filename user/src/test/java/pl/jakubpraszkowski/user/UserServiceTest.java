package pl.jakubpraszkowski.user;

import org.junit.jupiter.api.BeforeEach;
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
import pl.jakubpraszkowski.user.exception.UserNotFoundException;
import pl.jakubpraszkowski.user.mapper.UserMapper;
import pl.jakubpraszkowski.user.repository.UserRepository;
import pl.jakubpraszkowski.user.service.UserService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    private User user;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("kuba")
                .email("kuba@test.pl")
                .password("encoded")
                .role(Roles.USER)
                .firstName("Jakub")
                .lastName("Praszkowski")
                .build();

        userResponse = new UserResponse(
                1L,
                "kuba",
                "Jakub",
                "Praszkowski",
                "kuba@test.pl",
                Roles.USER
        );
    }

    @Test
    void shouldReturnUserByEmail() {
        given(userRepository.findByEmail("kuba@test.pl")).willReturn(Optional.of(user));
        given(userMapper.toResponse(user)).willReturn(userResponse);

        UserResponse result = userService.getByEmail("kuba@test.pl");

        assertThat(result).isEqualTo(userResponse);
        then(userRepository).should().findByEmail("kuba@test.pl");
        then(userMapper).should().toResponse(user);
    }

    @Test
    void shouldThrowExceptionWhenUserByEmailNotFound() {
                given(userRepository.findByEmail("missing@test.pl"))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getByEmail("missing@test.pl"))
                .isInstanceOf(UserNotFoundException.class);

        then(userRepository).should().findByEmail("missing@test.pl");
    }

    @Test
    void shouldReturnUserByUsername() {
        given(userRepository.findByUsername("kuba")).willReturn(Optional.of(user));
        given(userMapper.toResponse(user)).willReturn(userResponse);

        UserResponse result = userService.getByUsername("kuba");

        assertThat(result).isEqualTo(userResponse);
        then(userRepository).should().findByUsername("kuba");
    }

    @Test
    void shouldReturnUserByEmailOrUsername() {
        given(userRepository.findByEmailOrUsername("kuba"))
                .willReturn(Optional.of(user));
        given(userMapper.toResponse(user)).willReturn(userResponse);

        UserResponse result = userService.getByEmailOrUsername("kuba");

        assertThat(result).isEqualTo(userResponse);
        then(userRepository).should().findByEmailOrUsername("kuba");
    }

    @Test
    void shouldRegisterUser() {
        RegisterRequest request = new RegisterRequest(
                "kuba",
                "password",
                "Jakub",
                "Praszkowski",
                "kuba@test.pl"
        );

        given(passwordEncoder.encode("password"))
                .willReturn("encoded");
        given(userRepository.save(any(User.class)))
                .willAnswer(invocation -> invocation.getArgument(0));
        given(userMapper.toResponse(any(User.class)))
                .willReturn(userResponse);

        UserResponse result = userService.registerUser(request);

        assertThat(result).isEqualTo(userResponse);
        then(passwordEncoder).should().encode("password");
        then(userRepository).should().save(any(User.class));
        then(userMapper).should().toResponse(any(User.class));
    }
}
