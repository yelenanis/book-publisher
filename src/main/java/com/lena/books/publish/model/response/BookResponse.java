package com.lena.books.publish.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookResponse {


    private Long id;

    private String title;

    private String description;

    private BigDecimal price;

    private byte[] coverImage;

    private String author;
}
