package com.library_management_system.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "publishers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Publisher extends BaseEntity {

    @NotBlank(message = "{publisher.name.notblank}")
    @Size(max = 150, message = "{publisher.name.size}")
    @Column(name = "publisher_name", unique = true, nullable = false, length = 150)
    private String publisherName;

    @Size(max = 255, message = "{publisher.address.size}")
    @Column(name = "address", length = 255)
    private String address;

    @Size(max = 100, message = "{publisher.email.size}")
    @Email(message = "{publisher.email.invalid}")
    @Column(name = "email", length = 100)
    private String email;

    @Size(max = 15, message = "{publisher.phone.size}")
    @Column(name = "phone", length = 15)
    private String phone;

    @Size(max = 255, message = "{publisher.website.size}")
    @Column(name = "website", length = 255)
    private String website;

    @OneToMany(mappedBy = "publisher", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Book> books = new ArrayList<>();
}
