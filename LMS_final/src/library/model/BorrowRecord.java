package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BorrowRecord {
    public static final int BORROW_DAYS = 14;
    public static final double FINE_PER_DAY = 2.0; // ₹2 per day

    private String recordId;
    private String memberId;
    private String isbn;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null if not yet returned
    private double fine;

    public BorrowRecord(String recordId, String memberId, String isbn) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.isbn = isbn;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(BORROW_DAYS);
        this.returnDate = null;
        this.fine = 0.0;
    }

    public BorrowRecord(String recordId, String memberId, String isbn,
                        LocalDate borrowDate, LocalDate dueDate,
                        LocalDate returnDate, double fine) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.isbn = isbn;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
    }

    public String getRecordId() { return recordId; }
    public String getMemberId() { return memberId; }
    public String getIsbn() { return isbn; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }
    public boolean isReturned() { return returnDate != null; }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public double calculateFine() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        long daysLate = ChronoUnit.DAYS.between(dueDate, checkDate);
        fine = (daysLate > 0) ? daysLate * FINE_PER_DAY : 0.0;
        return fine;
    }

    public boolean isOverdue() {
        return !isReturned() && LocalDate.now().isAfter(dueDate);
    }

    public long daysOverdue() {
        if (!isOverdue()) return 0;
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    public String toCSV() {
        return String.join(",", recordId, memberId, isbn,
                borrowDate.toString(), dueDate.toString(),
                returnDate != null ? returnDate.toString() : "NULL",
                String.valueOf(fine));
    }

    public static BorrowRecord fromCSV(String line) {
        String[] parts = line.split(",", 7);
        LocalDate returnDate = parts[5].equals("NULL") ? null : LocalDate.parse(parts[5]);
        return new BorrowRecord(parts[0], parts[1], parts[2],
                LocalDate.parse(parts[3]), LocalDate.parse(parts[4]),
                returnDate, Double.parseDouble(parts[6]));
    }

    @Override
    public String toString() {
        String status = isReturned()
                ? "Returned: " + returnDate
                : (isOverdue() ? "OVERDUE by " + daysOverdue() + " days" : "Due: " + dueDate);
        return String.format("%-12s  Member: %-10s  ISBN: %-14s  Borrowed: %s  %s  Fine: ₹%.2f",
                recordId, memberId, isbn, borrowDate, status, calculateFine());
    }
}
