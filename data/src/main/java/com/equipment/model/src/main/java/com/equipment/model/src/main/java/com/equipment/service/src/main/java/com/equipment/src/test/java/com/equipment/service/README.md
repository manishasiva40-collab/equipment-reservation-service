
# Equipment Reservation Service

A Java 17 command-line application for reserving shared equipment.

## Features
- Equipment listing
- Equipment reservation
- Availability validation
- Overbooking prevention
- Reservation cancellation
- CSV persistence
- Automated JUnit tests

## Requirements
- Java 17+
- Maven 3.8+

## Build
mvn clean test

## Package
mvn package

## Run
java -cp target/classes com.equipment.Main list

## Reserve
java -cp target/classes com.equipment.Main reserve CAM-001 Alex 2026-12-10 2026-12-12 2

## View reservations
java -cp target/classes com.equipment.Main reservations

## Cancel
java -cp target/classes com.equipment.Main cancel YOUR_RESERVATION_ID

## Business rules
1. Start date is inclusive.
2. End date is exclusive.
3. End date must be after start date.
4. Quantity must be positive.
5. Unknown items are rejected.
6. Active overlapping reservations cannot exceed total inventory.
7. Cancelled reservations do not count toward availability.

## Reset data
Replace data/reservations.csv with its header row:

reservationId,itemId,customer,startDate,endDate,quantity,status

## Architecture
Main -> ReservationService -> Repository Interfaces -> CSV Repositories.

## Limitations
CSV storage is designed for a single-user learning project.
Synchronized methods protect one application process only.
A production system should use a transactional database.
