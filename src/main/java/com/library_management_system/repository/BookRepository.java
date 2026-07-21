package com.library_management_system.repository;

import com.library_management_system.entity.Book;
import com.library_management_system.enums.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    // Tìm kiếm theo tiêu đề (không phân biệt hoa thường, có phân trang + sort)
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Tìm kiếm theo ISBN (chính xác)
    boolean existsByIsbn(String isbn);

    // Tìm kiếm theo thể loại (có phân trang)
    Page<Book> findByCategoryId(Long categoryId, Pageable pageable);

    // Tìm kiếm theo tác giả (có phân trang)
    Page<Book> findByAuthorId(Long authorId, Pageable pageable);

    // Tìm kiếm theo nhà xuất bản (có phân trang)
    Page<Book> findByPublisherId(Long publisherId, Pageable pageable);

    // Tìm kiếm theo trạng thái (có phân trang)
    Page<Book> findByStatus(BookStatus status, Pageable pageable);

    // Tìm kiếm tổng hợp: title + author name + isbn (full-text search đơn giản, có phân trang)
    @Query("""
            SELECT b FROM Book b
            JOIN b.author a
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(b.title)    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(b.isbn)     LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(a.authorName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            AND (:categoryId IS NULL OR b.category.id = :categoryId)
            AND (:status    IS NULL OR b.status      = :status)
            """)
    Page<Book> searchBooks(
            @Param("keyword")    String keyword,
            @Param("categoryId") Long categoryId,
            @Param("status")     BookStatus status,
            Pageable pageable
    );

}
