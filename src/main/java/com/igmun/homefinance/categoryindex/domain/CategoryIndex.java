package com.igmun.homefinance.categoryindex.domain;

public record CategoryIndex(Long id, String description, Long categoryId) {
  public CategoryIndex(String description, Long categoryId) {
    this(null, description, categoryId);
  }
}
