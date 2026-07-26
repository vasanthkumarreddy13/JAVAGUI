import java.io.Serializable;
import java.time.LocalDate;

/** Records that a particular member currently holds a particular book. */
public class IssueRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String bookId;
    private final String memberId;
    private final LocalDate issueDate;

    public IssueRecord(String bookId, String memberId, LocalDate issueDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
    }

    public String getBookId() { return bookId; }
    public String getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }

    public String toCsv() { return bookId + "," + memberId + "," + issueDate; }

    public static IssueRecord fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new IssueRecord(p[0], p[1], LocalDate.parse(p[2]));
    }
}
