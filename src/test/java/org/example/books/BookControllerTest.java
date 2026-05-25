package org.example.books;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// NEW - CORRECT
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;

import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BookControllerTest {

    @LocalServerPort
    private int port;

    private final Book sampleBook = new Book("123456", "Author Name", "Test Book", 49.99);

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @Test
    public void testAddBook() {
        RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(sampleBook)
                .when()
                .post("/books")
                .then()
                .statusCode(200)
                .body("isbn", equalTo(sampleBook.getIsbn()));
    }

    @Test
    public void testGetBook() {
        // Ensure book exists
        RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(sampleBook)
                .when()
                .post("/books");

        RestAssured
                .when()
                .get("/books/{isbn}", sampleBook.getIsbn())
                .then()
                .statusCode(200)
                .body("title", equalTo(sampleBook.getTitle()));
    }

    @Test
    public void testGetAllBooks() {
        RestAssured
                .when()
                .get("/books")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    public void testUpdateBook() {
        // First add
        RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(sampleBook)
                .when()
                .post("/books");

        // Then update
        Book updated = new Book("123456", "Author Changed", "New Title", 99.99);
        RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(updated)
                .when()
                .put("/books")
                .then()
                .statusCode(200)
                .body("author", equalTo("Author Changed"))
                .body("price", equalTo(99.99f));
    }

    @Test
    public void testSearchBooks() {
        RestAssured
                .when()
                .get("/books/search?author=Author Name")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    public void testDeleteBook() {
        // Add book first
        RestAssured
                .given()
                .contentType(ContentType.JSON)
                .body(sampleBook)
                .when()
                .post("/books");

        // Delete
        RestAssured
                .when()
                .delete("/books/{isbn}", sampleBook.getIsbn())
                .then()
                .statusCode(200);

        // Confirm deletion
        RestAssured
                .when()
                .get("/books/{isbn}", sampleBook.getIsbn())
                .then()
                .statusCode(404);
    }
}
