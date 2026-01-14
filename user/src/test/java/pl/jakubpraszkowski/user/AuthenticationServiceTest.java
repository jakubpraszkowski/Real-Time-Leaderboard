package pl.jakubpraszkowski.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.jakubpraszkowski.jwt.dto.AuthenticationRequest;
import pl.jakubpraszkowski.jwt.dto.AuthenticationResponse;
import pl.jakubpraszkowski.jwt.exception.UserAlreadyExistsException;
import pl.jakubpraszkowski.jwt.service.AuthenticationService;
import pl.jakubpraszkowski.jwt.service.JwtService;
import pl.jakubpraszkowski.user.dto.RegisterRequest;
import pl.jakubpraszkowski.user.entity.Roles;
import pl.jakubpraszkowski.user.entity.User;
import pl.jakubpraszkowski.user.repository.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    private RegisterRequest registerRequest;
    private AuthenticationRequest authRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "kuba",
                "password",
                "Jakub",
                "Praszkowski",
                "kuba@test.pl"
        );

        authRequest = new AuthenticationRequest(
                "kuba@test.pl",
                "password"
        );

        user = User.builder()
                .id(1L)
                .username("kuba")
                .email("kuba@test.pl")
                .password("encoded")
                .role(Roles.USER)
                .build();
    }

    @Test
    void shouldRegisterNewUserAndReturnJwt() {
        given(userRepository.findByEmailOrUsername(registerRequest.email()))
                .willReturn(Optional.empty());
        given(userRepository.findByEmailOrUsername(registerRequest.username()))
                .willReturn(Optional.empty());
        given(passwordEncoder.encode("password")).willReturn("encoded");
        given(userRepository.save(any(User.class)))
                .willAnswer(invocation -> invocation.getArgument(0));
        given(jwtService.generateToken(any(User.class))).willReturn("jwt-token");

        AuthenticationResponse response = authenticationService.register(registerRequest);

        assertThat(response).isNotNull();
        assertThat(response.token()).isEqualTo("jwt-token");
        then(userRepository).should(times(2))
                .findByEmailOrUsername(anyString());
        then(userRepository).should().save(any(User.class));
        then(passwordEncoder).should().encode("password");
        then(jwtService).should().generateToken(any(User.class));
    }

    @Test
    void shouldThrowExceptionIfUserAlreadyExists() {
        given(userRepository.findByEmailOrUsername(registerRequest.email()))
                .willReturn(Optional.of(user));

        assertThatThrownBy(() -> authenticationService.register(registerRequest))
                .isInstanceOf(UserAlreadyExistsException.class);
        then(userRepository).should().findByEmailOrUsername(registerRequest.email());
        then(userRepository).should(never()).save(any(User.class));
    }

    @Test
    void shouldAuthenticateAndReturnJwt() {
        given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .willReturn(new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));

        given(userRepository.findByEmailOrUsername(authRequest.login()))
                .willReturn(Optional.of(user));
        given(jwtService.generateToken(user)).willReturn("jwt-token");

        AuthenticationResponse response = authenticationService.authenticate(authRequest);

        assertThat(response.token()).isEqualTo("jwt-token");
    }

    @Test
    void shouldThrowExceptionIfAuthenticationFails() {
        given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .willThrow(new org.springframework.security.authentication.BadCredentialsException("bad creds"));

        assertThatThrownBy(() -> authenticationService.authenticate(authRequest))
                .isInstanceOf(org.springframework.security.authentication.BadCredentialsException.class);

        then(authenticationManager).should()
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        then(userRepository).should(never()).findByEmailOrUsername(anyString());
    }

    @Test
    void shouldThrowExceptionIfUserNotFoundDuringAuth() {
        given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .willReturn(new UsernamePasswordAuthenticationToken(authRequest.login(), authRequest.password()));

        given(userRepository.findByEmailOrUsername(authRequest.login()))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.authenticate(authRequest))
                .isInstanceOf(org.springframework.security.core.userdetails.UsernameNotFoundException.class);
    }

}
