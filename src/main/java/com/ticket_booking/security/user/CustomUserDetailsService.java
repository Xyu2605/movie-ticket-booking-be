package com.ticket_booking.security.user;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticket_booking.dto.response.CachedUserPrincipal;
import com.ticket_booking.entity.User;
import com.ticket_booking.enums.RedisKey;
import com.ticket_booking.repository.UserRepository;
import com.ticket_booking.service.user.UserPrincipalCache;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class CustomUserDetailsService implements UserDetailsService{
    
    private final UserRepository userRepository;
    private final UserPrincipalCache userPrincipalCache;
    
    @Override
    @Transactional (readOnly = true)
    public UserDetails loadUserByUsername(String email){

        /*
        loadUserByUsername dùng userRepository.findByEmail(email), 
        không có JOIN FETCH. Khi buildUserDetails gọi user.getRole().getPermissions(), 
        Hibernate phải load thêm role và permissions. Nếu không nằm trong transaction, 
        sẽ ném LazyInitializationException. Ngay cả khi Role.permissions là EAGER, Role vẫn là LAZY ở User, nên cần fetch.
        */
        // User user = userRepository.findByEmailWithRole(email).orElseThrow(()-> new UsernameNotFoundException("Không tìm thấy user"));
        // return CustomUserDetails.buildUserDetails(user);
        String key = RedisKey.AUTH_PRINCIPAL + email.toLowerCase(Locale.ROOT);
        Optional<CachedUserPrincipal> cached = userPrincipalCache.get(key);
        if(cached.isPresent()){
            return CustomUserDetails.fromCache(cached.get());
        }

        User user = userRepository.findByEmailWithRole(email)
            .orElseThrow(()-> new UsernameNotFoundException("Không tìm thấy user"));
        CustomUserDetails details = CustomUserDetails.buildUserDetails(user);
        userPrincipalCache.put(key, details.toCached());
        return details;
    }
}
