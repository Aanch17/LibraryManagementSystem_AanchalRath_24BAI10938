# Library Management System

A console-based Library Management System built in Java that handles books, members, borrowing, returns, and late fines — with all data persisted to CSV files.

---

## Student Details

| Field | Details |
|---|---|
| **Name** | Aanchal Rath |
| **Registration Number** | 24BAI10938 |
| **Slot** | B14+D21 |
| **Faculty** | Dr. Kamlesh Chandravanshi |
| **Project Type** | BYOP (Bring Your Own Project) — Java Programming |

---

## Features

- **Book Management** — Add, remove, and search books by title, author, genre, or ISBN. Tracks available vs total copies.
- **Member Registration** — Register library members with auto-generated IDs. Search, view, and deactivate accounts.
- **Borrow & Return** — Issue books to members, track due dates (14-day period), and process returns.
- **Fine Calculation** — Automatically calculates late fines at ₹2 per overdue day when a book is returned.
- **Reports** — View all active loans, overdue books, and total fines collected.
- **CSV Persistence** — All data is saved to `data/books.csv`, `data/members.csv`, and `data/borrow_records.csv` automatically.

---

## Project Structure

```
LibraryManagementSystem/
├── src/
│   ├── Main.java
│   └── library/
│       ├── model/
│       │   ├── Book.java
│       │   ├── Member.java
│       │   └── BorrowRecord.java
│       ├── service/
│       │   └── LibraryService.java
│       ├── storage/
│       │   └── CSVStorage.java
│       └── ui/
│           └── ConsoleUI.java
├── data/
└── README.md
```

---

## Requirements

- Java 17 or later (JDK)
- No external libraries required

---

## How to Run

### 1. Clone the repository

```bash
git clone https://github.com/aanchalrath/LibraryManagementSystem.git
cd LibraryManagementSystem
```

### 2. Compile

```bash
mkdir -p out
javac -d out -sourcepath src src/Main.java src/library/model/*.java src/library/storage/*.java src/library/service/*.java src/library/ui/*.java
```

### 3. Run

```bash
java -cp out Main
```

The `data/` folder is created automatically on first run.

---

## Usage Walkthrough

```
1. Book Management
   → Add a book: enter ISBN, title, author, genre, number of copies
   → Search: type any keyword (e.g. "Tolkien" or "Fantasy")

2. Member Management
   → Register: system auto-assigns a Member ID (e.g. MEM0001)
   → View history: see all books a member has borrowed

3. Borrow / Return
   → Borrow: provide Member ID + ISBN → get a Record ID + due date
   → Return: provide the Record ID → system calculates fine if overdue

4. Reports
   → Active loans: all books currently checked out
   → Overdue books: all loans past their due date, with days overdue
   → Fines collected: total revenue from late returns
```

---

## CSV File Format

**books.csv** — `isbn,title,author,genre,totalCopies,availableCopies`

**members.csv** — `memberId,name,email,phone,joinDate,active`

**borrow_records.csv** — `recordId,memberId,isbn,borrowDate,dueDate,returnDate,fine`

(`returnDate` is `NULL` if the book has not been returned yet.)

---

## OOP Concepts Demonstrated

| Concept | Where Used |
|---|---|
| Classes & Objects | `Book`, `Member`, `BorrowRecord` |
| Encapsulation | Private fields with getters/setters in all model classes |
| Abstraction | `LibraryService` hides storage details from the UI |
| Single Responsibility | Model / Service / Storage / UI are clearly separated |
| Collections | `ArrayList` and Java Streams throughout `LibraryService` |
| File I/O | `BufferedReader` / `BufferedWriter` in `CSVStorage` |
| Date & Time | `java.time.LocalDate` and `ChronoUnit` for due dates and fines |

---

## Author

**Aanchal Rath**  
Registration Number: 24BAI10938  
Slot: B14+D21  
Faculty: Dr. Kamlesh Chandravanshi  
Java Programming Course — BYOP Capstone Project
