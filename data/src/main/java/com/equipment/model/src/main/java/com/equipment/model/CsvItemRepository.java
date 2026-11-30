
package com.equipment.repository;

import com.equipment.model.Item;

import java.nio.file.*;
import java.util.*;

public class CsvItemRepository implements ItemRepository {

    private final Path file;

    public CsvItemRepository(Path file) {
        this.file = file;
    }

    @Override
    public List<Item> findAll() {

        try {
            List<String> lines = Files.readAllLines(file);
            List<Item> items = new ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                if (lines.get(i).isBlank()) {
                    continue;
                }

                String[] p = lines.get(i).split(",", -1);

                if (p.length != 3) {
                    throw new IllegalStateException(
                            "Invalid item CSV row " + (i + 1));
                }

                items.add(new Item(
                        p[0].trim(),
                        p[1].trim(),
                        Integer.parseInt(p[2].trim())));
            }

            return List.copyOf(items);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot read items.csv: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Item> findById(String id) {

        return findAll().stream()
                .filter(item ->
                        item.itemId().equalsIgnoreCase(id))
                .findFirst();
    }
}
