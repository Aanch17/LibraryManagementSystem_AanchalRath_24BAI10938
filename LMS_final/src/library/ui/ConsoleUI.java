package library.ui;

import library.model.Book;
import library.model.BorrowRecord;
import library.model.Member;
import library.service.LibraryService;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final LibraryService service;
    private final Scanner sc;

    public ConsoleUI(LibraryService service) {
        this.service = service;
        this.sc = new Scanner(System.in);
    }

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> bookMenu();
                case "2" -> memberMenu();
                case "3" -> borrowMenu();
                case "4" -> reportsMenu();
                case "0" -> { running = false; print("\nGoodbye!\n"); }
                default  -> print("Invalid option. Please try again.");
            }
        }
    }

    // ── Menus ────────────────────────────────────────────────────────────────

    private void printMainMenu() {
        print("""

                ╔══════════════════════════════╗
                ║         MAIN MENU            ║
                ╠══════════════════════════════╣
                ║  1. Book Management          ║
                ║  2. Member Management        ║
                ║  3. Borrow / Return          ║
                ║  4. Reports                  ║
                ║  0. Exit                     ║
                ╚══════════════════════════════╝
                Enter choice: """);
    }

    private void bookMenu() {
        boolean back = false;
        while (!back) {
            print("""

                    --- BOOK MANAGEMENT ---
                    1. Add book
                    2. Remove book
                    3. Search books
                    4. View all books
                    0. Back
                    Choice: """);
            switch (sc.nextLine().trim()) {
                case "1" -> addBook();
                case "2" -> removeBook();
                case "3" -> searchBooks();
                case "4" -> listBooks(service.getAllBooks());
                case "0" -> back = true;
                default  -> print("Invalid option.");
            }
        }
    }

    private void memberMenu() {
        boolean back = false;
        while (!back) {
            print("""

                    --- MEMBER MANAGEMENT ---
                    1. Register member
                    2. Search members
                    3. View all members
                    4. Deactivate member
                    5. View member borrow history
                    0. Back
                    Choice: """);
            switch (sc.nextLine().trim()) {
                case "1" -> registerMember();
                case "2" -> searchMembers();
                case "3" -> listMembers(service.getAllMembers());
                case "4" -> deactivateMember();
                case "5" -> memberHistory();
                case "0" -> back = true;
                default  -> print("Invalid option.");
            }
        }
    }

    private void borrowMenu() {
        boolean back = false;
        while (!back) {
            print("""

                    --- BORROW / RETURN ---
                    1. Borrow a book
                    2. Return a book
                    0. Back
                    Choice: """);
            switch (sc.nextLine().trim()) {
                case "1" -> borrowBook();
                case "2" -> returnBook();
                case "0" -> back = true;
                default  -> print("Invalid option.");
            }
        }
    }

    private void reportsMenu() {
        boolean back = false;
        while (!back) {
            print("""

                    --- REPORTS ---
                    1. All active loans
                    2. Overdue books
                    3. Total fines collected
                    0. Back
                    Choice: """);
            switch (sc.nextLine().trim()) {
                case "1" -> listRecords(service.getActiveLoans(), "ACTIVE LOANS");
                case "2" -> listRecords(service.getOverdueLoans(), "OVERDUE BOOKS");
                case "3" -> print(String.format("Total fines collected: ₹%.2f", service.getTotalFinesCollected()));
                case "0" -> back = true;
                default  -> print("Invalid option.");
            }
        }
    }

    // ── Book Actions ─────────────────────────────────────────────────────────

    private void addBook() {
        print("ISBN: ");         String isbn   = sc.nextLine().trim();
        print("Title: ");        String title  = sc.nextLine().trim();
        print("Author: ");       String author = sc.nextLine().trim();
        print("Genre: ");        String genre  = sc.nextLine().trim();
        print("Total copies: "); int copies;
        try { copies = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { print("Invalid number of copies."); return; }

        Book book = new Book(isbn, title, author, genre, copies);
        print(service.addBook(book) ? "Book added successfully." : "A book with this ISBN already exists.");
    }

    private void removeBook() {
        print("Enter ISBN to remove: ");
        String isbn = sc.nextLine().trim();
        print(service.removeBook(isbn)
                ? "Book removed."
                : "Could not remove: book not found or has active loans.");
    }

    private void searchBooks() {
        print("Search (title / author / genre / ISBN): ");
        List<Book> results = service.searchBooks(sc.nextLine().trim());
        listBooks(results);
    }

    private void listBooks(List<Book> books) {
        if (books.isEmpty()) { print("No books found."); return; }
        print("\n" + "─".repeat(95));
        print(String.format("%-14s %-30s %-20s %-15s  %s", "ISBN", "Title", "Author", "Genre", "Available/Total"));
        print("─".repeat(95));
        books.forEach(b -> print(b.toString()));
        print("─".repeat(95));
        print("Total: " + books.size() + " book(s).");
    }

    // ── Member Actions ───────────────────────────────────────────────────────

    private void registerMember() {
        String id = service.generateMemberId();
        print("Auto-assigned Member ID: " + id);
        print("Name: ");  String name  = sc.nextLine().trim();
        print("Email: "); String email = sc.nextLine().trim();
        print("Phone: "); String phone = sc.nextLine().trim();

        Member member = new Member(id, name, email, phone);
        print(service.registerMember(member) ? "Member registered: " + id : "Registration failed.");
    }

    private void searchMembers() {
        print("Search (name / email / ID): ");
        List<Member> results = service.searchMembers(sc.nextLine().trim());
        listMembers(results);
    }

    private void listMembers(List<Member> members) {
        if (members.isEmpty()) { print("No members found."); return; }
        print("\n" + "─".repeat(95));
        print(String.format("%-10s %-20s %-25s %-14s  %-12s  %s",
                "ID", "Name", "Email", "Phone", "Joined", "Status"));
        print("─".repeat(95));
        members.forEach(m -> print(m.toString()));
        print("─".repeat(95));
        print("Total: " + members.size() + " member(s).");
    }

    private void deactivateMember() {
        print("Member ID to deactivate: ");
        String id = sc.nextLine().trim();
        print(service.deactivateMember(id) ? "Member deactivated." : "Member not found.");
    }

    private void memberHistory() {
        print("Member ID: ");
        String id = sc.nextLine().trim();
        List<BorrowRecord> history = service.getMemberHistory(id);
        listRecords(history, "HISTORY FOR " + id);
    }

    // ── Borrow / Return Actions ──────────────────────────────────────────────

    private void borrowBook() {
        print("Member ID: "); String memberId = sc.nextLine().trim();
        print("ISBN: ");      String isbn     = sc.nextLine().trim();
        print(service.borrowBook(memberId, isbn));
    }

    private void returnBook() {
        print("Record ID (e.g. BR00001): ");
        String recordId = sc.nextLine().trim();
        print(service.returnBook(recordId));
    }

    // ── Record Listing ───────────────────────────────────────────────────────

    private void listRecords(List<BorrowRecord> records, String heading) {
        print("\n=== " + heading + " ===");
        if (records.isEmpty()) { print("None found."); return; }
        records.forEach(r -> print(r.toString()));
        print("Total: " + records.size() + " record(s).");
    }

    // ── Utility ──────────────────────────────────────────────────────────────

    private void print(String msg) { System.out.print(msg); if (!msg.endsWith(": ")) System.out.println(); }
    private void printBanner() {
        print("""

                ╔══════════════════════════════════════════╗
                ║     LIBRARY MANAGEMENT SYSTEM v1.0       ║
                ║         Built with Java + CSV            ║
                ╚══════════════════════════════════════════╝
                """);
    }
}
