package com.example.goodreads.serviceimpl;

import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.goodreads.entity.Book;
import com.example.goodreads.exception.BookNotFoundException;
import com.example.goodreads.model.BookSuggestion;
import com.example.goodreads.repository.BookRepository;
import com.example.goodreads.service.RecommendationService;

@Service
public class RecommendationServiceImpl implements RecommendationService {

        private static final String NEXT_READ_TEMPLATE = """
                        A reader just finished "{title}", published by {publisher}.
                        Recommend the one book they would enjoy next.
                        Choose only from this list of our books (id - title):
                        {catalogue}
                        Give the bookId and title exactly as in the list, and one
                        short sentence saying why.
                        """;

        @Autowired
        private BookRepository bookRepository;

        private final ChatClient chatClient;

        public RecommendationServiceImpl(ChatClient.Builder builder) {
                this.chatClient = builder
                                .defaultSystem("You are a friendly librarian.")
                                .build();
        }

        @Override
        public BookSuggestion getNextRead(int bookId) {

                Book book = bookRepository.findById(bookId)
                                .orElseThrow(() -> new BookNotFoundException(bookId));

                String catalogue = bookRepository.findAll().stream()
                                .filter(b -> b.getId() != bookId)
                                .map(b -> b.getId() + " - " + b.getName())
                                .collect(Collectors.joining("\n"));

                return chatClient.prompt()
                                .user(u -> u.text(NEXT_READ_TEMPLATE)
                                                .param("title", book.getName())
                                                .param("publisher",
                                                                book.getPublisher().getPublisherName())
                                                .param("catalogue", catalogue))
                                .call()
                                .entity(BookSuggestion.class);
        }
}