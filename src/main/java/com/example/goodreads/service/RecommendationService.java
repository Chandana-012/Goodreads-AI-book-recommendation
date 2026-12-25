package com.example.goodreads.service;

import com.example.goodreads.model.BookSuggestion;

// TODO Step 4: one method: BookSuggestion getNextRead(int bookId);
public interface RecommendationService {
     BookSuggestion getNextRead(int bookId);

}
