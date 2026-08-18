package com.example.graphql.config;

import com.example.graphql.model.Category;
import com.example.graphql.model.Client;
import com.example.graphql.model.ClientStatus;
import com.example.graphql.model.Movie;
import com.example.graphql.repository.ClientRepository;
import com.example.graphql.repository.MovieRepository;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final ClientRepository clientRepository;
    
    public DataLoader(MovieRepository movieRepository, ClientRepository clientRepository) {
        this.movieRepository = movieRepository;
        this.clientRepository = clientRepository;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Clear existing (if any)
        movieRepository.deleteAll();

        // Seed with diverse movies
        movieRepository.save(new Movie("The Matrix", 136, 8.7, Category.ACTION));
        movieRepository.save(new Movie("The Godfather", 175, 9.2, Category.DRAMA));
        movieRepository.save(new Movie("The Hangover", 100, 7.7, Category.COMEDY));
        movieRepository.save(new Movie("The Conjuring", 112, 7.5, Category.HORROR));
        movieRepository.save(new Movie("Interstellar", 169, 8.6, Category.ADVENTURE));
        movieRepository.save(new Movie("Pride and Prejudice", 129, 8.1, Category.ROMANCE));
        movieRepository.save(new Movie("Gone Girl", 149, 8.1, Category.SUSPENSE));
        movieRepository.save(new Movie("The Martian", 144, 8.0, Category.FICTION));
        movieRepository.save(new Movie("The Shining", 146, 8.4, Category.HORROR));
        movieRepository.save(new Movie("The Dark Knight", 152, 9.0, Category.ACTION));

        System.out.println("🌱 Sample movies seeded.");
        
        // Create clients
        Client client1 = new Client("John Doe", "123 Main St", "192.168.1.10", ClientStatus.ACTIVE);
        Client client2 = new Client("Jane Smith", "456 Oak Ave", "192.168.1.20", ClientStatus.SUSPENDED);
        Client client3 = new Client("Alice Johnson", "789 Pine Blvd", "192.168.1.30", ClientStatus.ACTIVE);        
        
        
        // Assign some movies (assuming movies with IDs 1,2,3 exist after seeding)
        // You can retrieve movies by ID or title; here we fetch all and pick some.
        List<Movie> allMovies = movieRepository.findAll();
        if (allMovies.size() >= 3) {
            client1.setMoviesWatched(List.of(allMovies.get(0), allMovies.get(1)));
            client2.setMoviesWatched(List.of(allMovies.get(2)));
            client3.setMoviesWatched(List.of(allMovies.get(0), allMovies.get(2), allMovies.get(3)));
        }

        clientRepository.saveAll(List.of(client1, client2, client3));

        System.out.println("🌱 Sample clients seeded.");
    }
}