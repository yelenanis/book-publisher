package com.lena.books.publish.model.request;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CreateUpdateBookRequest {
    private String title;
    private String description;
    private BigDecimal price;
    private byte[] coverImage;
    private String author;
}
