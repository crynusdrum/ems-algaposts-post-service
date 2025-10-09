package com.algaworks.algaposts.post.service.api.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PostOutput {

    private String id;
    private String title;
    private String body;
    private String author;
    private Integer wordCount;
    private Double calculatedValue;
}
