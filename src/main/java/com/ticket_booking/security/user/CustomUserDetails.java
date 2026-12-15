package com.ticket_booking.security.user;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ticket_booking.dto.response.CachedUserPrincipal;
import com.ticket_booking.entity.User;
import com.ticket_booking.enums.RoleCode;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomUserDetails implements UserDetails{

    private UUID id;
    private String email;
    private String password;
    private RoleCode role;
    private boolean active;
    private Collection<GrantedAuthority> authorities;
    // được sử dụng trong quá trình xác thực (Authentication) và phân quyền (Authorization) của Spring Security.
    public static CustomUserDetails buildUserDetails(User user){
        List<GrantedAuthority> authorities = user.getRole().getPermissions().stream()
            .map(p -> (GrantedAuthority) new SimpleGrantedAuthority(p.getCode()))
            .toList();

        return new CustomUserDetails(user.getId(), user.getEmail(), user.getPassword(), user.getRole().getCode(), user.isActive(), authorities);
    }

    public static CustomUserDetails fromCache(CachedUserPrincipal c) {
    List<GrantedAuthority> auth = c.permissions().stream()
            .map(p -> (GrantedAuthority) new SimpleGrantedAuthority(p))
            .toList();
    return new CustomUserDetails(c.id(), c.email(), null, c.role(), c.active(), auth);
}

    public CachedUserPrincipal toCached() {
        return new CachedUserPrincipal(id, email, role, active,
                authorities.stream().map(GrantedAuthority::getAuthority).toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return authorities;
    }

    @Override 
    public String getPassword(){
        return password;
    }

    @Override
    public String getUsername(){
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}