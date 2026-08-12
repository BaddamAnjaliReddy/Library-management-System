import java.io.Serializable;

/**
 * Represents a book in the library catalog.
 */
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DELIM = "~";

    private String id;
    private String title;
    private String author;
    private String isbn;
    private int totalCopies;
    private int availableCopies;

    public Book(String id, String title, String author, String isbn, int totalCopies, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    /** Serialize this book to a single delimited line for file storage. */
    public String toFileLine() {
        return String.join(DELIM, id, title, author, isbn,
                String.valueOf(totalCopies), String.valueOf(availableCopies));
    }

    /** Parse a book back from a delimited file line. */
    public static Book fromFileLine(String line) {
        String[] p = line.split(DELIM, -1);
        return new Book(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), Integer.parseInt(p[5]));
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-30s | %-20s | %-14s | %3d/%-3d",
                id, truncate(title, 30), truncate(author, 20), isbn, availableCopies, totalCopies);
    }

    private static String truncate(String s, int len) {
        if (s == null) return "";
        return s.length() <= len ? s : s.substring(0, len - 1) + "…";
    }
}
