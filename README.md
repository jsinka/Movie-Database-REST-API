# 🎬 Movie Database REST API - README

This API provides full CRUD (Create, Read, Update, Delete) functionality for managing a database of movies, actors, and genres. It is built on Spring Boot, uses Spring Data JPA with Hibernate, and is designed with clean, professional coding patterns, especially concerning many-to-many relationship synchronization and API robustness.

## 🛠️ Technology Stack

    Backend: Spring Boot 3+

    Data: Spring Data JPA, Hibernate

    Database: (Presumably) SQLite or H2 (via JPA)

    API Testing: Postman

    Language: Java

## 🏗️ Building and Running Instructions

Follow these steps to set up and run the Movie Database REST API application locally.

### ⚙️ Prerequisites

Ensure you have the following software installed on your development machine:

* **Java Development Kit (JDK) 17 or higher:** Required to compile and run the Spring Boot application.
* **Apache Maven (3.6.3 or higher):** Used for dependency management and building the project.
* **Postman or IntelliJ HTTP Client:** Recommended for testing the API endpoints once the application is running.
* **Database (e.g., PostgreSQL, MySQL, or H2):** The application requires a database instance. Note: Check the ```src/main/resources/application.properties``` file for the specific configuration and credentials needed for the database connection.

### 🏗️ Building the Project

Follow these steps to clean the project directory and compile the application into a runnable JAR file.

#### 1. Clone the Repository

If you haven't already, clone the project repository to your local machine:

```bash
  git clone https://gitea.kood.tech/jorgensinka/movie-api.git
  cd movie-api
```
#### 2. Clean and Install Dependencies

Use Maven to clean up any previous build artifacts, download all necessary dependencies, and compile the source code.
```Bash
  mvn clean install
```
* **Successful Output:** A successful build will generate the application's executable JAR file (e.g., ```movies-api-0.0.1-SNAPSHOT.jar```) in the ```target/``` directory.

### ▶️ Running the Application

There are two primary ways to run the Spring Boot application: using the executable JAR or directly through the Maven plugin.

**Option A:** Run via Executable JAR

This method is ideal for running the final compiled artifact.

```Bash

java -jar target/movies-api-0.0.1-SNAPSHOT.jar
```
**Option B:** Run via Maven Plugin

This method is often preferred during development, as it avoids manually running the java -jar command.

```Bash

mvn spring-boot:run
```

**Verification**

Once the application starts, you should see logs similar to this, indicating the port it is listening on:
```Plaintext

... Started MovieApiApplication in X.XXX seconds (JVM running for Y.YYY)
... Tomcat initialized with port(s): 8080 (http)
```
The API will now be accessible at ```http://localhost:8080/```.

## 🎯 Key Architectural Decisions

The following architectural choices were implemented to ensure the API is robust, safe, and flexible:

### 1. Robust Entity Equality and Relationship Safety

To prevent data corruption in the movie_actors and movie_genres join tables, bidirectional relationships are managed meticulously.

* ID-Based Equality: All core entities (Movie, Actor, Genre) override equals() and hashCode() based on their primary key (id). This ensures that a Set (like actor.getMovies()) correctly prevents duplicate relationships, even if the same entity is referenced by two different Java objects.

* Self-Defending Helper Methods (addActor, addGenre): Helper methods on the entities are "bulletproofed" to ensure that when a relationship is established on one side (e.g., movie.addActor(actor)), the inverse side is updated immediately and safely.

### 2. Flexible Collection Updates (Replacement or Addition)

The API supports highly flexible collection management via the PATCH method, allowing the client to choose between replacing the entire list or adding to it.

* Default Replacement (PATCH): When relationship data (e.g., the actors array) is present in the JSON body, the default action is to replace the entire existing list of relationships on the entity.

* Additive Override: Clients can use explicit query parameters to force an additive update. This is handled gracefully by the service layer, which skips the collection.clear() call when the parameter is set to false.

### 3. Comprehensive Exception Handling

A global exception handler ensures that user-friendly, structured JSON error messages are returned instead of the default Spring "WhiteLabel" error page.

* Validation Errors (MethodArgumentNotValidException): Captures Bean Validation errors (e.g., @NotBlank, @Past) and returns a map of { "field": "error message" }.

* Deserialization Errors (HttpMessageNotReadableException): Catches errors where the JSON structure or format is wrong (e.g., invalid date format).

