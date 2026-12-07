
package ru.kiselev.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.kiselev.entity.User;
import ru.kiselev.entity.UserRole;
import ru.kiselev.repository.UserRepository;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    @Autowired
    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)

                // Настройка доступа
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/registration",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        .requestMatchers("/account/**")
                        .hasAnyRole(
                                UserRole.USER.name(),
                                UserRole.ADMIN.name(),
                                UserRole.SUPER_ADMIN.name()
                        )

                        .requestMatchers("/admin/**")
                        .hasAnyRole(
                                UserRole.ADMIN.name(),
                                UserRole.SUPER_ADMIN.name()
                        )

                        // Доступ только для SUPER_ADMIN
                        .requestMatchers("/super-admin/**")
                        .hasRole(UserRole.SUPER_ADMIN.name())

                        .anyRequest().authenticated()
                )

                // Настройка авторизации
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/account", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // Настройка выхода
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                User user = userRepository
                        .findByEmailIgnoreCase(username)
                        .orElseThrow(
                                () -> new UsernameNotFoundException(
                                        "User with email = " + username + " not found"
                                )
                        );
                Set<SimpleGrantedAuthority> roles = Collections.singleton(
                       user.getRole().toAuthority()
                );

                return new org.springframework.security.core.userdetails.User(
                        user.getEmail(), user.getPassword(), roles
                );
            }
        };
    }
}
