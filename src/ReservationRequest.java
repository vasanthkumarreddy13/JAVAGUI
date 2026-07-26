/**
 * A pending request from a member to be issued a book that is currently
 * unavailable. Requests are served strictly in the order they arrive, which
 * is why the library maintains them in a FIFO queue (see Library.java).
 */
public class ReservationRequest {
    private final String bookId;
    private final String memberId;

    public ReservationRequest(String bookId, String memberId) {
        this.bookId = bookId;
        this.memberId = memberId;
    }

    public String getBookId() { return bookId; }
    public String getMemberId() { return memberId; }

    @Override
    public String toString() {
        return "Member " + memberId + " waiting for book " + bookId;
    }
}
