package com.example.test_2_j2ee.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class securityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // ====== PUBLIC: trang login + static resources (PHẢI ĐẶT ĐẦU TIÊN) ======
                .requestMatchers(
                    "/login",
                    "/login/**",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**",
                    "/favicon.ico",
                    "/error"
                ).permitAll()

                // ====== ADMIN pages ======
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")

                // ====== REST API ======
                .requestMatchers(HttpMethod.GET,
                    "/api/v1/products/**",
                    "/api/v1/categories/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST,
                    "/api/v1/products/**",
                    "/api/v1/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,
                    "/api/v1/products/**",
                    "/api/v1/categories/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE,
                    "/api/v1/products/**",
                    "/api/v1/categories/**").hasRole("ADMIN")

                // ====== Web MVC (Thymeleaf pages) - Yêu cầu đăng nhập ======
                .requestMatchers(
                    "/shop", "/shop/**",
                    "/cart", "/cart/**",
                    "/checkout", "/checkout/**",
                    "/order-success"
                ).authenticated()

                // Tất cả các request khác cần xác thực
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")        // Spring Security xử lý POST /login
                .defaultSuccessUrl("/shop", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}