package com.example.graphql.repository;

import com.example.graphql.model.Movie;
import com.example.graphql.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByCategory(Category category);
}
