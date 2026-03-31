# Project Report — Library Management System
**Course:** Java Programming  
**Project Type:** Bring Your Own Project (BYOP)  
**Student Name:** [Your Name]  
**Institution:** [Your College/Institution]  
**Date:** [Submission Date]

---

## 1. Problem Statement

Libraries — whether in colleges, schools, or neighbourhoods — often manage their books and member records using paper registers or basic spreadsheets. This creates several problems: no quick way to search for a book, no automatic tracking of due dates, and no reliable way to know which books are currently checked out. Late fines are often forgotten or miscalculated. The librarian has no single view of what is overdue.

The goal of this project was to build a simple but complete software solution to these everyday problems, using core Java and file-based data storage, without requiring any external database or framework.

---

## 2. Why This Problem?

I chose this problem for three reasons:

First, it is directly observable. College libraries in particular often still rely on manual registers for issuing and returning books, which creates delays and errors.

Second, it maps cleanly to object-oriented programming. Books, Members, and BorrowRecords are natural classes. Their interactions — a member borrows a book, a book tracks its available copies — demonstrate encapsulation, data flow, and relationships between objects in a way that is easy to reason about.

Third, it is a complete system rather than a toy example. It has persistent storage, business rules (fine calculation, copy availability), and a user interface — all of which are things covered in this course.

---

## 3. Approach and Design

### 3.1 Architecture

The project follows a layered architecture with four distinct layers:

**Model layer** (`library.model`) — Contains the three core entities:
- `Book` — Stores ISBN, title, author, genre, total copies, and available copies. Handles copy tracking internally via `borrowCopy()` and `returnCopy()` methods.
- `Member` — Stores member ID, name, contact details, join date, and active status.
- `BorrowRecord` — Stores the relationship between a member and a book for one borrowing transaction. Calculates fine using `LocalDate` and `ChronoUnit`.

Each model class also implements `toCSV()` and `fromCSV()` methods for serialisation, keeping storage logic close to the data itself.

**Storage layer** (`library.storage`) — `CSVStorage` reads and writes data using `BufferedReader` and `BufferedWriter`. Each entity has its own CSV file. The storage layer knows nothing about business rules — it only reads and writes lines.

**Service layer** (`library.service`) — `LibraryService` is the heart of the application. It holds the in-memory lists of books, members, and records, and implements all business logic: searching, borrowing, returning, generating IDs, and reporting. It calls the storage layer whenever data changes.

**UI layer** (`library.ui`) — `ConsoleUI` is a menu-driven interface built with `Scanner`. It handles all user input and output. It calls the service layer but contains no business logic itself.

### 3.2 Key Design Decisions

**Why CSV over serialisation?** CSV files are human-readable. Anyone can open `books.csv` in Excel or a text editor and see the data. This makes the project easier to demonstrate and debug. Java serialisation would have been quicker to implement but opaque.

**Why auto-generate Member IDs?** Asking users to invent IDs leads to duplicates and inconsistency. Auto-generation (MEM0001, MEM0002...) is simpler and reflects how real systems work.

**Why store fine on the record?** The fine is calculated fresh each time using `calculateFine()`, but it is also stored in the CSV after a return is processed. This means historical records retain the correct fine even if the system date changes later.

**Why 14-day borrow period?** This is the standard period in most college libraries. It is defined as a constant in `BorrowRecord` so it can be changed in one place.

---

## 4. Implementation Highlights

### Fine Calculation

```java
public double calculateFine() {
    LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
    long daysLate = ChronoUnit.DAYS.between(dueDate, checkDate);
    fine = (daysLate > 0) ? daysLate * FINE_PER_DAY : 0.0;
    return fine;
}
```

This method works in two modes: during an active loan it uses today's date to estimate the growing fine; after return it locks in the fine using the actual return date.

### Preventing Double-Borrow

```java
boolean alreadyBorrowed = records.stream()
    .anyMatch(r -> r.getMemberId().equals(memberId)
            && r.getIsbn().equals(isbn) && !r.isReturned());
```

A member cannot borrow the same book twice simultaneously. This is enforced in `LibraryService.borrowBook()` before issuing the record.

### Search Using Streams

```java
public List<Book> searchBooks(String keyword) {
    String kw = keyword.toLowerCase();
    return books.stream()
        .filter(b -> b.getTitle().toLowerCase().contains(kw)
                || b.getAuthor().toLowerCase().contains(kw)
                || b.getGenre().toLowerCase().contains(kw)
                || b.getIsbn().toLowerCase().contains(kw))
        .collect(Collectors.toList());
}
```

