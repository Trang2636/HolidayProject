package com.library_management_system.dto.author;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorResponse {

    private Long id;
    private String authorName;
    private LocalDate birthday;
    private String nationality;
    private String biography;
    private int totalBooks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
