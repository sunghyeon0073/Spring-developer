package me.ming.springdeveloper.config.jwt;

import io.jsonwebtoken.Jwts;
import me.ming.springdeveloper.dao.User;
import me.ming.springdeveloper.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class TokenProviderTest {
    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtProperties jwtProperties;

    @DisplayName("generateToken(): 유저 정보와 만료 기간을 전달해 토큰을 생성")
    @Test
    public void generateToken() {
        // given
        User testUser = userRepository
                .save(User.builder().email("user@gmail.com")
                        .password("test").build());

        // when
        String token = tokenProvider.generateToken(testUser, Duration.ofDays(14));

        // then
        Long userId = Jwts.parser().setSigningKey(jwtProperties.getSecretKey())
                .parseClaimsJws(token)
                .getBody()
                .get("id", Long.class);

        assertThat(userId).isEqualTo(testUser.getId());
    }
    @DisplayName("validToken():  만료된 토큰인 경우에 유효성 검증에 실패")
    @Test
    void validToken_invalidToken() {
        // given
        String token = JwtFactory.builder()
                .expirestAt(new Date(new Date().getTime() - Duration.ofDays(7).toMillis()))
                .build()
                .createdToken(jwtProperties);

        // when
        boolean result = tokenProvider.validateToken(token);

        // then
        assertThat(result).isFalse();

    }

    @DisplayName("validateToken(): 유효한 토큰인 경우에 유효성 검증에 성공함")
    @Test
    void validateToken_validToken() {
        // given
        String token = JwtFactory.withDefaultValues().createdToken(jwtProperties);

        // when
        boolean result = tokenProvider.validateToken(token);

        // then
        assertThat(result).isTrue();
    }
}
