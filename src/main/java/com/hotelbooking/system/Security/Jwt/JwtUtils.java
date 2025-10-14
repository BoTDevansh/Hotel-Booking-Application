package com.hotelbooking.system.Security.Jwt;

import com.hotelbooking.system.Security.user.HotelUserDetails;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.support.PageableUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.StringUtils;

import java.security.Key;
import java.util.*;


@Getter
@Setter
@Configuration("jwtConfigProps")
@ConfigurationProperties(prefix = "jwt")
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    private String secret;
    private Long expiration;

    public String getJwtTokenForUser(Authentication authentication){
        HotelUserDetails userPrinciple = (HotelUserDetails) authentication.getPrincipal();
        List<String> roles = userPrinciple.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

        return Jwts.builder()
                .setSubject(userPrinciple.getEmail())
                .claim("roles",roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime()+expiration))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Key key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }


    public String parseJwt(HttpServletRequest request){
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")){
            return header.substring(7);
        }
        return null;
    }

    public String getUsernameFromJwt(String jwt){
        Claims claims = getClaimsFromJwt(jwt);
        return claims.getSubject();
    }

    public List<String> getRolesFromJwt(String jwt){
        Claims claims = getClaimsFromJwt(jwt);
        return claims.get("roles",List.class);
    }

    public Claims getClaimsFromJwt(String jwt){
        return Jwts.parserBuilder().
                setSigningKey(key()).
                build().
                parseClaimsJws(jwt).
                getBody();
    }


    public boolean validateToken(String token){
        try {
            Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);
            return true;
        }
        catch (io.jsonwebtoken.security.SignatureException e){
            logger.error("Invalid JWT signature: {}", e.getMessage());
        }
        catch (MalformedJwtException e){
            logger.error("Invalid JWT token : {}",e.getMessage());
        }
        catch (ExpiredJwtException e){
            logger.error("Expired JWT exception : {}",e.getMessage());
        }
        catch (UnsupportedJwtException e){
            logger.error("Unsupported JWT token: {}",e.getMessage());
        }
        catch (IllegalArgumentException e){
            logger.error("JWT is empty or null");
        }
        return false;
    }


}
