package com.library_management_system.dto.book;

import com.library_management_system.enums.BookStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookSearchRequest {

    private String keyword;       // Tìm theo title / isbn / authorName
    private Long categoryId;      // Lọc theo thể loại
    private Long authorId;        // Lọc theo tác giả
    private Long publisherId;     // Lọc theo nhà xuất bản
    private BookStatus status;    // Lọc theo trạng thái
    private String sortBy;        // Trường sắp xếp (title, createdAt, ...)
    private String sortDir;       // ASC hoặc DESC
    private int page;             // Trang hiện tại (0-indexed)
    private int size;             // Số phần tử mỗi trang

}
