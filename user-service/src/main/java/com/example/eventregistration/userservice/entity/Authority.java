package com.example.eventregistration.userservice.entity;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity
@Table(name = "authorities")
public class Authority {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Role authority;
    
    // Constructors
    public Authority() {}
    
    public Authority(User user, Role authority) {
        this.user = user;
        this.authority = authority;
    }
    
    public Authority(User user, String authority) {
        this.user = user;
        this.authority = Role.valueOf(authority);
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Role getAuthority() {
        return authority;
    }
    
    public void setAuthority(Role authority) {
        this.authority = authority;
    }
    
    public void setAuthority(String authority) {
        this.authority = Role.valueOf(authority);
    }
    
    public String getAuthorityName() {
        return authority != null ? authority.name() : null;
    }
    
    @Override
    public String toString() {
        return "Authority{" +
                "id=" + id +
                ", authority='" + authority + '\'' +
                '}';
    }
}
