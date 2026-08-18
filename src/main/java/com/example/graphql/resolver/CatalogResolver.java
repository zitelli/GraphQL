package com.example.graphql.resolver;

import com.example.graphql.model.Category;
import com.example.graphql.model.Movie;
import com.example.graphql.repository.MovieRepository;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
@DgsComponent
public class CatalogResolver {

    private final MovieRepository movieRepository;

    public CatalogResolver(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // ---------- QUERIES ----------

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public List<Movie> movies() {
        return movieRepository.findAll();
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public Optional<Movie> movie(@InputArgument("id") Long id) {
        return movieRepository.findById(id);
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public List<Movie> moviesByCategory(@InputArgument("category") Category category) {
        return movieRepository.findByCategory(category);
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public Category[] categories() {
        return Category.values();
    }

    // ---------- MUTATIONS ----------

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public Movie createMovie(@InputArgument("input") MovieInput input) {
        Movie movie = new Movie(
                input.getTitle(),
                input.getRuntime(),
                input.getViewRanking(),
                input.getCategory()
        );
        return movieRepository.save(movie);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public Movie updateMovie(@InputArgument("id") Long id,
                             @InputArgument("input") MovieUpdateInput input) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found with ID: " + id));

        if (input.getTitle() != null) movie.setTitle(input.getTitle());
        if (input.getRuntime() != null) movie.setRuntime(input.getRuntime());
        if (input.getViewRanking() != null) movie.setViewRanking(input.getViewRanking());
        if (input.getCategory() != null) movie.setCategory(input.getCategory());

        return movieRepository.save(movie);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public boolean deleteMovie(@InputArgument("id") Long id) {
        if (movieRepository.existsById(id)) {
            movieRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // ---------- Input Classes (no annotations needed!) ----------
    // DGS will map by name: MovieInput -> input type in schema

    public static class MovieInput {
        private String title;
        private Integer runtime;
        private Double viewRanking;
        private Category category;

        // getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getRuntime() { return runtime; }
        public void setRuntime(Integer runtime) { this.runtime = runtime; }
        public Double getViewRanking() { return viewRanking; }
        public void setViewRanking(Double viewRanking) { this.viewRanking = viewRanking; }
        public Category getCategory() { return category; }
        public void setCategory(Category category) { this.category = category; }
    }

    public static class MovieUpdateInput {
        private String title;
        private Integer runtime;
        private Double viewRanking;
        private Category category;

        // getters and setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getRuntime() { return runtime; }
        public void setRuntime(Integer runtime) { this.runtime = runtime; }
        public Double getViewRanking() { return viewRanking; }
        public void setViewRanking(Double viewRanking) { this.viewRanking = viewRanking; }
        public Category getCategory() { return category; }
        public void setCategory(Category category) { this.category = category; }
    }
}