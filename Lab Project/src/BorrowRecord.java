public class BorrowRecord {
    private String issueId;
    private String memberId;
    private String memberName;
    private String bookId;
    private String bookTitle;
    private String issueDate;
    private int daysAllowed;
    private String dueDate;
    private String status;

    public BorrowRecord(String issueId, String memberId, String memberName, String bookId, String bookTitle,
                        String issueDate, int daysAllowed, String dueDate, String status) {
        this.issueId = issueId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.daysAllowed = daysAllowed;
        this.dueDate = dueDate;
        this.status = status;
    }

    public String getIssueId() { return issueId; }
    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public String getIssueDate() { return issueDate; }
    public int getDaysAllowed() { return daysAllowed; }
    public String getDueDate() { return dueDate; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public String toFileString() {
        return issueId + "|" + memberId + "|" + memberName + "|" + bookId + "|" + bookTitle + "|" +
               issueDate + "|" + daysAllowed + "|" + dueDate + "|" + status;
    }

    public static BorrowRecord fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length != 9) return null;
        return new BorrowRecord(
            p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), p[4].trim(),
            p[5].trim(), Integer.parseInt(p[6].trim()), p[7].trim(), p[8].trim()
        );
    }
}
