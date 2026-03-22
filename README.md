# Recipe API

A RESTful API built with **Java 17**, **Spring Boot 3.5.0**, **Spring Data JPA**, **PostgreSQL 14.17**, **Lombok**, and **Maven** for managing cooking recipes.

## Features

- Create a recipe
- Get all recipes
- Get a recipe by ID
- Update a recipe
- Delete a recipe
- Search recipes with optional filters:
    - vegetarian
    - servings
    - include ingredients
    - exclude ingredients
    - instruction content

## Tech Stack

- Java 17
- Spring Boot 3.5.0
- Spring Data JPA / Hibernate
- PostgreSQL
- Lombok
- Maven
- Docker Compose (for local PostgreSQL)


## Set up instructions
```
-- git clone https://github.com/necrojan/recipeapi.git
-- cd recipeapi
-- docker compose up -d
-- mvn clean install
-- mvn spring-boot:run (or run the main class from intellij)
```
If going to access database with UI (eq: dbeaver)<br>
```
Host: localhost
Port: 5434
Database: recipe_db
User: postgres
Password: postgres
```

## Running tests
```
mvn test
```

## Testing the API
You can test via POSTMAN

Base url:
```
http://localhost:8080
```

Endpoints
```http request
POST /api/recipes
GET /api/recipes
GET /api/recipes/1
PUT /api/recipes/1
DELETE /api/recipes/1
GET /api/recipes/search?vegetarian=true&instruction=stir
```

## API Documentation

You can test the endpoints using Postman.
An OpenAPI sample file can also be included as `openapi.yaml`.


## Design Choices
### Layered Architecture
Controller handles HTTP requests and responses<br>
Service contains business logic<br>
Repository handles database access<br>
Specification handles dynamic filtering logic

This improves readability, separation of concerns, and maintainability.

### Entity Modeling
A Recipe contains basic metadata such as title, description, servings, and vegetarian flag.<br>
Ingredient is modeled as a separate entity because it has its own fields and belongs to a recipe.</br>
Instructions are stored using @ElementCollection because they are simple string values and do not require a full entity.

### Dynamic Search via Specification

RecipeSpecification is used to support optional search filters without creating many repository methods. This allows:<br>

- Cleaner repository design<br>
- Easier extension if new filters are added later<br>
- Better handling of dynamic query composition<br>

### Local PostgreSQL in Docker

PostgreSQL runs in Docker to simplify local environment setup and keep database configuration consistent. <br>
The Spring Boot app runs locally and connects to the Dockerized database using localhost