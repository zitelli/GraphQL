package com.example.graphql.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private Integer runtime;       // minutes
    private Double viewRanking;    // score

    @ManyToMany(mappedBy = "moviesWatched")
    private List<Client> clients = new ArrayList<>();
    
    @Enumerated(EnumType.STRING)
    private Category category;

    public Movie(String title, Integer runtime, Double viewRanking, Category category) {
        this.title = title;
        this.runtime = runtime;
        this.viewRanking = viewRanking;
        this.category = category;
    }
}