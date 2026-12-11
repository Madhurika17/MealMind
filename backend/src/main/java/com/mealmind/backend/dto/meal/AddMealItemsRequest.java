package com.mealmind.backend.dto.meal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Items to append to an existing meal; existing items and their nutrition snapshots are untouched. */
public record AddMealItemsRequest(
        @NotEmpty
        List<@Valid MealItemRequest> items
) {
}
