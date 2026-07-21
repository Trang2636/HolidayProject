package com.library_management_system.dto.publisher;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublisherResponse {

    private Long id;
    private String publisherName;
    private String address;
    private String email;
    private String phone;
    private String website;
    private int totalBooks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
