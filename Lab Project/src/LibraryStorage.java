import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class LibraryStorage {
    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + File.separator + "books.txt";
    private static final String MEMBERS_FILE = DATA_DIR + File.separator + "members.txt";
    private static final String BORROWS_FILE = DATA_DIR + File.separator + "borrows.txt";

    public static void ensureStorageExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();

        try {
            File bFile = new File(BOOKS_FILE);
            if (!bFile.exists()) {
                bFile.createNewFile();
                List<Book> sampleBooks = new ArrayList<>();
                sampleBooks.add(new Book("BK-101", "Introduction to Algorithms", "Thomas H. Cormen", "Computer Science", "Rack-A1 / Table-1", 5, 4));
                sampleBooks.add(new Book("BK-102", "Clean Code", "Robert C. Martin", "Programming", "Rack-A2 / Table-1", 4, 4));
                sampleBooks.add(new Book("BK-103", "Effective Java", "Joshua Bloch", "Programming", "Rack-A2 / Table-2", 3, 2));
                sampleBooks.add(new Book("BK-104", "Operating System Concepts", "Abraham Silberschatz", "Computer Science", "Rack-B1 / Table-3", 6, 6));
                sampleBooks.add(new Book("BK-105", "Himu Somogro", "Humayun Ahmed", "Literature", "Rack-C4 / Table-5", 10, 10));
                saveBooks(sampleBooks);
            }

            File mFile = new File(MEMBERS_FILE);
            if (!mFile.exists()) {
                mFile.createNewFile();
                List<Member> sampleMembers = new ArrayList<>();
                sampleMembers.add(new Member("C-101", "Tanvir Ahmed", "01711-223344", "Student"));
                sampleMembers.add(new Member("C-102", "Nusrat Jahan", "01819-556677", "Student"));
                sampleMembers.add(new Member("C-103", "Dr. Mahmudul Hasan", "01912-889900", "Faculty"));
                saveMembers(sampleMembers);
            }

            File brFile = new File(BORROWS_FILE);
            if (!brFile.exists()) {
                brFile.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Book> loadBooks() {
        ensureStorageExists();
        List<Book> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Book b = Book.fromFileString(line);
                    if (b != null) list.add(b);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveBooks(List<Book> books) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKS_FILE))) {
            for (Book b : books) {
                bw.write(b.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Member> loadMembers() {
        ensureStorageExists();
        List<Member> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(MEMBERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Member m = Member.fromFileString(line);
                    if (m != null) list.add(m);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveMembers(List<Member> members) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(MEMBERS_FILE))) {
            for (Member m : members) {
                bw.write(m.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<BorrowRecord> loadBorrows() {
        ensureStorageExists();
        List<BorrowRecord> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BORROWS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    BorrowRecord r = BorrowRecord.fromFileString(line);
                    if (r != null) list.add(r);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveBorrows(List<BorrowRecord> records) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BORROWS_FILE))) {
            for (BorrowRecord r : records) {
                bw.write(r.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
