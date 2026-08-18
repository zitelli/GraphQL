package com.example.graphql.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String ip;

    @Enumerated(EnumType.STRING)
    private ClientStatus status;

    @ManyToMany
    @JoinTable(
        name = "client_movie",
        joinColumns = @JoinColumn(name = "client_id"),
        inverseJoinColumns = @JoinColumn(name = "movie_id")
    )
    private List<Movie> moviesWatched = new ArrayList<>();

    public Client(String name, String address, String ip, ClientStatus status) {
        this.name = name;
        this.address = address;
        this.ip = ip;
        this.status = status;
    }
}