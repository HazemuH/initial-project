package com.biomedilab.common.security;

import com.biomedilab.common.exception.RestrictedException;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.util.matcher.IpAddressMatcher;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Setter
@Getter
@Slf4j
public class SobatbisnisAuthenticationProvider extends DaoAuthenticationProvider {

    private List<String> authorities;

    private List<IpAddressMatcher> ipAddressMatchers;

    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails,
                                                  UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
        RestrictionWebAuthenticationDetails.cast(authentication.getDetails())
            .map(restrictionWebAuthenticationDetails ->
                validateIpAddresses(restrictionWebAuthenticationDetails, userDetails))
            .orElseGet(() -> validateAuthorities(userDetails));
        super.additionalAuthenticationChecks(userDetails, authentication);
    }

    private RestrictionWebAuthenticationDetails validateIpAddresses(
        RestrictionWebAuthenticationDetails restrictionWebAuthenticationDetails, UserDetails userDetails) {
        List<String> ipAddresses = Stream.concat(restrictionWebAuthenticationDetails.getForwardedAddresses().stream(),
            Stream.of(restrictionWebAuthenticationDetails.getRemoteAddress())).collect(Collectors.toList());
        boolean ipAddressesRestricted = ipAddresses.stream()
            .anyMatch(ipAddress -> ipAddressMatchers.stream()
                .noneMatch(ipAddressMatcher -> ipAddressMatcher.matches(ipAddress)));
        if (ipAddressesRestricted) {
            String message = "Basic authentication is restricted";
            log.info(message + String.format(" (%s) (%s)", userDetails.getUsername(), ipAddresses));
            throw new RestrictedException(message);
        }
        return restrictionWebAuthenticationDetails;
    }

    private RestrictionWebAuthenticationDetails validateAuthorities(UserDetails userDetails) {
        Set<String> userAuthorities = AuthorityUtils.authorityListToSet(userDetails.getAuthorities());
        boolean userRestricted = authorities.stream().anyMatch(userAuthorities::contains);
        if (userRestricted) {
            String message = "User account is restricted";
            log.info(message + String.format(" (%s) (%s)", userDetails.getUsername(), userAuthorities));
            throw new RestrictedException(message);
        }
        return null;
    }
}
