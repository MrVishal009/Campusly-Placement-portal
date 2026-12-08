package com.campusly.portal.auth;

import com.campusly.portal.model.*;
import com.campusly.portal.repo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final UserRepository users; private final StudentProfileRepository profiles; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository u,StudentProfileRepository p,PasswordEncoder e,JwtService j){users=u;profiles=p;encoder=e;jwt=j;}
 public record RegisterRequest(@NotBlank @Email String email,@NotBlank @Size(min=8,max=100) String password,@NotBlank @Size(max=100) String fullName,@NotNull Role role){}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> register(@Valid @RequestBody RegisterRequest req){
  if(req.role()==Role.ADMIN)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin accounts are provisioned by the placement cell");
  if(users.existsByEmailIgnoreCase(req.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
  PlacementUser user=new PlacementUser();user.setEmail(req.email().trim().toLowerCase());user.setPassword(encoder.encode(req.password()));user.setRole(req.role());user.setFullName(req.fullName().trim());user=users.save(user);
  if(user.getRole()==Role.STUDENT){StudentProfile p=new StudentProfile();p.setUser(user);p.setBacklogs(0);profiles.save(p);}
  return Map.of("token",jwt.issue(user),"tokenType","Bearer","user",Map.of("id",user.getId(),"name",user.getFullName(),"email",user.getEmail(),"role",user.getRole()));
 }
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody LoginRequest req){
  PlacementUser user=users.findByEmailIgnoreCase(req.email()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(req.password(),user.getPassword()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  return Map.of("token",jwt.issue(user),"tokenType","Bearer","user",Map.of("id",user.getId(),"name",user.getFullName(),"email",user.getEmail(),"role",user.getRole()));
 }
}
