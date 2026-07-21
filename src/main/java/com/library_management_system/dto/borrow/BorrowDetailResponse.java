package com.library_management_system.dto.borrow;

import com.library_management_system.enums.ReturnStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowDetailResponse {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private ReturnStatus returnStatus;

}
