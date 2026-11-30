
package com.equipment;

import com.equipment.model.*;
import com.equipment.repository.*;
import com.equipment.service.ReservationService;

import java.nio.file.Path;
import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        ReservationService service =
                new ReservationService(
                        new CsvItemRepository(
                                Path.of("data/items.csv")),
                        new CsvReservationRepository(
                                Path.of("data/reservations.csv")));

        if (args.length == 0 || args[0].equals("help")) {
            help();
            return;
        }

        try {

            switch (args[0]) {

                case "list" ->
                        service.listItems().forEach(item ->
                                System.out.println(
                                        item.itemId() + " | "
                                        + item.name() + " | quantity="
                                        + item.totalQuantity()));

                case "reservations" ->
                        service.listReservations().forEach(r ->
                                System.out.println(
                                        r.reservationId() + " | "
                                        + r.itemId() + " | "
                                        + r.customer() + " | "
                                        + r.startDate() + " to "
                                        + r.endDate() + " | qty="
                                        + r.quantity() + " | "
                                        + r.status()));

                case "reserve" -> {

                    if (args.length != 6) {
                        throw new IllegalArgumentException(
                                "Usage: reserve <itemId> <customer> <start> <end> <quantity>");
                    }

                    Reservation r = service.reserve(
                            args[1],
                            args[2],
                            LocalDate.parse(args[3]),
                            LocalDate.parse(args[4]),
                            Integer.parseInt(args[5]));

                    System.out.println(
                            "CONFIRMED. Reservation ID: "
                                    + r.reservationId());
                }

                case "cancel" -> {

                    if (args.length != 2) {
                        throw new IllegalArgumentException(
                                "Usage: cancel <reservationId>");
                    }

                    System.out.println(
                            "CANCELLED: "
                                    + service.cancel(args[1])
                                            .reservationId());
                }

                default -> help();
            }

        } catch (RuntimeException e) {

            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void help() {

        System.out.println("""
                Equipment Reservation Service

                Commands:

                list

                reservations

                reserve CAM-001 Alex 2026-12-10 2026-12-12 2

                cancel <reservationId>

                Dates use YYYY-MM-DD.
                End date is exclusive.
                """);
    }
}