### 4. Controlled JSON Serialization

The potential for infinite recursion in the bidirectional many-to-many relationships is safely managed.
* @JsonIgnoreProperties: This annotation is used on the collection fields to control the depth of serialization, ensuring useful output without crashing the application.

## 🚀 API Endpoints Summary

This table clarifies the behavior of the PATCH endpoints, distinguishing between the default Replacement behavior and the optional Additive behavior.

 | Entity | Method | Endpoint | Behavior | Description |
 | ------ | ------ | -------- | -------- | ----------- |
 | Actor | POST | /api/actors | Create | Creates a new actor. Links movies by ID. |
 | Actor | PATCH | /api/actors/{id} | Replace (Default) | Updates actor details. Replaces all movies if the movies array is sent. |
 | Actor | PATCH | /api/actors/{id}?replaceMovies=false | Additive | Updates actor details. Adds new movies to the existing list. |
 | Movie | POST | /api/movies | Create | Creates a new movie. Links actors/genres by ID. |
 | Movie | PATCH | /api/movies/{id} | Replace (Default) | Updates movie. Replaces actors and genres if their arrays are sent. |
 | Movie | PATCH | /api/movies/{id}?replaceActors=false | Additive (Actors) | Updates movie. Adds new actors to the existing list. |
 | Movie | PATCH | /api/movies/{id}?replaceGenres=false | Additive (Genres) | Updates movie. Adds new genres to the existing list. |
 | Movie | PATCH | /api/movies/{id}?replaceActors=false&replaceGenres=false | Additive (Both) | Updates movie. Adds both actors and genres to the existing lists. |
 | Genre | POST | /api/genres | Create | Creates a new genre. Links movies by ID. |
 | Genre | PATCH | /api/genres/{id} | Replace (Default) | Updates genre name. Replaces all movies if the movies array is sent. |
 | Genre | PATCH | /api/genres/{id}?replaceMovies=false | Additive | Updates genre name. Adds new movies to the existing list. |

Dedicated Read Endpoints

 | Entity | Method | Endpoint | Description |
 | ------ | ------ | -------- | ----------- |
 | Queries | GET | /api/actors/{id}/movies | Fetches all movies for a specific actor. |
 | Queries | GET | /api/movies/{id}/actors | Fetches all actors for a specific movie. |
## 🔗 Correct JSON Linkage Format

When sending associated entities, always use an array of objects containing only the id:
```JSON
{
    "actors": [
        { "id": 1 },  
        { "id": 2 }
    ]
}
```
This structure ensures that Jackson correctly deserializes the JSON into a Set of entities with only the id populated, allowing your service layer to find and manage the persistent entity correctly.

## 🔐 Security & Permissions

This project uses **Spring Security** to implement Role-Based Access Control (RBAC). Access to the API is gated by different user levels to ensure data integrity and security.

### 👥 Mock Credentials

For development and testing purposes, the following accounts are pre-configured:

| Username     | Password       | Role        | Permissions                                        |
|--------------|----------------|-------------|----------------------------------------------------|
 | ```viewer``` | ```password``` | ```USER```  | Can search and view data (Read-Only).              |
| ```admin```  | ```admin123``` | ```ADMIN``` | Can create , update and delete data (Full Access). |

### 🚦 Endpoint Access Matrix

Authentication is required for **all** endpoints via **HTTP Basic Auth**.

| Method     | Endpoint               | Required Role | Description                                             |
|------------|------------------------| ----------- |---------------------------------------------------------|
 | **GET**    | ```/api/movies/**```   | ```USER``` or ```ADMIN``` | View movies, search by title, filter by genre.          |
| **GET**    | ```/api/actors/**```   | ```USER``` or ```ADMIN``` | View actors, search by name..                           |
| **POST**   | ```/api/movies/**```   | ```ADMIN``` | Create a new movie entry.                               |
| **PATCH**  | ```/api/movies/{id}``` | ```ADMIN``` | Update movie details or relationships.                  |
| **DELETE** | ```/api/movies/{id}``` | ```ADMIN``` | Remove a movie (Requires ```?force=true``` if linked).. |
### 🛠️ How to Authenticate in Postman

1. Open your request in Postman.
2. Navigate to the **Authorization** tab.
3. Select **Type: Basic Auth**.
4. Enter the username and password from the table above.
5. Postman will automatically encode these and include them in the ```Authorization``` header.