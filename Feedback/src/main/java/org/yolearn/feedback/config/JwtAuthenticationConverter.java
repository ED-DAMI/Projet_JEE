package org.yolearn.feedback.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.yolearn.feedback.security.UserPrincipal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // Extraire les informations du JWT Keycloak
        Long userId = extractUserId(jwt);
        String username = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        List<String> roles = extractRoles(jwt);
        
        // Créer le UserPrincipal
        UserPrincipal userPrincipal = UserPrincipal.builder()
                .id(userId)
                .username(username)
                .email(email)
                .roles(roles)
                .build();
        
        // Créer les authorities Spring Security
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : roles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        
        return new JwtAuthenticationToken(jwt, authorities, username);
    }
    
    private Long extractUserId(Jwt jwt) {
        // Essayer différents formats
        Object userIdClaim = jwt.getClaim("userId");
        if (userIdClaim == null) {
            userIdClaim = jwt.getClaim("user_id");
        }
        if (userIdClaim == null) {
            userIdClaim = jwt.getClaim("sub");
        }
        
        if (userIdClaim instanceof Number) {
            return ((Number) userIdClaim).longValue();
        } else if (userIdClaim instanceof String) {
            try {
                return Long.parseLong((String) userIdClaim);
            } catch (NumberFormatException e) {
                return (long) userIdClaim.hashCode();
            }
        }
        
        return 1L;
    }
    
    @SuppressWarnings("unchecked")
    private List<String> extractRoles(Jwt jwt) {
        List<String> roles = new ArrayList<>();
        
        // Format Keycloak : realm_access.roles
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            List<String> realmRoles = (List<String>) realmAccess.get("roles");
            roles.addAll(realmRoles);
        }
        
        // Format Keycloak : resource_access
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null) {
            for (Object clientRoles : resourceAccess.values()) {
                if (clientRoles instanceof Map) {
                    Object rolesObj = ((Map<String, Object>) clientRoles).get("roles");
                    if (rolesObj instanceof List) {
                        roles.addAll((List<String>) rolesObj);
                    }
                }
            }
        }
        
        return roles;
    }
}