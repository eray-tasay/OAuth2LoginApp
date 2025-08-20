package com.eraytasay.security.oauth2;

import com.eraytasay.db.entity.User;
import com.eraytasay.db.repository.IUserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
public class OAuth2UserServiceImpl implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    private static final Logger LOGGER = Logger.getLogger(OAuth2UserServiceImpl.class.getName());

    private final IUserRepository m_userRepository;

    public OAuth2UserServiceImpl(IUserRepository userRepository)
    {
        m_userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException
    {
        var delegate = new DefaultOAuth2UserService();
        var oauth2User = delegate.loadUser(userRequest);

        var registrationId = userRequest.getClientRegistration().getRegistrationId();
        String username = null;
        String nickname = null;

        LOGGER.info("userinfo endpoint of the %s authorization server is queried".formatted(registrationId));

        logUserInfo(oauth2User);

        if (registrationId.equals("github")) {
            username = oauth2User.<Integer>getAttribute("id").toString();
            nickname = oauth2User.getAttribute("login");
        }

        LOGGER.info("username: %s, nickname: %s".formatted(username, nickname));

        var provider = registrationId.toUpperCase();
        var userOpt = m_userRepository.findUserByUsernameAndProvider(username, provider);

        if (userOpt.isEmpty()) {
            var user = new User();

            user.username = username;
            user.nickname = nickname;
            user.password = "";
            user.provider = registrationId.toUpperCase();

            m_userRepository.save(user);

            LOGGER.info("User of %s is saved".formatted(registrationId));
        }

        return oauth2User;
    }

    private void logUserInfo(OAuth2User user)
    {
        var attributes = user.getAttributes();
        var sb = new StringBuilder("\n{");

        for (var key : attributes.keySet())
            sb.append("\t%s: %s\n".formatted(key, attributes.get(key)));

        sb.append("}");

        LOGGER.info(sb.toString());
    }
}
