package com.eraytasay.service;

import com.eraytasay.db.entity.User;
import com.eraytasay.db.repository.IUserRepository;
import com.eraytasay.dto.UserSaveDto;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.logging.Logger;

@Component
public class UserService {
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    private final IUserRepository m_userRepository;
    private final PasswordEncoder m_passwordEncoder;

    public UserService(IUserRepository userRepository, PasswordEncoder passwordEncoder)
    {
        m_userRepository = userRepository;
        m_passwordEncoder = passwordEncoder;
    }

    public User saveUser(UserSaveDto userSaveDto)
    {
        var user = new User();

        user.username = userSaveDto.getUsername();
        user.nickname = user.username;
        user.password = m_passwordEncoder.encode(userSaveDto.getPassword());
        user.provider = "LOCAL";

        var res = m_userRepository.save(user);

        res.password = null;

        return res;
    }

    public Optional<User> findUserByUsernameAndProvider(String username, String provider)
    {
        return m_userRepository.findUserByUsernameAndProvider(username, provider);
    }

    public User findUserByAuthentication(Authentication authentication)
    {
        var username = authentication.getName();
        String provider;

        if (authentication instanceof OAuth2AuthenticationToken oauth2Token)
            provider = oauth2Token.getAuthorizedClientRegistrationId().toUpperCase();
        else
            provider = "LOCAL";

        LOGGER.info("User logged in using " + provider);

        var userOpt = m_userRepository.findUserByUsernameAndProvider(username, provider);

        assert userOpt.isPresent();

        return userOpt.get();
    }
}
