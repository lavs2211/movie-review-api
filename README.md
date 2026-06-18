# Movie Review API

A robust, production-ready RESTful API for listing movies and managing user reviews. Built using clean architecture patterns with Java 21, Spring Boot 3.x, Spring Data JPA, and H2/MySQL.

## Key Features
- **Full CRUD Operations**: Create, read, update, and delete endpoints for both Movies and Reviews.
- **Dynamic Average Ratings**: Automatically recalculates and updates a movie's average rating in the database whenever its reviews are added, updated, or deleted.
- **Pagination & Sorting**: Integrated pagination and sorting for list queries (e.g. sorting movies by release year or average rating).
- **Specification-Based Search**: Flexible case-insensitive filters for search queries (filtering by title and genre).
- **Strict Input Validation**: Validates fields (such as ratings constrained strictly between 1 and 5).
- **Interactive Documentation**: Built-in Swagger UI support (`/swagger-ui.html`) for testing endpoints.
- **High Test Coverage**: Backed by service layer unit tests and controller integration tests using MockMvc.
