Part A – Architecture Warm-up (Written) 
Answer briefly (3–5 lines each): 
1. What responsibilities belong in Controller, Service, and Repository layers? 
Controller : Handles Endpoint , Handles client request and forward it to service layer.
Service  : Handles Business logic,validation.
Repository : Interacts with the database using JPA or SQL queries and performs CRUD operations

2. What is a database transaction? When should @Transactional be used or avoided? 
A database transaction ensures a group of operations either completes fully or rolls back if any step fails, maintaining data consistency.
@Transactional is used when multiple database operations must succeed or fail together.
It should be avoided for read-only operations unless consistency across queries is required.


3. Why are DTOs used instead of returning JPA entities directly from APIs? 
For proper responses we use DTOs
Prevent exposing internal entity structure.
Decouple API and persistence Layer



4. What problem does Liquibase solve in a multi-developer / multi-environment setup? 
Liquibase manages version-controlled database schema changes .
