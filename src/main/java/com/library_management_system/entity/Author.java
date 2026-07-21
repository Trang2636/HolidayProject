package com.library_management_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Author extends BaseEntity {

    @NotBlank(message = "{author.name.notblank}")
    @Size(max = 150, message = "{author.name.size}")
    @Column(name = "author_name", nullable = false, length = 150)
    private String authorName;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Size(max = 100, message = "{author.nationality.size}")
    @Column(name = "nationality", length = 100)
    private String nationality;

    @Column(name = "biography", columnDefinition = "TEXT")
    private String biography;

    @OneToMany(mappedBy = "author", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Book> books = new ArrayList<>();
}
