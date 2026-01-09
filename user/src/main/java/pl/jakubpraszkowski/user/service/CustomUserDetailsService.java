package pl.jakubpraszkowski.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.jakubpraszkowski.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(
                "User not found with username: " + username));
    }

    public UserDetails loadUserByLogin(String login) throws UsernameNotFoundException {
        return userRepository.findByEmailOrUsername(login).orElseThrow(() -> new UsernameNotFoundException(
                "User not found with login: " + login));
    }
}
