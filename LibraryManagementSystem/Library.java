import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core Library Management System logic: in-memory catalog + file-based
 * persistence, book/member CRUD, issuing and returning books, fines.
 */
public class Library {

    private static final int LOAN_PERIOD_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0; // currency units per overdue day

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, IssueRecord> issues = new LinkedHashMap<>();

    private final Path dataDir;
    private final Path booksFile;
    private final Path membersFile;
    private final Path issuesFile;

    private int nextBookId = 1;
    private int nextMemberId = 1;
    private int nextIssueId = 1;

    public Library(String dataDirectory) {
        this.dataDir = Paths.get(dataDirectory);
        this.booksFile = dataDir.resolve("books.txt");
        this.membersFile = dataDir.resolve("members.txt");
        this.issuesFile = dataDir.resolve("issues.txt");
    }

    // ---------------------------------------------------------------
    // Persistence
    // ---------------------------------------------------------------

    public void load() throws IOException {
        Files.createDirectories(dataDir);
        loadBooks();
        loadMembers();
        loadIssues();
    }

    public void save() throws IOException {
        Files.createDirectories(dataDir);
        saveBooks();
        saveMembers();
        saveIssues();
    }

    private void loadBooks() throws IOException {
        if (!Files.exists(booksFile)) return;
        for (String line : Files.readAllLines(booksFile)) {
            if (line.isBlank()) continue;
            Book b = Book.fromFileLine(line);
            books.put(b.getId(), b);
            nextBookId = Math.max(nextBookId, idNumber(b.getId()) + 1);
        }
    }

    private void loadMembers() throws IOException {
        if (!Files.exists(membersFile)) return;
        for (String line : Files.readAllLines(membersFile)) {
            if (line.isBlank()) continue;
            Member m = Member.fromFileLine(line);
            members.put(m.getId(), m);
            nextMemberId = Math.max(nextMemberId, idNumber(m.getId()) + 1);
        }
    }

    private void loadIssues() throws IOException {
        if (!Files.exists(issuesFile)) return;
        for (String line : Files.readAllLines(issuesFile)) {
            if (line.isBlank()) continue;
            IssueRecord r = IssueRecord.fromFileLine(line);
            issues.put(r.getIssueId(), r);
            nextIssueId = Math.max(nextIssueId, idNumber(r.getIssueId()) + 1);
        }
    }

    private void saveBooks() throws IOException {
        List<String> lines = books.values().stream().map(Book::toFileLine).collect(Collectors.toList());
        Files.write(booksFile, lines);
    }

    private void saveMembers() throws IOException {
        List<String> lines = members.values().stream().map(Member::toFileLine).collect(Collectors.toList());
        Files.write(membersFile, lines);
    }

    private void saveIssues() throws IOException {
        List<String> lines = issues.values().stream().map(IssueRecord::toFileLine).collect(Collectors.toList());
        Files.write(issuesFile, lines);
    }

    private int idNumber(String id) {
        // ids look like "B001", "M014", "I007" -- strip the leading letter
        try {
            return Integer.parseInt(id.substring(1));
        } catch (Exception e) {
            return 0;
        }
    }

    // ---------------------------------------------------------------
    // Book management
    // ---------------------------------------------------------------

    public Book addBook(String title, String author, String isbn, int copies) {
        String id = String.format("B%03d", nextBookId++);
        Book b = new Book(id, title, author, isbn, copies, copies);
        books.put(id, b);
        return b;
    }

    public boolean removeBook(String bookId) {
        Book b = books.get(bookId);
        if (b == null) return false;
        boolean hasActiveLoan = issues.values().stream()
                .anyMatch(r -> r.getBookId().equals(bookId) && !r.isReturned());
        if (hasActiveLoan) return false; // refuse to delete a book that's still checked out
        books.remove(bookId);
        return true;
    }

    public Collection<Book> allBooks() {
        return books.values();
    }

    public Book getBook(String id) {
        return books.get(id);
    }

