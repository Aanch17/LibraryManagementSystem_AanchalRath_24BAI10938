package library.service;

import library.model.Book;
import library.model.BorrowRecord;
import library.model.Member;
import library.storage.CSVStorage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class LibraryService {
    private final List<Book> books;
    private final List<Member> members;
    private final List<BorrowRecord> records;
    private final CSVStorage storage;
    private int recordCounter;

    public LibraryService(String dataDir) {
        this.storage = new CSVStorage(dataDir);
        this.books   = storage.loadBooks();
        this.members = storage.loadMembers();
        this.records = storage.loadRecords();
        this.recordCounter = records.size();
    }

    // ── Book Operations ──────────────────────────────────────────────────────

    public boolean addBook(Book book) {
        if (findBookByIsbn(book.getIsbn()).isPresent()) return false;
        books.add(book);
        storage.saveBooks(books);
        return true;
    }

    public boolean removeBook(String isbn) {
        boolean hasActiveLoans = records.stream()
                .anyMatch(r -> r.getIsbn().equals(isbn) && !r.isReturned());
        if (hasActiveLoans) return false;
        boolean removed = books.removeIf(b -> b.getIsbn().equals(isbn));
        if (removed) storage.saveBooks(books);
        return removed;
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equalsIgnoreCase(isbn)).findFirst();
    }

    public List<Book> searchBooks(String keyword) {
        String kw = keyword.toLowerCase();
        return books.stream()
                .filter(b -> b.getTitle().toLowerCase().contains(kw)
                        || b.getAuthor().toLowerCase().contains(kw)
                        || b.getGenre().toLowerCase().contains(kw)
                        || b.getIsbn().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    public List<Book> getAllBooks() { return new ArrayList<>(books); }

    // ── Member Operations ────────────────────────────────────────────────────

    public boolean registerMember(Member member) {
        if (findMemberById(member.getMemberId()).isPresent()) return false;
        members.add(member);
        storage.saveMembers(members);
        return true;
    }

    public boolean deactivateMember(String memberId) {
        Optional<Member> member = findMemberById(memberId);
        if (member.isEmpty()) return false;
        member.get().setActive(false);
        storage.saveMembers(members);
        return true;
    }

    public Optional<Member> findMemberById(String memberId) {
        return members.stream().filter(m -> m.getMemberId().equalsIgnoreCase(memberId)).findFirst();
    }

    public List<Member> searchMembers(String keyword) {
        String kw = keyword.toLowerCase();
        return members.stream()
                .filter(m -> m.getName().toLowerCase().contains(kw)
                        || m.getEmail().toLowerCase().contains(kw)
                        || m.getMemberId().toLowerCase().contains(kw))
                .collect(Collectors.toList());
    }

    public List<Member> getAllMembers() { return new ArrayList<>(members); }

    // ── Borrow / Return ──────────────────────────────────────────────────────

    public String borrowBook(String memberId, String isbn) {
        Optional<Member> member = findMemberById(memberId);
        if (member.isEmpty())            return "Member not found.";
        if (!member.get().isActive())    return "Member account is inactive.";

        Optional<Book> book = findBookByIsbn(isbn);
        if (book.isEmpty())              return "Book not found.";
        if (!book.get().isAvailable())   return "No copies available right now.";

        boolean alreadyBorrowed = records.stream()
                .anyMatch(r -> r.getMemberId().equals(memberId)
                        && r.getIsbn().equals(isbn) && !r.isReturned());
        if (alreadyBorrowed) return "Member already has this book borrowed.";

        String recordId = "BR" + String.format("%05d", ++recordCounter);
        BorrowRecord record = new BorrowRecord(recordId, memberId, isbn);
        book.get().borrowCopy();

        records.add(record);
        storage.saveRecords(records);
        storage.saveBooks(books);

        return String.format("Success! Record ID: %s  |  Due date: %s", recordId, record.getDueDate());
    }

    public String returnBook(String recordId) {
        Optional<BorrowRecord> opt = records.stream()
                .filter(r -> r.getRecordId().equalsIgnoreCase(recordId))
                .findFirst();
        if (opt.isEmpty())         return "Record not found.";
        BorrowRecord record = opt.get();
        if (record.isReturned())   return "This book was already returned.";

        record.setReturnDate(LocalDate.now());
        double fine = record.calculateFine();

        findBookByIsbn(record.getIsbn()).ifPresent(Book::returnCopy);

        storage.saveRecords(records);
        storage.saveBooks(books);

        if (fine > 0)
            return String.format("Returned. Late fine: ₹%.2f (please collect at the desk).", fine);
        return "Returned on time. Thank you!";
    }

    // ── Reports ──────────────────────────────────────────────────────────────

    public List<BorrowRecord> getActiveLoans() {
        return records.stream().filter(r -> !r.isReturned()).collect(Collectors.toList());
    }

    public List<BorrowRecord> getOverdueLoans() {
        return records.stream().filter(BorrowRecord::isOverdue).collect(Collectors.toList());
    }

    public List<BorrowRecord> getMemberHistory(String memberId) {
        return records.stream()
                .filter(r -> r.getMemberId().equalsIgnoreCase(memberId))
                .collect(Collectors.toList());
    }

    public double getTotalFinesCollected() {
        return records.stream()
                .filter(BorrowRecord::isReturned)
                .mapToDouble(BorrowRecord::getFine)
                .sum();
    }

    // ── ID Generator ─────────────────────────────────────────────────────────

    public String generateMemberId() {
        int next = members.size() + 1;
        return "MEM" + String.format("%04d", next);
    }
}
