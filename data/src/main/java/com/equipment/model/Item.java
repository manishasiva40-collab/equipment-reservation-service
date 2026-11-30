
package com.equipment.model;

public record Item(
        String itemId,
        String name,
        int totalQuantity) {

    public Item {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("Item ID is required");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required");
        }

        if (totalQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive");
        }
    }
}
