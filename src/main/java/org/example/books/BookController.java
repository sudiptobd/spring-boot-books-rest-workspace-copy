package org.example.books;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/books")
public class BookController {

    private final Map<String, Book> books = new HashMap<>();

    @PostMapping
    public void addBook(@RequestBody Book book) {
        books.put(book.getIsbn(), book);
    }

    @PutMapping("/{isbn}")
    public void updateBook(@PathVariable String isbn, @RequestBody Book updatedBook) {
        if (books.containsKey(isbn)) {
            books.put(isbn, updatedBook);
        }
    }

    @DeleteMapping("/{isbn}")
    public void deleteBook(@PathVariable String isbn) {
        books.remove(isbn);
    }

    @GetMapping("/{isbn}")
    public Book getBook(@PathVariable String isbn) {
        return books.get(isbn);
    }

    @GetMapping
    public Collection<Book> getAllBooks() {
        return books.values();
    }

    @GetMapping("/search")
    public List<Book> searchBooks(@RequestParam String author) {
        List<Book> result = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getAuthor().equalsIgnoreCase(author)) {
                result.add(book);
            }
        }
        return result;
    }
}
