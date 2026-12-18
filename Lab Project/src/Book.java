public class Book {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private String rackShelf;
    private int totalCopies;
    private int availableCopies;

    public Book(String bookId, String title, String author, String category, String rackShelf, int totalCopies, int availableCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.rackShelf = rackShelf;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public String getRackShelf() { return rackShelf; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setCategory(String category) { this.category = category; }
    public void setRackShelf(String rackShelf) { this.rackShelf = rackShelf; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public String toFileString() {
        return bookId + "|" + title + "|" + author + "|" + category + "|" + rackShelf + "|" + totalCopies + "|" + availableCopies;
    }

    public static Book fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length != 7) return null;
        return new Book(
            p[0].trim(),
            p[1].trim(),
            p[2].trim(),
            p[3].trim(),
            p[4].trim(),
            Integer.parseInt(p[5].trim()),
            Integer.parseInt(p[6].trim())
        );
    }
}
