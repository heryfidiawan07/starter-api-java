package com.starter.api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PageMeta {
    private int page;
    @JsonProperty("per_page")
    private int perPage;
    private long total;
    @JsonProperty("total_page")
    private int totalPage;
}
