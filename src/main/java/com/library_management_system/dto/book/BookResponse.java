package com.library_management_system.dto.book;

import com.library_management_system.enums.BookStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookResponse {

    private Long id;
    private String isbn;
    private String title;
    private Integer quantity;
    private Integer availableQuantity;
    private BigDecimal price;
    private BookStatus status;

    // Thông tin liên kết (flatten để tránh N+1)
    private Long categoryId;
    private String categoryName;

    private Long authorId;
    private String authorName;

    private Long publisherId;
    private String publisherName;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
