import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Core service layer for the Library Management System.
 *
 * Demonstrates a few classic data-structure / algorithm choices deliberately,
 * since that is exactly what the internship's skill list asks for:
 *   - ArrayList<Book>            : the catalogue itself
 *   - HashMap<String, Member>    : O(1) member lookup by id
 *   - LinkedList as a Queue      : FIFO reservation queue for out-of-stock books
 *   - Collections.sort + binary search : searching the catalogue by title
 *
 * Persistence is a simple flat-file "database" (CSV files under ./data),
 * which stands in for a real DBMS while keeping the project dependency-free.
 */
public class Library {

    private final List<Book> catalogue = new ArrayList<>();
    private final Map<String, Member> members = new HashMap<>();
    private final List<IssueRecord> issueRecords = new ArrayList<>();
    private final Queue<ReservationRequest> reservationQueue = new LinkedList<>();

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path BOOKS_FILE = DATA_DIR.resolve("books.csv");
    private static final Path MEMBERS_FILE = DATA_DIR.resolve("members.csv");
    private static final Path ISSUES_FILE = DATA_DIR.resolve("issues.csv");

    // ---------------------------------------------------------------- setup

    public Library() {
        loadFromDisk();
        if (catalogue.isEmpty()) {
            seedSampleData();
            saveToDisk();
        }
    }

    private void seedSampleData() {
        addBook(new Book(nextBookId(), "Clean Code", "Robert C. Martin", "9780132350884", 3));
        addBook(new Book(nextBookId(), "Introduction to Algorithms", "Cormen et al.", "9780262033848", 2));
        addBook(new Book(nextBookId(), "Effective Java", "Joshua Bloch", "9780134685991", 2));
        addBook(new Book(nextBookId(), "Database System Concepts", "Silberschatz et al.", "9780078022159", 1));
        members.put("M001", new Member("M001", "Aarav Sharma"));
        members.put("M002", new Member("M002", "Diya Patel"));
    }

    // -------------------------------------------------------------- books

    public List<Book> getAllBooksSortedByTitle() {
        List<Book> copy = new ArrayList<>(catalogue);
        Collections.sort(copy); // uses Book.compareTo -> title order
        return copy;
    }

    public void addBook(Book book) {
        catalogue.add(book);
    }

    public boolean deleteBook(String bookId) {
        return catalogue.removeIf(b -> b.getId().equals(bookId));
    }

    public Optional<Book> findById(String bookId) {
        return catalogue.stream().filter(b -> b.getId().equals(bookId)).findFirst();
    }

    /**
     * Binary search by exact title on a freshly sorted copy of the catalogue.
     * O(n log n) to sort + O(log n) to search — demonstrates the classic
     * "sort once, search many times" pattern rather than a plain linear scan.
     */
    public Optional<Book> searchByTitleExact(String title) {
        List<Book> sorted = getAllBooksSortedByTitle();
        Book key = new Book("", title, "", "", 0);
        int idx = Collections.binarySearch(sorted, key);
        return idx >= 0 ? Optional.of(sorted.get(idx)) : Optional.empty();
    }

    /** Partial / fuzzy search (title or author contains the query) — linear scan by design. */
    public List<Book> searchContains(String query) {
        String q = query.toLowerCase();
        List<Book> result = new ArrayList<>();
        for (Book b : catalogue) {
            if (b.getTitle().toLowerCase().contains(q) || b.getAuthor().toLowerCase().contains(q)) {
                result.add(b);
            }
        }
        return result;
    }

    public String nextBookId() {
        int max = 0;
        for (Book b : catalogue) {
            try { max = Math.max(max, Integer.parseInt(b.getId().substring(1))); } catch (Exception ignored) {}
        }
        return String.format("B%03d", max + 1);
    }

    // ------------------------------------------------------------ members

    public Collection<Member> getAllMembers() { return members.values(); }

    public Member addMember(String name) {
        String id = String.format("M%03d", members.size() + 1);
        Member m = new Member(id, name);
        members.put(id, m);
        return m;
    }

