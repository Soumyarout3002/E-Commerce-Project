package com.ecommerce.Ecom_Backend.Security.Jwt;

import com.ecommerce.Ecom_Backend.Security.service.UserDetailsImp;
import com.ecommerce.Ecom_Backend.Security.service.UserDetailsServiceImp;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImp userDetailsServiceImp;

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        logger.debug("JwtFilter called : {}",request.getRequestURI());
        try {
            String jwt=parseJwt(request);
            if (jwt!=null && jwtUtils.validateToken(jwt)){
                String username=jwtUtils.getUserFromJwtToken(jwt);

                UserDetails userDetails =userDetailsServiceImp.loadUserByUsername(username) ;

                UsernamePasswordAuthenticationToken authentication= new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());

                logger.debug("Roles from jwt:{}",userDetails.getAuthorities());

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);


            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication :{}",e);
        }

        filterChain.doFilter(request,response);
    }

    private String parseJwt(HttpServletRequest request) {
        String jwt=jwtUtils.getJwtFromCookie(request);
        logger.debug("JwtFilter,java:{}",jwt);
        return jwt;
    }
}
