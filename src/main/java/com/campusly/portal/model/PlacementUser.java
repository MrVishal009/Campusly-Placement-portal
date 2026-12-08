package com.campusly.portal.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="users")
public class PlacementUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=180) private String email;
    @Column(nullable=false) private String password;
    @Enumerated(EnumType.STRING) @Column(name="user_role", nullable=false) private Role role;
    @Column(nullable=false) private String fullName;
    @Column(nullable=false) private boolean enabled=true;
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    public Long getId(){return id;} public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public Role getRole(){return role;} public void setRole(Role v){role=v;}
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public boolean isEnabled(){return enabled;} public Instant getCreatedAt(){return createdAt;}
}
