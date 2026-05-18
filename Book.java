import java.util.Objects;

public class Book {

    // ATTRIBUTES
    private String title;
    private String author;
    private String isbn;
    private String publicYear;
    private boolean available;


    // CONSTRUCTORS
    public Book() {
    }

    public Book(String title, String author, String isbn, String publicYear) {
        this.title = title;
        this.author = author;
        if (isbn != null) {
            this.isbn = isbn.trim().toUpperCase();
        } else {
            this.isbn = null;  // prevents exception when trim used on null isbn
        }
        this.publicYear = publicYear;
        this.available = true;
    }


    // GETTERS
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getPublicYear() {
        return publicYear;
    }

    public boolean isAvailable() {
        return available;
    }
    

    // SETTERS
    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setIsbn(String isbn) {
        if (isbn != null) {
            this.isbn = isbn.trim().toUpperCase();
        } else {
            this.isbn = null;  // prevents exception when trim used on null isbn
        }
    }

    public void setPublicYear(String publicYear) {
        this.publicYear = publicYear;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    
    // OVERRIDES
    @Override
    public String toString() {
        return String.format("Title: %s\nAuthor: %s\nISBN: %s\nYear: %s\nAvailability: %s",
                title, author, isbn, publicYear, available);
    }

    @Override
    public boolean equals(Object o) {
        // check if this and o are the same instance in memory
        if (this == o) {
            return true;
        }

        // is o null? is o in the same (i.e. book) class?
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        // comparing fields for contains method to work
        Book book = (Book) o;
        return Objects.equals(title, book.title) && 
               Objects.equals(author, book.author) && 
               Objects.equals(isbn, book.isbn) && 
               Objects.equals(publicYear, book.publicYear);
    }

    @Override
    public int hashCode() {
        // unique hash for hashmap lookups
        return Objects.hash(title, author, isbn, publicYear);
    }

}