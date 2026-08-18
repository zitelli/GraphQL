# 🎬 Movie Catalog GraphQL API

A production‑ready GraphQL service built with **Spring Boot**, **Netflix DGS**, and **JWT authentication**.  
It allows you to manage a movie catalog, client profiles, and track which movies clients have watched – all with fine‑grained role‑based access control.

---

## ✨ Features

- Full CRUD for `Movie` and `Client` entities  
- Many‑to‑many relationship between clients and movies (movies watched)  
- Enum‑based movie categories (`ACTION`, `COMEDY`, `HORROR`, …) and client statuses (`ACTIVE`, `SUSPENDED`, `CANCELLED`)  
- JWT authentication with role‑based authorization (`USER` – read‑only, `ADMIN` – full CRUD)  
- In‑memory H2 database with pre‑seeded sample data (10 movies, 3 clients)  
- SQL logging enabled to monitor database queries  
- GraphiQL interface (optional) and support for Altair / curl clients

---

## 🛠️ Technology Stack


| Technology | Purpose |
|:---:|:---:|
| **Java 17** | Language runtime |
| **Spring Boot 3.4.3** | Core framework   |
| **Netflix DGS** | GraphQL server implementation |
| **Spring Data JPA** | ORM and database access |
| **H2 Database** | In\u2011memory relational database |
| **Spring Security** | Authentication & authorization |
| **JJWT** | JSON Web Token generation & validation |
| **Maven** | Build and dependency management |

---

## 📋 Prerequisites

- **Java 17** (or later)  
- **Maven 3.8+**  
- **GraphQL client** – e.g. [Altair](https://altairgraphql.dev/) (browser extension or desktop), **Postman**, or simply **curl**

---

## 🚀 Getting Started

### 1. Clone or download the project

```
git clone <your-repo-url>
cd graphql-movie-catalog
```

### 2. Build the application

```
mvn clean compile
```

### 3. Run the application

```
mvn spring-boot:run
```

### 4. Access the H2 console

- JDBC URL: jdbc:h2:mem:moviedb
- User: sa
- Password: (empty)


## 🔐 Authentication – JWT

All GraphQL endpoints (except /login) require a valid JWT token.


### 1. Obtain a token
```
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

response:

```
{
  "token": "eyJhbGciOiJIUzI1NiIs..."
}
```

### 2. Test credentials

user / password → read‑only (can only run queries)

admin / admin → full access (queries and mutations)


Include the token in the Authorization header of every GraphQL request:

	- Authorization: Bearer <your-token>


## 📡 Using the API

### 🖥️ With Altair (recommended)

Install the Altair GraphQL Client extension for Chrome/Edge/Brave.

Open Altair and set the endpoint to:

	- http://localhost:8080/graphql

Go to the Auth tab, choose Bearer Token, and paste your JWT token.

Start sending queries and mutations,

or via bash:

``` 
Get all movies:

curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"query":"{ movies { id title } }"}'

Create a new movie:

curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation { createMovie(input: { title: \"Inception\", runtime: 148, viewRanking: 8.8, category: THRILLER }) { id title } }"}'

Update a movie (replace 1 with an actual ID):

curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation { updateMovie(id: 1, input: { title: \"The Matrix Reloaded\", viewRanking: 7.2 }) { id title } }"}'

Delete a movie:

curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"mutation { deleteMovie(id: 3) }"}'  

```

## 📚 GraphQL Schema Overview

- Core Types:

``` 
enum Category { ROMANCE ADVENTURE FICTION DRAMA COMEDY SUSPENSE HORROR ACTION THRILLER DOCUMENTARY }

type Movie {
  id: ID!
  title: String!
  runtime: Int!
  viewRanking: Float!
  category: Category!
}

enum ClientStatus { ACTIVE SUSPENDED CANCELLED }

type Client {
  id: ID!
  name: String!
  address: String!
  ip: String!
  status: ClientStatus!
  moviesWatched: [Movie!]!
}
```

###- Queries:

**movies** - List all movies

**movie(id: ID!)** - Get a movie by ID

**moviesByCategory(category: Category!)** -	Filter movies by category

**categories** - List all available category enum values

**clients**	- List all clients

**client(id: ID!)**	- Get a client by ID

**clientsByStatus(status: ClientStatus!)** - Filter clients by status

**clientsByMovieTitle(title: String!)**	- Find clients who watched a specific movie


###- Mutations:

**createMovie(input: MovieInput!)**	- Add a new movie	ADMIN

**updateMovie(id: ID!, input: MovieUpdateInput!)** - Update movie details	ADMIN

**deleteMovie(id: ID!)** - Remove a movie	ADMIN

**createClient(input: ClientInput!)** -	Add a new client	ADMIN

**updateClient(id: ID!, input: ClientUpdateInput!)** - Update client details	ADMIN

**deleteClient(id: ID!)** -	Remove a client	ADMIN


##🧪 Example Queries & Mutations

### 🎥 Movies

Get all movies:

```
query {
  movies {
    id
    title
    runtime
    viewRanking
    category
  }
}
```

Get a single movie by ID: 

```
query {
  movie(id: 1) {
    title
    category
    viewRanking
  }
}
```

Filter movies by category:

```
query {
  moviesByCategory(category: ACTION) {
    id
    title
    runtime
  }
}
```

List all category enum values:

```
query {
  categories
}
```

Create a new movie:

```
mutation {
  createMovie(input: {
    title: "Inception"
    runtime: 148
    viewRanking: 8.8
    category: THRILLER
  }) {
    id
    title
    category
  }
}
```

Update a movie (update title and ranking, keep other fields):

```
mutation {
  updateMovie(id: 1, input: {
    title: "The Matrix Reloaded"
    viewRanking: 7.2
  }) {
    id
    title
    viewRanking
    category
  }
}
```

Delete a movie:

```
mutation {
  deleteMovie(id: 2)   # returns true if deleted
}
```

### 👤 Clients

Create a client with an initial list of watched movies (by movie IDs):

```
mutation {
  createClient(input: {
    name: "Bob Marley"
    address: "9 Mile Rd"
    ip: "10.0.0.5"
    status: ACTIVE
    movieIds: [1, 3, 5]
  }) {
    id
    name
    moviesWatched { title }
  }
}
```

Get all clients with their watched movies:

```
query {
  clients {
    id
    name
    status
    moviesWatched {
      title
      category
    }
  }
}
```

Update a client (change status and replace the movie list):

```
mutation {
  updateClient(id: 1, input: {
    status: SUSPENDED
    movieIds: [2, 4]
  }) {
    id
    status
    moviesWatched { id title }
  }
}
```

Delete a client:

```
mutation {
  deleteClient(id: 2)
}
```

Find all clients who watched The Matrix:

```
query {
  clientsByMovieTitle(title: "The Matrix") {
    id
    name
    address
    ip
    status
    moviesWatched {
      id
      title
    }
  }
}
```

## 📊 Database Monitoring

- Lines to application.properties:

```
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

## 🧰 Development Tips

The H2 database is ephemeral – it is wiped on each restart.

Seed data (10 movies + 3 clients) is loaded by the DataLoader component.

You can extend the schema by adding new types and resolvers.

For production, replace the in-memory users with a database-backed `UserDetailsService` and use a password encoder, such as BCrypt.

## 📝 License

This project is open‑source and available under the MIT License.

## 👤 Author

Your Name – franziju@hotmail.com

  