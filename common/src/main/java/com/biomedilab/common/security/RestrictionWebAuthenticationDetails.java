package com.biomedilab.common.security;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.springframework.security.core.SpringSecurityCoreVersion;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.util.ClassUtils;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;

@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RestrictionWebAuthenticationDetails extends WebAuthenticationDetails {

    private static final long serialVersionUID = SpringSecurityCoreVersion.SERIAL_VERSION_UID;

    private final List<String> forwardedAddresses;

    public RestrictionWebAuthenticationDetails(HttpServletRequest request, List<String> forwardedAddresses) {
        super(request);
        this.forwardedAddresses = forwardedAddresses;
    }

    public static Optional<RestrictionWebAuthenticationDetails> cast(Object value) {
        return Optional.ofNullable(value)
            .filter(object -> ClassUtils.isAssignableValue(RestrictionWebAuthenticationDetails.class, object))
            .map(RestrictionWebAuthenticationDetails.class::cast);
    }
}
