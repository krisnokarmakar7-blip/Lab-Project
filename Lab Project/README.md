# Central Library Management System (Java Swing + Text-File Storage)

A desktop **Library Management System** built in **Java Swing** with a warm forest-teal & ivory library theme and left-side vertical tab navigation. All records are stored in plain text files inside `data/`.

## Features
1. **Home / Find Books (`Home / Find Books` Tab):**
   - Instant book search bar on the Home screen to find any book by Title, Book ID (`BK-101`), Author, Category, or Rack/Table location, along with live availability status (`AVAILABLE` / `OUT OF STOCK`).
2. **Manage Books & Racks (`data/books.txt`):**
   - Book IDs follow `BK-101`, `BK-102`, ... format.
   - Librarians can add, update, and delete books with their exact **Rack** and **Reading Table** location.
3. **Customers / Members (`data/members.txt`):**
   - **Auto-Generated Customer ID (`C-101+`):** Automatically assigns `C-101`, `C-102`, `C-103`, ... when adding a new customer.
   - Search customers instantly by Customer ID (`C-101`), Name, or Phone number.
4. **Borrow & Return System (`data/borrows.txt`):**
   - Search/filter **Customer ID (`C-101`)** directly in the Borrow tab, pick an available **Book (`BK-101`)**, and choose borrow duration (`3` to `30 Days`) with automatic due-date and overdue tracking.

## How to Compile & Run
1. Extract this ZIP file directly into a project folder.
2. Open terminal/command prompt inside that folder.
3. Compile and run:
   ```bash
   javac src/*.java
   java -cp src LibraryManagementSystem
   ```