    public Member getMember(String id) { return members.get(id); }

    // ------------------------------------------------------ issue/return

    /**
     * Attempts to issue a book to a member. If no copies are available the
     * member is placed on the FIFO reservation queue instead and the method
     * returns false so the UI can tell the two outcomes apart.
     */
    public boolean issueBook(String bookId, String memberId) {
        Optional<Book> maybeBook = findById(bookId);
        if (maybeBook.isEmpty() || !members.containsKey(memberId)) return false;

        Book book = maybeBook.get();
        if (book.issueOneCopy()) {
            issueRecords.add(new IssueRecord(bookId, memberId, LocalDate.now()));
            return true;
        } else {
            reservationQueue.offer(new ReservationRequest(bookId, memberId));
            return false;
        }
    }

    /**
     * Returns a book. If anyone is waiting for that exact title in the
     * reservation queue, the copy is handed straight to the next person in
     * line (FIFO) instead of simply going back on the shelf.
     */
    public String returnBook(String bookId) {
        Optional<Book> maybeBook = findById(bookId);
        if (maybeBook.isEmpty()) return "Unknown book.";
        Book book = maybeBook.get();
        book.returnOneCopy();
        issueRecords.removeIf(r -> r.getBookId().equals(bookId));

        ReservationRequest next = pollNextReservationFor(bookId);
        if (next != null) {
            book.issueOneCopy();
            issueRecords.add(new IssueRecord(bookId, next.getMemberId(), LocalDate.now()));
            return "Returned and immediately handed to waiting member " + next.getMemberId() + ".";
        }
        return "Returned. Copy is back on the shelf.";
    }

    private ReservationRequest pollNextReservationFor(String bookId) {
        // The queue is generic (any book), so we scan in FIFO order for the
        // first request matching this particular book, preserving order for the rest.
        Deque<ReservationRequest> temp = new ArrayDeque<>();
        ReservationRequest found = null;
        while (!reservationQueue.isEmpty()) {
            ReservationRequest r = reservationQueue.poll();
            if (found == null && r.getBookId().equals(bookId)) {
                found = r;
            } else {
                temp.add(r);
            }
        }
        reservationQueue.addAll(temp);
        return found;
    }

    public List<ReservationRequest> getReservationQueueSnapshot() {
        return new ArrayList<>(reservationQueue);
    }

    public List<IssueRecord> getIssueRecords() { return issueRecords; }

    // ------------------------------------------------------ persistence

    public void saveToDisk() {
        try {
            Files.createDirectories(DATA_DIR);
            List<String> bookLines = new ArrayList<>();
            for (Book b : catalogue) bookLines.add(b.toCsv());
            Files.write(BOOKS_FILE, bookLines);

            List<String> memberLines = new ArrayList<>();
            for (Member m : members.values()) memberLines.add(m.toCsv());
            Files.write(MEMBERS_FILE, memberLines);

            List<String> issueLines = new ArrayList<>();
            for (IssueRecord r : issueRecords) issueLines.add(r.toCsv());
            Files.write(ISSUES_FILE, issueLines);
        } catch (IOException e) {
            System.err.println("Could not save library data: " + e.getMessage());
        }
    }

    private void loadFromDisk() {
        try {
            if (Files.exists(BOOKS_FILE)) {
                for (String line : Files.readAllLines(BOOKS_FILE)) {
                    if (!line.isBlank()) catalogue.add(Book.fromCsv(line));
                }
            }
            if (Files.exists(MEMBERS_FILE)) {
                for (String line : Files.readAllLines(MEMBERS_FILE)) {
                    if (!line.isBlank()) {
                        Member m = Member.fromCsv(line);
                        members.put(m.getId(), m);
                    }
                }
            }
            if (Files.exists(ISSUES_FILE)) {
                for (String line : Files.readAllLines(ISSUES_FILE)) {
                    if (!line.isBlank()) issueRecords.add(IssueRecord.fromCsv(line));
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load library data: " + e.getMessage());
        }
    }
}
