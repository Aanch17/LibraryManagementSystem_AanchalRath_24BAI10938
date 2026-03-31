package library.storage;

import library.model.Book;
import library.model.BorrowRecord;
import library.model.Member;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CSVStorage {
    private final String dataDir;

    private static final String BOOKS_FILE   = "books.csv";
    private static final String MEMBERS_FILE = "members.csv";
    private static final String RECORDS_FILE = "borrow_records.csv";

    public CSVStorage(String dataDir) {
        this.dataDir = dataDir;
        new File(dataDir).mkdirs();
    }

    // ── Books ────────────────────────────────────────────────────────────────

    public List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        for (String line : readLines(BOOKS_FILE)) {
            try { books.add(Book.fromCSV(line)); } catch (Exception ignored) {}
        }
        return books;
    }

    public void saveBooks(List<Book> books) {
        List<String> lines = new ArrayList<>();
        for (Book b : books) lines.add(b.toCSV());
        writeLines(BOOKS_FILE, lines);
    }

    // ── Members ──────────────────────────────────────────────────────────────

    public List<Member> loadMembers() {
        List<Member> members = new ArrayList<>();
        for (String line : readLines(MEMBERS_FILE)) {
            try { members.add(Member.fromCSV(line)); } catch (Exception ignored) {}
        }
        return members;
    }

    public void saveMembers(List<Member> members) {
        List<String> lines = new ArrayList<>();
        for (Member m : members) lines.add(m.toCSV());
        writeLines(MEMBERS_FILE, lines);
    }

    // ── Borrow Records ───────────────────────────────────────────────────────

    public List<BorrowRecord> loadRecords() {
        List<BorrowRecord> records = new ArrayList<>();
        for (String line : readLines(RECORDS_FILE)) {
            try { records.add(BorrowRecord.fromCSV(line)); } catch (Exception ignored) {}
        }
        return records;
    }

    public void saveRecords(List<BorrowRecord> records) {
        List<String> lines = new ArrayList<>();
        for (BorrowRecord r : records) lines.add(r.toCSV());
        writeLines(RECORDS_FILE, lines);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private List<String> readLines(String filename) {
        List<String> lines = new ArrayList<>();
        File file = new File(dataDir, filename);
        if (!file.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading " + filename + ": " + e.getMessage());
        }
        return lines;
    }

    private void writeLines(String filename, List<String> lines) {
        File file = new File(dataDir, filename);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing " + filename + ": " + e.getMessage());
        }
    }
}
