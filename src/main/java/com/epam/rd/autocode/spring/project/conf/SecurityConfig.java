package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.security.JwtAuthenticationFilter;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.impl.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider memoryProvider(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("admin@bookstore.com")
                .password(encoder.encode("Admin123"))
                .roles("ADMIN")
                .build();
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(new InMemoryUserDetailsManager(admin));
        p.setPasswordEncoder(encoder);
        return p;
    }

    @Bean
    public AuthenticationProvider dbProvider(CustomUserDetailsService dbUsers, PasswordEncoder encoder) {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(dbUsers);
        p.setPasswordEncoder(encoder);
        return p;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           @Qualifier("memoryProvider") AuthenticationProvider memoryProvider,
                                           @Qualifier("dbProvider") AuthenticationProvider dbProvider,
                                           JwtAuthenticationFilter jwtFilter,
                                           JwtService jwtService) throws Exception {
        http
                .authenticationProvider(memoryProvider)
                .authenticationProvider(dbProvider)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(antMatcher("/login"), antMatcher("/error"), antMatcher("/h2-console/**")).permitAll()
                        .requestMatchers(antMatcher("/clients/**"), antMatcher("/employees/**"))
                        .hasAnyRole("EMPLOYEE", "ADMIN")
                        .requestMatchers(
                                antMatcher("/books/new"),
                                antMatcher("/books/*/edit"),
                                antMatcher("/books/*/delete"),
                                antMatcher("/orders/pending"),
                                antMatcher("/orders/*/confirm"),
                                antMatcher("/orders/confirmed"),
                                antMatcher("/profile/employee")).hasRole("EMPLOYEE")
                        .requestMatchers(
                                antMatcher("/cart/**"),
                                antMatcher("/orders/my"),
                                antMatcher("/profile/client"),
                                antMatcher("/profile/delete")).hasRole("CUSTOMER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            String token = jwtService.generateToken(
                                    authentication.getName(), authentication.getAuthorities());
                            response.addHeader(HttpHeaders.SET_COOKIE, jwtService.createCookie(token).toString());
                            response.sendRedirect("/books");
                        })
                        .failureHandler((request, response, ex) ->
                                response.sendRedirect(ex instanceof LockedException ? "/login?blocked" : "/login?error"))
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .deleteCookies(JwtService.COOKIE_NAME)
                        .permitAll())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(new CookieCsrfTokenRepository())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        .ignoringRequestMatchers(antMatcher("/h2-console/**")))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
