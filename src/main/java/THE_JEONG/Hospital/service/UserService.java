package THE_JEONG.Hospital.service;

import THE_JEONG.Hospital.dto.UserDto;
import THE_JEONG.Hospital.entity.User;
import THE_JEONG.Hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void register(UserDto dto) {
        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role("U") // 기본 손님으로
                .createdAt(LocalDateTime.now())
                .build();
        userRepository.save(user);
    }
}