package com.igmun.homefinance.category.infrastructure.rest;

import java.util.Collection;

public record ListCategoryResponse(Collection<CategoryDto> categories) {
}
