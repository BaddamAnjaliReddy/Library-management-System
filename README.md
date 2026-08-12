# Library Management System (Java)

A self-contained, console-based Library Management System. No external
dependencies — just the standard Java library.

## Requirements

- Java 11 or newer (JRE is enough to run; JDK is needed only if you want to
  recompile from source). Check with:
  ```
  java -version
  ```

## Running it

**Option 1 — double-click / script**
- Windows: double-click `run.bat` (or run it from a command prompt)
- macOS/Linux: `./run.sh`

**Option 2 — directly**
```
java -jar LibraryManagementSystem.jar
```

A `data/` folder will be created next to the JAR the first time you run it —
that's where your books, members, and loan records are saved as plain text
files (`books.txt`, `members.txt`, `issues.txt`). Just keep the JAR and the
`data/` folder together if you move the app.

## What it does

**Books**
1. Add a book (title, author, ISBN, number of copies)
2. List all books
3. Search books (by title, author, ISBN, or ID)
4. Remove a book (blocked while a copy is still checked out)

**Members**
5. Add a member (name, email, phone)
6. List all members
7. Remove a member (blocked while they still have a book out)

**Circulation**
8. Issue a book to a member (14-day loan period, one copy per member per book)
9. Return a book (auto-calculates a fine if returned late — $5/day overdue)
10. List all active loans
11. List overdue loans
12. View a specific member's full loan history

0. Save everything and exit (data also persists automatically after each
   change is written to disk, but exiting via 0 flushes a final clean copy)

## Recompiling from source

The `source/` folder contains all `.java` files (`Book.java`, `Member.java`,
`IssueRecord.java`, `Library.java`, `Main.java`). To rebuild the JAR yourself:

```bash
cd source
javac -d ../bin *.java
cd ..
jar --create --file LibraryManagementSystem.jar --main-class Main -C bin .
```

## Design notes

- `Book`, `Member`, `IssueRecord` — simple data classes with delimited
  (`~`-separated) text serialization for easy human-readable storage.
- `Library` — all business logic: catalog management, member management,
  issuing/returning, availability checks, fine calculation, and file I/O.
- `Main` — the interactive command-line menu that drives `Library`.
- IDs are auto-generated and prefixed by type: `B001` (books), `M001`
  (members), `I001` (issue/loan records) — this makes them unambiguous when
  typed into prompts.
- A book can't be deleted while a copy is checked out, and a member can't be
  deleted while they have an active loan, to keep loan history consistent.
