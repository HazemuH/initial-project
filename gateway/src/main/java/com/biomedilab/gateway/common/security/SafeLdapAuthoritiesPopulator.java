package com.biomedilab.gateway.common.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.ldap.userdetails.LdapAuthoritiesPopulator;

import java.util.Collection;
import java.util.Collections;

@Slf4j
@RequiredArgsConstructor
public class SafeLdapAuthoritiesPopulator implements LdapAuthoritiesPopulator {

    private final LdapAuthoritiesPopulator delegate;

    @Override
    public Collection<? extends GrantedAuthority> getGrantedAuthorities(DirContextOperations userData, String username) {
        try {
            return delegate.getGrantedAuthorities(userData, username);
        } catch (Exception e) {
            log.warn("LDAP group lookup failed for user: {} - proceeding with empty authorities. Error: {}",
                username, e.getMessage());
            return Collections.emptyList();
        }
    }
}


