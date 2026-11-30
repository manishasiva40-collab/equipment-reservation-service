
package com.equipment.service;

import com.equipment.model.*;
import com.equipment.repository.*;

import java.time.LocalDate;
import java.util.*;

public class ReservationService {

    private final ItemRepository items;
    private final ReservationRepository reservations;

    public ReservationService(
            ItemRepository items,
            ReservationRepository reservations) {

        this.items = Objects.requireNonNull(items);
        this.reservations = Objects.requireNonNull(reservations);
    }

    public List<Item> listItems() {
        return items.findAll();
    }

    public List<Reservation> listReservations() {
        return reservations.findAll();
    }

    public synchronized Reservation reserve(
            String itemId,
            String customer,
            LocalDate start,
            LocalDate end,
            int quantity) {

        Item item = items.findById(itemId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown item: " + itemId));

        Reservation requested = Reservation.create(
                item.itemId(),
                customer,
                start,
                end,
                quantity);

        if (quantity > item.totalQuantity()) {
            throw new IllegalArgumentException(
                    "Requested quantity exceeds total capacity");
        }

        int used = reservations.findAll().stream()

                .filter(r ->
                        r.status() == Reservation.Status.ACTIVE)

                .filter(r ->
                        r.itemId().equalsIgnoreCase(itemId))

                .filter(r ->
                        r.overlaps(start, end))

                .mapToInt(Reservation::quantity)
                .sum();

        if (used + quantity > item.totalQuantity()) {

            throw new IllegalStateException(
                    "Rejected: insufficient availability for these dates");
        }

        reservations.save(requested);

        return requested;
    }

    public synchronized Reservation cancel(String id) {

        Reservation reservation =
                reservations.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown reservation: " + id));

        Reservation cancelled = reservation.cancel();

        reservations.save(cancelled);

        return cancelled;
    }
}
