# Product Catalog Service Proxy

Java backend service that proxies a product catalog: REST APIs for products and categories built with Spring Boot, with a FakeStore API client and a storage-backed service implementation.

## Tech stack
- Java 17, Spring Boot 3.3
- Spring Web (REST APIs), Spring Data JPA
- MySQL / H2, Lombok, Maven

## What it does
- ProductController / CategoryController — REST endpoints for products and categories
- FakeStoreApiClient — client for the FakeStore API (external catalog source)
- FakeStoreProductService and StorageProductService — interchangeable service implementations behind iProductService
- DTOs (ProductDTO, CategoryDTO, RatingDTO) keep API contracts separate from models

## Getting Started
./mvnw spring-boot:run — configure the database in src/main/resources/application.properties (MySQL by default, H2 available).

## Tests
./mvnw test
