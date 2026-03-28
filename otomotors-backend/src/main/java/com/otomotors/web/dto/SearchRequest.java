package com.otomotors.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SearchRequest(String query, @JsonProperty("topK") Integer topK) {
}
