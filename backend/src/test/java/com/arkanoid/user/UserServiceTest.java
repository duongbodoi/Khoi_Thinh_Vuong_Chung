package com.arkanoid.user;

import com.arkanoid.user.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @InjectMocks
    UserService userService;

    @Test
    void register_savesHashedPassword() {
        // chuẩn bị
        var request = new RegisterRequest("duong","duong123","duongbomoi");
        when(passwordEncoder.encode("duong123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        // Thực hiện
        userService.register(request);

        // Kiểm tra
        var captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("HASH");


    }
    @Test
    void register_throws_whenUsernameTaken() {
        // Chuẩn bị
        var request = new RegisterRequest("duong", "duong123", "duongbomoi");
        when(userRepository.existsByUsername("duong")).thenReturn(true);

        // Thực hiện + kiểm tra
        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(UsernameTakenException.class);
        verify(userRepository, never()).save(any());
    }
    @Test
    void register_throws_whenNicknameTaken(){
        // Chuẩn bị
        var request = new RegisterRequest("duong", "duong123", "duongbomoi");
        when(userRepository.existsByNickname("duongbomoi")).thenReturn(true);

        // Thực hiện + kiểm tra
        assertThatThrownBy(() -> userService.register(request))
                .isInstanceOf(NicknameTakenException.class);
        verify(userRepository, never()).save(any());
    }

}
