package library.model;

public class Book {
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, String genre, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public Book(String isbn, String title, String author, String genre, int totalCopies, int availableCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void borrowCopy() {
        if (availableCopies > 0) availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies < totalCopies) availableCopies++;
    }

    public String toCSV() {
        return String.join(",", isbn, title, author, genre,
                String.valueOf(totalCopies), String.valueOf(availableCopies));
    }

    public static Book fromCSV(String line) {
        String[] parts = line.split(",", 6);
        return new Book(parts[0], parts[1], parts[2], parts[3],
                Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
    }

    @Override
    public String toString() {
        return String.format("%-14s %-30s %-20s %-15s  Copies: %d/%d",
                isbn, title, author, genre, availableCopies, totalCopies);
    }
}
