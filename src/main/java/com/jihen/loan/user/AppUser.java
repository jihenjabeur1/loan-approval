package com.jihen.loan.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class AppUser {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String username;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role ;

    protected AppUser(){}
    public AppUser(String username, String fullName, Role role){
        this.username=username;
        this.fullName=fullName;
        this.role=role;
    }
    public String getUsername(){return username;}
    public String getFullName(){return fullName;}
    public Role getRole(){return role;} 
    
}
