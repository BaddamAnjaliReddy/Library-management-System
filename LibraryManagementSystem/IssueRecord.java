import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a single book-loan transaction: a book issued to a member,
 * with issue date, due date, and (once returned) a return date.
 */
public class IssueRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DELIM = "~";
    private static final String NULL_DATE = "-";

    private String issueId;
    private String bookId;
    private String memberId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null if still out

    public IssueRecord(String issueId, String bookId, String memberId,
                        LocalDate issueDate, LocalDate dueDate, LocalDate returnDate) {
        this.issueId = issueId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public String getIssueId() { return issueId; }
    public String getBookId() { return bookId; }
    public String getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue(LocalDate asOf) {
        LocalDate compareTo = isReturned() ? returnDate : asOf;
        return compareTo.isAfter(dueDate);
    }

    public long daysOverdue(LocalDate asOf) {
        LocalDate compareTo = isReturned() ? returnDate : asOf;
        long days = dueDate.until(compareTo).getDays();
        // Fallback using ChronoUnit for accuracy across months
        days = java.time.temporal.ChronoUnit.DAYS.between(dueDate, compareTo);
        return Math.max(0, days);
    }

    public String toFileLine() {
        return String.join(DELIM, issueId, bookId, memberId,
                issueDate.toString(), dueDate.toString(),
                returnDate == null ? NULL_DATE : returnDate.toString());
    }

    public static IssueRecord fromFileLine(String line) {
        String[] p = line.split(DELIM, -1);
        LocalDate returned = p[5].equals(NULL_DATE) ? null : LocalDate.parse(p[5]);
        return new IssueRecord(p[0], p[1], p[2], LocalDate.parse(p[3]), LocalDate.parse(p[4]), returned);
    }
}