    public List<Book> searchBooks(String query) {
        String q = query.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q)
                        || b.getAuthor().toLowerCase().contains(q)
                        || b.getIsbn().toLowerCase().contains(q)
                        || b.getId().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------
    // Member management
    // ---------------------------------------------------------------

    public Member addMember(String name, String email, String phone) {
        String id = String.format("M%03d", nextMemberId++);
        Member m = new Member(id, name, email, phone);
        members.put(id, m);
        return m;
    }

    public boolean removeMember(String memberId) {
        boolean hasActiveLoan = issues.values().stream()
                .anyMatch(r -> r.getMemberId().equals(memberId) && !r.isReturned());
        if (hasActiveLoan) return false;
        return members.remove(memberId) != null;
    }

    public Collection<Member> allMembers() {
        return members.values();
    }

    public Member getMember(String id) {
        return members.get(id);
    }

    // ---------------------------------------------------------------
    // Issuing / returning
    // ---------------------------------------------------------------

    public static class IssueResult {
        public final boolean success;
        public final String message;
        public final IssueRecord record;
        IssueResult(boolean success, String message, IssueRecord record) {
            this.success = success; this.message = message; this.record = record;
        }
    }

    public IssueResult issueBook(String bookId, String memberId) {
        Book book = books.get(bookId);
        if (book == null) return new IssueResult(false, "No such book: " + bookId, null);
        Member member = members.get(memberId);
        if (member == null) return new IssueResult(false, "No such member: " + memberId, null);
        if (!book.isAvailable()) return new IssueResult(false, "No copies available for \"" + book.getTitle() + "\"", null);

        long alreadyHas = issues.values().stream()
                .filter(r -> r.getBookId().equals(bookId) && r.getMemberId().equals(memberId) && !r.isReturned())
                .count();
        if (alreadyHas > 0) return new IssueResult(false, member.getName() + " already has a copy of this book checked out.", null);

        String issueId = String.format("I%03d", nextIssueId++);
        LocalDate today = LocalDate.now();
        IssueRecord record = new IssueRecord(issueId, bookId, memberId, today, today.plusDays(LOAN_PERIOD_DAYS), null);
        issues.put(issueId, record);
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        return new IssueResult(true, "Issued \"" + book.getTitle() + "\" to " + member.getName()
                + " (due " + record.getDueDate() + ")", record);
    }

    public IssueResult returnBook(String issueId) {
        IssueRecord record = issues.get(issueId);
        if (record == null) return new IssueResult(false, "No such issue record: " + issueId, null);
        if (record.isReturned()) return new IssueResult(false, "This loan was already returned.", record);

        record.setReturnDate(LocalDate.now());
        Book book = books.get(record.getBookId());
        if (book != null) {
            book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
        }
        double fine = calculateFine(record);
        String msg = "Returned successfully.";
        if (fine > 0) {
            msg += String.format(" Overdue by %d day(s) — fine due: %.2f", record.daysOverdue(record.getReturnDate()), fine);
        }
        return new IssueResult(true, msg, record);
    }

    public double calculateFine(IssueRecord record) {
        LocalDate asOf = record.isReturned() ? record.getReturnDate() : LocalDate.now();
        if (!asOf.isAfter(record.getDueDate())) return 0.0;
        long days = java.time.temporal.ChronoUnit.DAYS.between(record.getDueDate(), asOf);
        return days * FINE_PER_DAY;
    }

    public Collection<IssueRecord> allIssues() {
        return issues.values();
    }

    public List<IssueRecord> activeLoans() {
        return issues.values().stream().filter(r -> !r.isReturned()).collect(Collectors.toList());
    }

    public List<IssueRecord> overdueLoans() {
        LocalDate today = LocalDate.now();
        return issues.values().stream()
                .filter(r -> !r.isReturned() && r.isOverdue(today))
                .collect(Collectors.toList());
    }

    public List<IssueRecord> loansForMember(String memberId) {
        return issues.values().stream().filter(r -> r.getMemberId().equals(memberId)).collect(Collectors.toList());
    }
}
