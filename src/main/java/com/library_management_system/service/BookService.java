package com.library_management_system.service;

import com.library_management_system.dto.book.BookRequest;
import com.library_management_system.dto.book.BookResponse;
import com.library_management_system.dto.book.BookSearchRequest;
import com.library_management_system.dto.common.PageResponse;

public interface BookService {

    BookResponse createBook(BookRequest request);

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);

    BookResponse findById(Long id);

    PageResponse<BookResponse> searchBooks(BookSearchRequest request);

}
