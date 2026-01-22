package com.gymtracker.service;

import com.gymtracker.model.dto.UserRegistrationDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.model.entity.WeekStreak;
import com.gymtracker.repository.UserRepository;
import com.gymtracker.repository.WeekStreakRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final WeekStreakRepository weekStreakRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, WeekStreakRepository weekStreakRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.weekStreakRepository = weekStreakRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }

        User user = new User(dto.getUsername(), passwordEncoder.encode(dto.getPassword()));
        user = userRepository.save(user);

        WeekStreak streak = new WeekStreak(user);
        weekStreakRepository.save(streak);

        return user;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Transactional
    public void deleteAllUserData(User user) {
        weekStreakRepository.findByUser(user).ifPresent(weekStreakRepository::delete);
        userRepository.delete(user);
    }
}
