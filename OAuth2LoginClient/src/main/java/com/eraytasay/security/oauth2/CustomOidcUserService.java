package com.eraytasay.security.oauth2;

import com.eraytasay.db.entity.User;
import com.eraytasay.db.repository.IUserRepository;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.logging.Logger;

@Service
public class CustomOidcUserService extends OidcUserService {
    private static final Logger LOGGER = Logger.getLogger(CustomOidcUserService.class.getName());

    private final IUserRepository m_userRepository;

    public CustomOidcUserService(IUserRepository userRepository)
    {
        m_userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException
    {
        var oidcUser = super.loadUser(userRequest);
        var registrationId = userRequest.getClientRegistration().getRegistrationId();

        String username = null;
        String nickname = null;

        LOGGER.info("userinfo endpoint of the %s authorization server is queried".formatted(registrationId));

        logUserInfo(oidcUser);

        // Get the username and nickname based on the provider
        if (registrationId.equals("google")) {
            username = oidcUser.getAttribute("sub");
            nickname = oidcUser.getAttribute("name");
        }
        else if (registrationId.equals("my_authorization_server")) {
            username = oidcUser.getAttribute("sub");
            nickname = username;
        }

        LOGGER.info("username: %s, nickname: %s".formatted(username, nickname));

        var provider = registrationId.toUpperCase();
        var userOpt = m_userRepository.findUserByUsernameAndProvider(username, provider);

        if (userOpt.isEmpty()) {
            // Save the new user
            var user = new User();

            user.username = username;
            user.nickname = nickname;
            user.password = "";
            user.provider = registrationId.toUpperCase();

            m_userRepository.save(user);

            LOGGER.info("User of %s is saved".formatted(registrationId));
        }

        return oidcUser;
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
