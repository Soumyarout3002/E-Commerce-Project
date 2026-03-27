package com.ecommerce.Ecom_Backend.Models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userid;
    @NotBlank
    @Size(max=20)
    @Column(name = "username")
    private String username;

    @NotBlank
    @Size(max = 100)
    @Column(name = "email")
    private String email;

    @NotBlank
    @Size(max = 100)
    @Column(name = "password")
    private String password;

    @ManyToMany(cascade =CascadeType.ALL,fetch = FetchType.EAGER)
    private Set<Role>roles=new HashSet<>();

    @OneToMany(mappedBy = "user",cascade =CascadeType.ALL,
            orphanRemoval = true)
    private List<Address>addresses=new ArrayList<>();

    @ToString.Exclude
    @OneToOne(mappedBy = "user",cascade =CascadeType.ALL,orphanRemoval = true)
    private Cart cart;

    @ToString.Exclude
    @OneToMany(mappedBy = "seller",cascade =CascadeType.ALL,orphanRemoval = true)
    private Set<Product>products;


    public User(String username, @Email String email,  String password) {
        this.username=username;
        this.email=email;
        this.password=password;

    }
}
