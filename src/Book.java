import java.io.Serializable;

/**
 * Simple data model representing a Book record in the library "database".
 * Implements Serializable so the whole catalogue can be persisted to disk
 * between runs of the application (acts as our lightweight file-based DB).
 */
public class Book implements Serializable, Comparable<Book> {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String title;
    private String author;
    private String isbn;
    private int totalCopies;
    private int availableCopies;

    public Book(String id, String title, String author, String isbn, int totalCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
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

    public void addCopies(int n) {
        totalCopies += n;
        availableCopies += n;
    }

    public boolean issueOneCopy() {
        if (availableCopies > 0) {
            availableCopies--;
            return true;
        }
        return false;
    }

    public void returnOneCopy() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    /** Natural ordering by title — used when we sort the catalogue for binary search. */
    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }

    /** Serialises this book to a single CSV line for our flat-file "database". */
    public String toCsv() {
        return id + "," + escape(title) + "," + escape(author) + "," + escape(isbn)
                + "," + totalCopies + "," + availableCopies;
    }

    public static Book fromCsv(String line) {
        String[] p = line.split(",", -1);
        Book b = new Book(p[0], unescape(p[1]), unescape(p[2]), unescape(p[3]), Integer.parseInt(p[4]));
        int available = Integer.parseInt(p[5]);
        int issuedAlready = b.getTotalCopies() - available;
        for (int i = 0; i < issuedAlready; i++) {
            b.issueOneCopy();
        }
        return b;
    }

    private static String escape(String s) { return s.replace(",", ";"); }
    private static String unescape(String s) { return s.replace(";", ","); }

    @Override
    public String toString() {
        return title + " by " + author;
    }
}
