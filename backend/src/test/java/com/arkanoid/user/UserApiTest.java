package com.arkanoid.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class UserApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvcTester mvc;

    @Autowired
    UserRepository userRepository;

    @BeforeEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void register_returns201() {
        assertThat(register("an", "An"))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.username").isEqualTo("an");
    }

    // TODO: trùng username → 409, $.code = USERNAME_TAKEN
    @Test
    void username_taken409(){
        register("an", "An");
        assertThat(register("an", "An1")).hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.code").isEqualTo("USERNAME_TAKEN");
    }
    // TODO: trùng nickname → 409, $.code = NICKNAME_TAKEN
    @Test
    void nickname_taken409(){
        register("an", "An");
        assertThat(register("an1", "An")).hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.code").isEqualTo("NICKNAME_TAKEN");
    }

    // TODO: username trống → 400, $.code = VALIDATION_FAILED
    @Test
    void username_not_blank400(){
        assertThat(register("", "An")).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.code").isEqualTo("VALIDATION_FAILED");
    }

    private MvcTestResult register(String username, String nickname) {
        return mvc.post().uri("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "password": "matkhau123", "nickname": "%s"}
                        """.formatted(username, nickname))
                .exchange();
    }
}
