package com.biomedilab.gateway.auth.config;

import com.biomedilab.gateway.auth.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;

/**
 * LDAP provider that only authenticates users present in local DB.
 * Prevents unintended LDAP login for unknown users. LDAP is used strictly
 * for credential verification; authorization comes from DB.
 */
@Slf4j
public class GatedLdapAuthenticationProvider extends LdapAuthenticationProvider {

    private final UserRepository userRepository;

    public GatedLdapAuthenticationProvider(UserRepository userRepository,
                                           org.springframework.security.ldap.authentication.BindAuthenticator bindAuthenticator,
                                           org.springframework.security.ldap.userdetails.LdapAuthoritiesPopulator authoritiesPopulator) {
        super(bindAuthenticator, authoritiesPopulator);
        this.userRepository = userRepository;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (authentication instanceof UsernamePasswordAuthenticationToken) {
            String username = String.valueOf(authentication.getPrincipal());
            boolean exists = userRepository.existsByUsername(username);
            if (!exists) {
                log.warn("LDAP authentication blocked: local user not found for username: {}", username);
                throw new UsernameNotFoundException("User not provisioned: " + username);
            }
        }
        return super.authenticate(authentication);
    }
}


