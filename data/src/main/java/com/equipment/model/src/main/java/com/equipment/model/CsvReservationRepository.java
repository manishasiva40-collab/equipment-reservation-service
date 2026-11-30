
package com.equipment.repository;

import com.equipment.model.Reservation;

import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class CsvReservationRepository
        implements ReservationRepository {

    private final Path file;

    public CsvReservationRepository(Path file) {

        this.file = file;

        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }

            if (!Files.exists(file)) {
                Files.writeString(file,
                        "reservationId,itemId,customer,startDate,endDate,quantity,status\n");
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot initialize reservation file", e);
        }
    }

    @Override
    public synchronized List<Reservation> findAll() {

        try {
            List<String> lines = Files.readAllLines(file);
            List<Reservation> result = new ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                if (lines.get(i).isBlank()) {
                    continue;
                }

                String[] p = lines.get(i).split(",", -1);

                if (p.length != 7) {
                    throw new IllegalStateException(
                            "Invalid reservation CSV row " + (i + 1));
                }

                result.add(new Reservation(
                        p[0],
                        p[1],
                        p[2],
                        LocalDate.parse(p[3]),
                        LocalDate.parse(p[4]),
                        Integer.parseInt(p[5]),
                        Reservation.Status.valueOf(p[6])));
            }

            return List.copyOf(result);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot read reservations: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Reservation> findById(String id) {

        return findAll().stream()
                .filter(r ->
                        r.reservationId().equalsIgnoreCase(id))
                .findFirst();
    }

    @Override
    public synchronized void save(Reservation reservation) {

        List<Reservation> all =
                new ArrayList<>(findAll());

        int index = -1;

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).reservationId()
                    .equals(reservation.reservationId())) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            all.add(reservation);
        } else {
            all.set(index, reservation);
        }

        StringBuilder csv = new StringBuilder(
                "reservationId,itemId,customer,startDate,endDate,quantity,status\n");

        for (Reservation r : all) {

            if (r.customer().contains(",")) {
                throw new IllegalArgumentException(
                        "Customer name cannot contain comma");
            }

            csv.append(r.reservationId()).append(',')
                    .append(r.itemId()).append(',')
                    .append(r.customer()).append(',')
                    .append(r.startDate()).append(',')
                    .append(r.endDate()).append(',')
                    .append(r.quantity()).append(',')
                    .append(r.status()).append('\n');
        }

        try {
            Files.writeString(file, csv.toString());

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot save reservation: " + e.getMessage(), e);
        }
    }
}
