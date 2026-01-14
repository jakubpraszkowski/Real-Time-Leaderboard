package pl.jakubpraszkowski.user.entity;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum Roles {
    USER, ADMIN, MODERATOR, GUEST;

    public GrantedAuthority asAuthority() {
        return new SimpleGrantedAuthority("ROLE_" + name());
    }
}