A single keyword searches across all relevant fields simultaneously, giving the librarian a flexible and fast search experience.

---

## 5. Challenges Faced

**Handling NULL return dates in CSV** — Java's `LocalDate.parse()` throws an exception if the string is "NULL". The solution was to add an explicit check in `BorrowRecord.fromCSV()`: if the field equals "NULL", set `returnDate` to null; otherwise parse it. Simple but easy to miss.

**Keeping copies in sync** — When a book is borrowed, `availableCopies` decreases; when returned, it increases. The risk was updating the count but forgetting to save. The fix was to always call `storage.saveBooks()` immediately after any copy change, and to handle this inside `LibraryService` rather than the UI, so it cannot be skipped.

**CSV fields containing commas** — Book titles or author names could theoretically contain commas, which would break CSV parsing. The solution was to use `split(",", N)` with a limit equal to the number of fields. This means only the first N-1 commas are treated as delimiters; any commas in the last field are preserved. For a production system, proper CSV quoting would be needed.

---

## 6. OOP Concepts Applied

| Concept | How It Was Applied |
|---|---|
| **Encapsulation** | All fields in `Book`, `Member`, and `BorrowRecord` are private. State changes go through methods (`borrowCopy()`, `calculateFine()`, etc.) not direct field access. |
| **Abstraction** | `ConsoleUI` does not know how data is stored. `LibraryService` does not know how data is displayed. Each layer has one job. |
| **Single Responsibility** | Each class has a clear, single purpose. `CSVStorage` only does file I/O. `LibraryService` only enforces business rules. |
| **Collections** | `ArrayList` stores all entities in memory. Java Streams filter, search, and aggregate records throughout `LibraryService`. |
| **File I/O** | `BufferedReader` and `BufferedWriter` for efficient line-by-line CSV reading and writing. |
| **Date and Time** | `java.time.LocalDate` and `ChronoUnit.DAYS.between()` for due date tracking and fine calculation. |
| **Optional** | `Optional<Book>` and `Optional<Member>` are used to avoid null pointer exceptions on lookups. |

---

## 7. What I Learned

This project taught me that software design decisions matter more than syntax. Choosing where to put logic — in the model, the service, or the UI — affects how readable, testable, and maintainable the code is. Getting the layers right made the code much easier to extend (for example, adding a new report type requires only a new method in `LibraryService` and a new menu option in `ConsoleUI`).

I also learned that file I/O in Java requires careful handling of edge cases: empty files, missing files, malformed lines, and null values. Building the `CSVStorage` class made me appreciate how much work a database would do automatically.

Working with `java.time.LocalDate` was new to me. The immutability of `LocalDate` objects — where every operation returns a new object — is a different mental model from regular objects, and understanding that helped me avoid bugs.

---

## 8. Possible Improvements

If this project were to be extended:

- **GUI** using Java Swing or JavaFX for a more user-friendly interface
- **Database** using SQLite with JDBC instead of CSV files, for better querying and data integrity
- **Book reservations** — allowing members to reserve books that are currently checked out
- **Email notifications** for overdue reminders (using JavaMail)
- **Search by availability** — filter to show only books with copies available

---

## 9. Conclusion

The Library Management System solves a real and observable problem — manual, error-prone book tracking in libraries. It applies core Java concepts including OOP, file I/O, collections, and date handling in a purposeful, integrated way. The layered design makes the code organised and easy to follow, and the CSV-based storage means the data is transparent and portable. This project demonstrates that a useful, complete application can be built with standard Java alone, without any external frameworks or databases.

---

## Appendix — Sample Data

**books.csv**
```
978-0-06-112008-4,To Kill a Mockingbird,Harper Lee,Fiction,3,2
978-0-7432-7356-5,The Alchemist,Paulo Coelho,Fiction,2,2
978-0-14-028329-7,1984,George Orwell,Dystopian,4,3
```

**members.csv**
```
MEM0001,Priya Sharma,priya@example.com,9876543210,2025-01-10,true
MEM0002,Arjun Mehta,arjun@example.com,9988776655,2025-02-14,true
```

**borrow_records.csv**
```
BR00001,MEM0001,978-0-14-028329-7,2025-03-01,2025-03-15,NULL,0.0
BR00002,MEM0002,978-0-06-112008-4,2025-02-20,2025-03-06,2025-03-10,8.0
```
