package com.eraytasay.security.auth;

import com.eraytasay.db.repository.IUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {
    private final IUserRepository m_userRepository;

    public UserDetailsServiceImpl(IUserRepository userRepository)
    {
        m_userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        var user = m_userRepository.findUserByUsernameAndProvider(username, "LOCAL").orElseThrow(() -> createException(username));

        return User
                .withUsername(user.username)
                .password(user.password)
                .build();
    }

    private UsernameNotFoundException createException(String username)
    {
        return new UsernameNotFoundException("User %s is not found".formatted(username));
    }
}
