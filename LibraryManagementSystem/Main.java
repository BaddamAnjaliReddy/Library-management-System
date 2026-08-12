import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * Console front-end for the Library Management System.
 * Run with: java -jar LibraryManagementSystem.jar
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final Library library = new Library("data");

    public static void main(String[] args) {
        try {
            library.load();
        } catch (IOException e) {
            System.out.println("Warning: could not load existing data (" + e.getMessage() + "). Starting fresh.");
        }

        System.out.println("=========================================");
        System.out.println("   LIBRARY MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option: ").trim();
            try {
                switch (choice) {
                    case "1": addBook(); break;
                    case "2": listBooks(); break;
                    case "3": searchBooks(); break;
                    case "4": removeBook(); break;
                    case "5": addMember(); break;
                    case "6": listMembers(); break;
                    case "7": removeMember(); break;
                    case "8": issueBook(); break;
                    case "9": returnBook(); break;
                    case "10": listActiveLoans(); break;
                    case "11": listOverdueLoans(); break;
                    case "12": memberHistory(); break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Unrecognized option. Try again.\n");
                }
            } catch (Exception e) {
                System.out.println("Something went wrong: " + e.getMessage() + "\n");
            }
        }

        try {
            library.save();
            System.out.println("Data saved. Goodbye!");
        } catch (IOException e) {
            System.out.println("Warning: failed to save data: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println(" Books");
        System.out.println("  1  Add a book");
        System.out.println("  2  List all books");
        System.out.println("  3  Search books");
        System.out.println("  4  Remove a book");
        System.out.println(" Members");
        System.out.println("  5  Add a member");
        System.out.println("  6  List all members");
        System.out.println("  7  Remove a member");
        System.out.println(" Circulation");
        System.out.println("  8  Issue a book");
        System.out.println("  9  Return a book");
        System.out.println("  10 List active loans");
        System.out.println("  11 List overdue loans");
        System.out.println("  12 Member loan history");
        System.out.println("  0  Save and exit");
        System.out.println("-----------------------------------------");
    }

    // ---------------- Books ----------------

    private static void addBook() {
        System.out.println("\n-- Add a new book --");
        String title = prompt("Title: ");
        String author = prompt("Author: ");
        String isbn = prompt("ISBN: ");
        int copies = promptInt("Number of copies: ", 1);
        var book = library.addBook(title, author, isbn, copies);
        System.out.println("Added book " + book.getId() + ": \"" + book.getTitle() + "\"");
    }

    private static void listBooks() {
        System.out.println("\n-- All books --");
        if (library.allBooks().isEmpty()) {
            System.out.println("(catalog is empty)");
            return;
        }
        printBookHeader();
        library.allBooks().forEach(b -> System.out.println(b));
    }

    private static void printBookHeader() {
        System.out.printf("%-6s | %-30s | %-20s | %-14s | %-7s%n", "ID", "TITLE", "AUTHOR", "ISBN", "AVAIL");
        System.out.println("-".repeat(95));
    }

    private static void searchBooks() {
        String q = prompt("\nSearch (title / author / ISBN / id): ");
        var results = library.searchBooks(q);
        if (results.isEmpty()) {
            System.out.println("No matches found.");
            return;
        }
        printBookHeader();
        results.forEach(System.out::println);
    }

    private static void removeBook() {
        String id = prompt("\nBook ID to remove: ").trim().toUpperCase();
        boolean ok = library.removeBook(id);
        System.out.println(ok ? "Book removed." : "Could not remove book (not found, or a copy is still checked out).");
    }

    // ---------------- Members ----------------

    private static void addMember() {
        System.out.println("\n-- Add a new member --");
        String name = prompt("Name: ");
        String email = prompt("Email: ");
        String phone = prompt("Phone: ");
        var member = library.addMember(name, email, phone);
        System.out.println("Added member " + member.getId() + ": " + member.getName());
    }

    private static void listMembers() {
        System.out.println("\n-- All members --");
        if (library.allMembers().isEmpty()) {
            System.out.println("(no members registered)");
            return;
        }
        System.out.printf("%-6s | %-25s | %-25s | %-12s%n", "ID", "NAME", "EMAIL", "PHONE");
        System.out.println("-".repeat(80));
        library.allMembers().forEach(System.out::println);
    }

    private static void removeMember() {
        String id = prompt("\nMember ID to remove: ").trim().toUpperCase();
        boolean ok = library.removeMember(id);
        System.out.println(ok ? "Member removed." : "Could not remove member (not found, or they still have a book checked out).");
    }

    // ---------------- Circulation ----------------

    private static void issueBook() {
        System.out.println("\n-- Issue a book --");
        String bookId = prompt("Book ID: ").trim().toUpperCase();
        String memberId = prompt("Member ID: ").trim().toUpperCase();
        var result = library.issueBook(bookId, memberId);
        System.out.println(result.message);
    }

    private static void returnBook() {
        System.out.println("\n-- Return a book --");
        String issueId = prompt("Issue ID (see 'List active loans'): ").trim().toUpperCase();
        var result = library.returnBook(issueId);
        System.out.println(result.message);
    }

    private static void listActiveLoans() {
        System.out.println("\n-- Active loans --");
        var loans = library.activeLoans();
        if (loans.isEmpty()) {
            System.out.println("(no books currently checked out)");
            return;
        }
        printLoanHeader();
        loans.forEach(Main::printLoan);
    }

    private static void listOverdueLoans() {
        System.out.println("\n-- Overdue loans --");
        var loans = library.overdueLoans();
        if (loans.isEmpty()) {
            System.out.println("(nothing overdue)");
            return;
        }
        printLoanHeader();
        loans.forEach(Main::printLoan);
    }

    private static void memberHistory() {
        String memberId = prompt("\nMember ID: ").trim().toUpperCase();
        var member = library.getMember(memberId);
        if (member == null) {
            System.out.println("No such member.");
            return;
        }
        var loans = library.loansForMember(memberId);
        System.out.println("\n-- Loan history for " + member.getName() + " (" + memberId + ") --");
        if (loans.isEmpty()) {
            System.out.println("(no loan history)");
            return;
        }
        printLoanHeader();
        loans.forEach(Main::printLoan);
    }

    private static void printLoanHeader() {
        System.out.printf("%-6s | %-6s | %-30s | %-6s | %-25s | %-10s | %-10s | %-10s | %-8s%n",
                "ISSUE", "BOOKID", "TITLE", "MEMID", "MEMBER", "ISSUED", "DUE", "RETURNED", "FINE");
        System.out.println("-".repeat(130));
    }

    private static void printLoan(IssueRecord r) {
        var book = library.getBook(r.getBookId());
        var member = library.getMember(r.getMemberId());
        String title = book != null ? book.getTitle() : "(deleted book)";
        String memberName = member != null ? member.getName() : "(deleted member)";
        double fine = library.calculateFine(r);
        System.out.printf("%-6s | %-6s | %-30s | %-6s | %-25s | %-10s | %-10s | %-10s | %8.2f%n",
                r.getIssueId(), r.getBookId(), truncate(title, 30), r.getMemberId(), truncate(memberName, 25),
                r.getIssueDate(), r.getDueDate(), r.getReturnDate() == null ? "-" : r.getReturnDate(), fine);
    }

    private static String truncate(String s, int len) {
        if (s == null) return "";
        return s.length() <= len ? s : s.substring(0, len - 1) + "…";
    }

    // ---------------- Input helpers ----------------

    private static String prompt(String label) {
        System.out.print(label);
        return sc.nextLine();
    }

    private static int promptInt(String label, int min) {
        while (true) {
            String s = prompt(label).trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min) {
                    System.out.println("Please enter a number >= " + min + ".");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }
}
