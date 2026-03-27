package com.ecommerce.Ecom_Backend.Controller;

import com.ecommerce.Ecom_Backend.Models.Role;
import com.ecommerce.Ecom_Backend.Models.RoleNames;
import com.ecommerce.Ecom_Backend.Models.User;
import com.ecommerce.Ecom_Backend.Repository.RoleRepository;
import com.ecommerce.Ecom_Backend.Repository.UserRepository;
import com.ecommerce.Ecom_Backend.Security.Jwt.JwtUtils;
import com.ecommerce.Ecom_Backend.Security.Request.LoginRequest;
import com.ecommerce.Ecom_Backend.Security.Request.SignUpRequest;
import com.ecommerce.Ecom_Backend.Security.Response.MessageResponse;
import com.ecommerce.Ecom_Backend.Security.Response.UserInfoResponse;
import com.ecommerce.Ecom_Backend.Security.service.UserDetailsImp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder ;
    @PostMapping("/signin")
    public ResponseEntity<?>userSingin(@RequestBody LoginRequest request){
        Authentication authentication;
        try {
            authentication=authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(),request.getPassword()));
        } catch (AuthenticationException e) {
            Map<String, Object>map=new HashMap<>();
            map.put("message","Bad credentials");
            map.put("status",false);
            return new ResponseEntity<Object>(map, HttpStatus.OK);
        }
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailsImp  userDetailsImp=(UserDetailsImp) authentication.getPrincipal();

        ResponseCookie jwtcookie=jwtUtils.generateJwtCookie(userDetailsImp) ;
        List<String>roles=userDetailsImp.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toList());

        UserInfoResponse response=new UserInfoResponse(userDetailsImp.getId(),
                userDetailsImp.getUsername(),jwtcookie.toString(),roles);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,jwtcookie.toString()).body(response);
    }

    @PostMapping("/signup")
    public ResponseEntity<?>signup(@Valid @RequestBody SignUpRequest request){
        if(userRepository.existsByUsername(request.getUsername())){
            return ResponseEntity.badRequest().body(new MessageResponse("Username is already exist!!"));

        }
        if(userRepository.existsByEmail(request.getEmail())){
            return ResponseEntity.badRequest().body(new MessageResponse("Email is already exist!!"));

        }

        User user=new User(request.getUsername(),request.getEmail(),
                encoder.encode(request.getPassword()));

        Set<String>strole=request.getRoles();
        Set<Role>roles=new HashSet<>();

        if (strole==null){
            Role userRole=roleRepository.findByRoleName(RoleNames.ROLE_USER)
                    .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Role not Found"));
            roles.add(userRole);

        }else {

            strole.forEach(role->{


                switch (role){
                    case "admin" :
                        Role adminRole=roleRepository.findByRoleName(RoleNames.ROLE_ADMIN)
                                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"role is not Found"));
                        roles.add(adminRole);
                        break;
                    case "seller" :
                        Role sellerRole=roleRepository.findByRoleName(RoleNames.ROLE_SELLER)
                                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"role is not Found"));
                        roles.add(sellerRole);
                        break;
                    default:
                        Role userRole=roleRepository.findByRoleName(RoleNames.ROLE_USER)
                                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"role is not Found"));
                        roles.add(userRole);
                }
                    }
            );
        }
        user.setRoles(roles);
        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse("User register successfully"));
    }
    @GetMapping("/username")
    public String currentUserName(Authentication authentication){
        if (authentication==null){
            return authentication.getName();
        }else
            return"";
    }
    @GetMapping("/user")
    public ResponseEntity<?>getuserDetails(Authentication authentication) {
        UserDetailsImp userDetails= (UserDetailsImp) authentication.getPrincipal();

        List<String>roles=userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).collect(Collectors.toList());
        UserInfoResponse response=new UserInfoResponse(userDetails.getId(),
                userDetails.getUsername(),roles);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/signout")
    public ResponseEntity<?>signout(){
        ResponseCookie cookie=jwtUtils.getCleanJwtCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie.toString())
                .body(new MessageResponse("signed out  !!"));
    }
}
