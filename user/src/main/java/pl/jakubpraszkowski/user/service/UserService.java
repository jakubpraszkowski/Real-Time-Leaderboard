package pl.jakubpraszkowski.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.jakubpraszkowski.user.dto.RegisterRequest;
import pl.jakubpraszkowski.user.dto.UserResponse;
import pl.jakubpraszkowski.user.entity.Roles;
import pl.jakubpraszkowski.user.entity.User;
import pl.jakubpraszkowski.user.exception.UserNotFoundException;
import pl.jakubpraszkowski.user.mapper.UserMapper;
import pl.jakubpraszkowski.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    @Transactional(readOnly = true)
    public UserResponse getByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    @Transactional(readOnly = true)
    public UserResponse getByEmailOrUsername(String login) {
        return userRepository.findByEmailOrUsername(login)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(login));
    }

    public UserResponse registerUser(RegisterRequest request) {
        User user = createUser(request);
        userRepository.save(user);

        return userMapper.toResponse(user);
    }

    private User createUser(RegisterRequest request) {
        return User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role(Roles.USER)
                .build();
    }
}
