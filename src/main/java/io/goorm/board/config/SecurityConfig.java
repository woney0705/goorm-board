package io.goorm.board.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Slf4j
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/posts", "/auth/signup", "/auth/login").permitAll()
                        .requestMatchers("/static/**", "/css/**", "/js/**", "/image/**", "/favicon.*").permitAll()
                        .requestMatchers("/posts/[0-9]+").permitAll()
                        .requestMatchers("/posts/new", "/posts/*/edit", "/posts/*/delete").authenticated()
                        .requestMatchers("/auth/profile").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/posts", true)
                        .failureUrl("/auth/login?error=ture")
                        .successHandler((request, response, authentication) -> {
                            log.info("로그인 성공: user={}, authoritites={}",
                                    authentication.getName(), authentication.getAuthorities());
                            response.sendRedirect("/posts");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                );

        return http.build();

    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
