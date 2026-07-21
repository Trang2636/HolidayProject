package com.library_management_system.service.impl;

import com.library_management_system.dto.book.BookRequest;
import com.library_management_system.dto.book.BookResponse;
import com.library_management_system.dto.book.BookSearchRequest;
import com.library_management_system.dto.common.PageResponse;
import com.library_management_system.entity.Author;
import com.library_management_system.entity.Book;
import com.library_management_system.entity.Category;
import com.library_management_system.entity.Publisher;
import com.library_management_system.repository.AuthorRepository;
import com.library_management_system.repository.BookRepository;
import com.library_management_system.repository.CategoryRepository;
import com.library_management_system.repository.PublisherRepository;
import com.library_management_system.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final PublisherRepository publisherRepository;

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new IllegalArgumentException("ISBN đã tồn tại");
        }

        Book book = Book.builder()
                .isbn(request.getIsbn())
                .title(request.getTitle())
                .quantity(request.getQuantity())
                .availableQuantity(request.getQuantity())
                .price(request.getPrice())
                .status(request.getStatus())
                .category(findCategory(request.getCategoryId()))
                .author(findAuthor(request.getAuthorId()))
                .publisher(findPublisher(request.getPublisherId()))
                .build();

        return mapToResponse(bookRepository.save(book));
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách với ID: " + id));

        if (!book.getIsbn().equals(request.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new IllegalArgumentException("ISBN đã tồn tại");
        }

        int borrowedQuantity = book.getQuantity() - book.getAvailableQuantity();
        if (request.getQuantity() < borrowedQuantity) {
            throw new IllegalArgumentException("Số lượng mới không được nhỏ hơn số sách đang được mượn");
        }

        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setQuantity(request.getQuantity());
        book.setAvailableQuantity(request.getQuantity() - borrowedQuantity);
        book.setPrice(request.getPrice());
        book.setStatus(request.getStatus());
        book.setCategory(findCategory(request.getCategoryId()));
        book.setAuthor(findAuthor(request.getAuthorId()));
        book.setPublisher(findPublisher(request.getPublisherId()));

        return mapToResponse(bookRepository.save(book));
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách với ID: " + id));
        if (book.getQuantity() > book.getAvailableQuantity()) {
            throw new IllegalArgumentException("Không thể xóa sách đang được mượn");
        }
        bookRepository.delete(book);
    }

    @Override
    public BookResponse findById(Long id) {
        return bookRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách với ID: " + id));
    }

    @Override
    public PageResponse<BookResponse> searchBooks(BookSearchRequest request) {
        Sort.Direction direction = "DESC".equalsIgnoreCase(request.getSortDir())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String sortBy = request.getSortBy() == null || request.getSortBy().isBlank()
                ? "title"
                : request.getSortBy();
        int page = Math.max(request.getPage(), 0);
        int size = request.getSize() <= 0 ? 10 : request.getSize();

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<Book> books = bookRepository.searchBooks(
                request.getKeyword(),
                request.getCategoryId(),
                request.getStatus(),
                pageable
        );

        return PageResponse.<BookResponse>builder()
                .content(books.getContent().stream().map(this::mapToResponse).toList())
                .currentPage(books.getNumber())
                .totalPages(books.getTotalPages())
                .totalElements(books.getTotalElements())
                .pageSize(books.getSize())
                .isFirst(books.isFirst())
                .isLast(books.isLast())
                .build();
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thể loại với ID: " + id));
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tác giả với ID: " + id));
    }

    private Publisher findPublisher(Long id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà xuất bản với ID: " + id));
    }

    private BookResponse mapToResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .quantity(book.getQuantity())
                .availableQuantity(book.getAvailableQuantity())
                .price(book.getPrice())
                .status(book.getStatus())
                .categoryId(book.getCategory().getId())
                .categoryName(book.getCategory().getCategoryName())
                .authorId(book.getAuthor().getId())
                .authorName(book.getAuthor().getAuthorName())
                .publisherId(book.getPublisher().getId())
                .publisherName(book.getPublisher().getPublisherName())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }
}
