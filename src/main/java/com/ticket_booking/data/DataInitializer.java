package com.ticket_booking.data;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ticket_booking.entity.Role;
import com.ticket_booking.entity.User;
import com.ticket_booking.enums.RoleCode;
import com.ticket_booking.repository.RoleRepository;
import com.ticket_booking.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@RequiredArgsConstructor
@Slf4j
@Component
public class DataInitializer implements ApplicationListener<ApplicationReadyEvent>{
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event){
        Map<RoleCode, String> roles = new EnumMap<>(RoleCode.class);
        roles.put(RoleCode.ADMIN,"Quản trị viên");
        roles.put(RoleCode.USER, "Người dùng");
        roles.put(RoleCode.STAFF, "Nhân viên");
        createDefaultRoleIfNotExist(roles);
        createDefaultUserIfNotExits();
        createDefaultAdminIfNotExits();
    }

    private void createDefaultRoleIfNotExist(Map<RoleCode, String> roles){
        for(Map.Entry<RoleCode, String> entry : roles.entrySet()){
            RoleCode code = entry.getKey();
            String name = entry.getValue();
            if(!roleRepository.existsByCode(code)){
                Role role = new Role();
                role.setCode(code);
                role.setName(name);
                roleRepository.save(role);
            }
        }
    }

    private void createDefaultAdminIfNotExits(){
        Role adminRole = roleRepository.findByCode(RoleCode.ADMIN)
                        .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));
        for (int i = 1; i<=2; i++){
            String defaultEmail = "admin"+i+"@email.com";
            if (userRepository.existsByEmail(defaultEmail)){
                continue;
            }
            User user = new User();
            user.setFullName("Admin " + i);
            user.setEmail(defaultEmail);
            user.setPassword(passwordEncoder.encode("123456"));
            user.setRole(adminRole);
            userRepository.save(user);
            System.out.println("Default admin user " + i + " created successfully.");
        }
    }

    private void createDefaultUserIfNotExits(){
        Role userRole = roleRepository.findByCode(RoleCode.USER).get();
        for (int i = 1; i<=5; i++){
            String defaultEmail = "user"+i+"@email.com";
            if (userRepository.existsByEmail(defaultEmail)){
                continue;
            }
            User user = new User();
            user.setFullName("Npc" + i);
            user.setEmail(defaultEmail);
            user.setPassword(passwordEncoder.encode("123456"));
            user.setRole(userRole);
            userRepository.save(user);
            System.out.println("Default vet user " + i + " created successfully.");
        }
    }
}
