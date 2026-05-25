package com.codeoftheweb.salvo.config;

import com.codeoftheweb.salvo.model.Player;
import com.codeoftheweb.salvo.repositories.PlayerRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.DispatcherType;

import java.util.UUID;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(
        PlayerRepository playerRepository,
        org.springframework.security.crypto.password.PasswordEncoder passwordEncoder
    ) {
        String dummyPassword = passwordEncoder.encode(UUID.randomUUID().toString());
        return (String username) -> {
            Player player = playerRepository.findByUserName(username);
            if (player != null) {
                return new User(player.getUserName(), player.getPassword(), AuthorityUtils.createAuthorityList("USER"));
            }
            return new User(username, dummyPassword, AuthorityUtils.createAuthorityList("USER"));
        };
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> configureAuthorization(auth));

        http.formLogin(form -> form
                .usernameParameter("username")
                .passwordParameter("password")
                .loginPage("/api/login")
                .successHandler((HttpServletRequest req, HttpServletResponse res, Authentication auth) ->
                    clearAuthenticationAttributes(req)
                )
                .failureHandler((HttpServletRequest req, HttpServletResponse res, AuthenticationException exc) ->
                    res.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                )
        );

        http.logout(logout -> logout
                .logoutUrl("/api/logout")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler())
        );

        http.csrf(csrf -> csrf.disable());

        http.exceptionHandling(ex -> ex.authenticationEntryPoint(
            (HttpServletRequest req, HttpServletResponse res, AuthenticationException exc) ->
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED)
        ));

        return http.build();
    }

    private static void configureAuthorization(
        AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth
    ) {
        auth.requestMatchers("/rest/**").hasAuthority("ADMIN");
        auth.requestMatchers(
            "/api/game_view/*",
            "/api/logout",
            "/web/game.html*",
            "/api/games/*/players",
            "/api/games/players/*/ships",
            "/api/games/players/*/salvoes"
        ).hasAuthority("USER");
        auth.requestMatchers("/web/grid.html", "/web/grid.png", "/web/placeShipsGrid.html*").hasAuthority("USER");
        auth.requestMatchers(
            "/web/dist/**",
            "/api/leaderboard",
            "/api/login",
            "/api/games",
            "/api/players",
            "/error",
            "/web/style/**",
            "/web/script/**",
            "/web/games.html"
        ).permitAll();
        auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
        auth.anyRequest().denyAll();
    }

    private static void clearAuthenticationAttributes(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        }
    }
}
