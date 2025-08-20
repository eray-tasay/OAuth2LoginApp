package com.eraytasay.security.config;

import com.eraytasay.security.oauth2.CustomOidcUserService;
import com.eraytasay.security.oauth2.OAuth2UserServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    private final OAuth2UserServiceImpl m_oauth2UserService;
    private final OidcUserService m_oidcUserService;

    public SecurityConfig(OAuth2UserServiceImpl oauth2UserService, OidcUserService oidcUserService)
    {
        m_oauth2UserService = oauth2UserService;
        m_oidcUserService = oidcUserService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        http.formLogin(c -> c
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
        );

        http.oauth2Login(c -> c
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .userInfoEndpoint(uc -> uc
                        .userService(m_oauth2UserService)
                        .oidcUserService(m_oidcUserService)
                )
        );

        http.authorizeHttpRequests(c -> c
                .requestMatchers("/login", "/register", "/images/*").permitAll()
                .anyRequest().authenticated());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
