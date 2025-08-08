package com.virtustrike.gaming.pvt.software.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;
import com.virtustrike.gaming.pvt.software.security.model.TokenClaim;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class TokenProvider {

	private final String secretKey = "VirtuStrikeSecretKey-YourSecretShouldBeStrong!";
	private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

	private SecretKey getSignKey() {
		byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public void generateToken(HttpServletResponse response, String firstName, String lastName, String email,
			Integer userId, String mobileNumber, List<String> roleList) {
		try {
			String token = generateTokenReturnString(firstName, lastName, email, userId, mobileNumber, roleList);
			response.addHeader("token", token);
		} catch (Exception e) {
			log.error("❌ Failed to generate token for user: {}", email, e);
		}
	}

	public String generateTokenReturnString(String firstName, String lastName, String email, Integer userId,
			String mobileNumber, List<String> roleList) {
        // Prefix all roles with "ROLE_" to match Spring Security expectation
		List<String> springRoles = roleList.stream()
				.map(role -> role.toUpperCase().startsWith("ROLE_") ? role.toUpperCase() : "ROLE_" + role.toUpperCase())
				.toList();

		return Jwts.builder()
				.claim("firstName", firstName)
				.claim("lastName", lastName)
				.claim("email", email)
				.claim("userId", userId)
				.claim("mobileNumber", mobileNumber)
				.claim("roles", springRoles) 																
				.setSubject(email).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
				.signWith(getSignKey(), SignatureAlgorithm.HS256).compact();
	}

	public TokenClaim getClaims(String token) {
	    try {
	        Claims claims = Jwts.parserBuilder()
	                .setSigningKey(getSignKey())
	                .build()
	                .parseClaimsJws(token)
	                .getBody();

	        TokenClaim claim = new TokenClaim();
	        claim.setFirstName(claims.get("firstName", String.class));
	        claim.setLastName(claims.get("lastName", String.class));
	        claim.setEmail(claims.get("email", String.class));
	        claim.setMobileNumber(claims.get("mobileNumber", String.class));
	        claim.setUserId(claims.get("userId", Integer.class));

	        Object roles = claims.get("roles"); 
	        if (roles instanceof List<?>) {
	            claim.setRoleList((List<String>) roles);
	        }

	        return claim;

	    } catch (ExpiredJwtException e) {
	        log.warn("⚠️ Token has expired: {}", e.getMessage());
	    } catch (JwtException e) {
	        log.error("❌ Failed to parse JWT token claims: {}", e.getMessage());
	    } catch (Exception e) {
	        log.error("❌ Unexpected error while parsing token claims", e);
	    }
	    return null;
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token);
			return true;

		} catch (SignatureException e) {
			log.error("❌ Invalid signature in JWT token", e);
		} catch (MalformedJwtException e) {
			log.error("❌ Malformed JWT token", e);
		} catch (ExpiredJwtException e) {
			log.warn("⚠️ JWT token has expired", e);
		} catch (UnsupportedJwtException e) {
			log.error("❌ Unsupported JWT token", e);
		} catch (IllegalArgumentException e) {
			log.error("❌ Token claims string is empty", e);
		}
		return false;
	}

	public boolean isTokenExpired(String token) {
		try {
			Claims claims = Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token).getBody();
			return claims.getExpiration().before(new Date());

		} catch (ExpiredJwtException e) {
			log.info("ℹ️ Token is already expired.");
			return true;
		} catch (JwtException e) {
			log.error("❌ Error checking token expiration", e);
			return true;
		}
	}
}