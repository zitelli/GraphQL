package com.example.graphql.resolver;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import com.example.graphql.model.Client;
import com.example.graphql.model.ClientStatus;
import com.example.graphql.model.Movie;
import com.example.graphql.repository.ClientRepository;
import com.example.graphql.repository.MovieRepository;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;

@Component
@DgsComponent
public class ClientResolver {

    private final ClientRepository clientRepository;
    private final MovieRepository movieRepository;

    public ClientResolver(ClientRepository clientRepository, MovieRepository movieRepository) {
        this.clientRepository = clientRepository;
        this.movieRepository = movieRepository;
    }

    // ---------- QUERIES ----------

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public List<Client> clients() {
        return clientRepository.findAll();
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public Optional<Client> client(@InputArgument("id") Long id) {
        return clientRepository.findById(id);
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public List<Client> clientsByStatus(@InputArgument("status") ClientStatus status) {
        return clientRepository.findByStatus(status);
    }

    @DgsQuery
    @PreAuthorize("isAuthenticated()")
    public List<Client> clientsByMovieTitle(@InputArgument("title") String title) {
        // This implementation loads all clients and filters in memory – fine for small datasets.
        // For production, consider a JPQL query to avoid loading all clients.
        return clientRepository.findAll()
                .stream()
                .filter(c -> c.getMoviesWatched().stream()
                        .anyMatch(m -> m.getTitle().equalsIgnoreCase(title)))
                .collect(Collectors.toList());
    }
//
//  or    
    
//    @DgsQuery
//    @PreAuthorize("isAuthenticated()")
//    public List<Client> clientsByMovieTitle(@InputArgument("title") String title) {
//        return clientRepository.findByMovieTitle(title);
//    }
    
    // ---------- FIELD RESOLVER for moviesWatched ----------
    @DgsData(parentType = "Client", field = "moviesWatched")
    public List<Movie> getMoviesWatched(DgsDataFetchingEnvironment env) {
        Client client = env.getSource();
        return client.getMoviesWatched(); // already loaded thanks to JPA's eager loading
        // Note: if you want to avoid N+1, use @BatchMapping or DataLoader
    }

    // ---------- MUTATIONS ----------

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public Client createClient(@InputArgument("input") ClientInput input) {
        Client client = new Client(
                input.getName(),
                input.getAddress(),
                input.getIp(),
                input.getStatus()
        );
        if (input.getMovieIds() != null && !input.getMovieIds().isEmpty()) {
            List<Movie> movies = movieRepository.findAllById(input.getMovieIds());
            client.getMoviesWatched().addAll(movies);
        }
        return clientRepository.save(client);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public Client updateClient(@InputArgument("id") Long id,
                               @InputArgument("input") ClientUpdateInput input) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found with ID: " + id));

        if (input.getName() != null) client.setName(input.getName());
        if (input.getAddress() != null) client.setAddress(input.getAddress());
        if (input.getIp() != null) client.setIp(input.getIp());
        if (input.getStatus() != null) client.setStatus(input.getStatus());
        if (input.getMovieIds() != null) {
            // Replace the entire list
            List<Movie> movies = movieRepository.findAllById(input.getMovieIds());
            client.setMoviesWatched(movies);
        }

        return clientRepository.save(client);
    }

    @DgsMutation
    @PreAuthorize("hasRole('ADMIN')")
    public boolean deleteClient(@InputArgument("id") Long id) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // ---------- INPUT CLASSES ----------

    public static class ClientInput {
        private String name;
        private String address;
        private String ip;
        private ClientStatus status;
        private List<Long> movieIds;

        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public ClientStatus getStatus() { return status; }
        public void setStatus(ClientStatus status) { this.status = status; }
        public List<Long> getMovieIds() { return movieIds; }
        public void setMovieIds(List<Long> movieIds) { this.movieIds = movieIds; }
    }

    public static class ClientUpdateInput {
        private String name;
        private String address;
        private String ip;
        private ClientStatus status;
        private List<Long> movieIds;

        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getIp() { return ip; }
        public void setIp(String ip) { this.ip = ip; }
        public ClientStatus getStatus() { return status; }
        public void setStatus(ClientStatus status) { this.status = status; }
        public List<Long> getMovieIds() { return movieIds; }
        public void setMovieIds(List<Long> movieIds) { this.movieIds = movieIds; }
    }
}