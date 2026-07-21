package com.library_management_system.entity;

import com.library_management_system.enums.BookStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book extends BaseEntity {

    @NotBlank(message = "{book.isbn.notblank}")
    @Size(max = 20, message = "{book.isbn.size}")
    @Column(name = "isbn", unique = true, nullable = false, length = 20)
    private String isbn;

    @NotBlank(message = "{book.title.notblank}")
    @Size(max = 255, message = "{book.title.size}")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @NotNull(message = "{book.quantity.notnull}")
    @Min(value = 0, message = "{book.quantity.min}")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @NotNull(message = "{book.availableQuantity.notnull}")
    @Min(value = 0, message = "{book.availableQuantity.min}")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @NotNull(message = "{book.price.notnull}")
    @DecimalMin(value = "0.01", message = "{book.price.min}")
    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @NotNull(message = "{book.status.notnull}")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookStatus status;

    // Quan hệ N-1 với Category
    @NotNull(message = "{book.category.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Quan hệ N-1 với Author (Giả định 1 sách có 1 tác giả chính theo form nhập liệu của SRS)
    @NotNull(message = "{book.author.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    // Quan hệ N-1 với Publisher
    @NotNull(message = "{book.publisher.notnull}")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "publisher_id", nullable = false)
    private Publisher publisher;

    // Quan hệ 1-N với BorrowDetail (Chi tiết mượn)
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<BorrowDetail> borrowDetails = new ArrayList<>();

    // Quan hệ 1-N với Reservation (Đặt trước)
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

}
