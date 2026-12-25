package com.example.goodreads.model;

// TODO Step 3: what the AI must fill in. A plain class with getters and setters:
//   bookId (int), title (String), reason (String)
public class BookSuggestion {
    private int bookId;
    private String title;
    private String reason;

    // Getter and Setter for bookId
    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    // Getter and Setter for title
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // Getter and Setter for reason
    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

}
