
# Architecture

Main (CLI)
    |
    v
ReservationService
    |
    +---- ItemRepository
    |
    +---- ReservationRepository
             |
             v
       CSV Repositories
             |
             v
          Data Files

## Responsibilities

Main:
Handles command-line input and output.

ReservationService:
Handles reservation and cancellation rules.

Models:
Represent and validate domain data.

Repositories:
Separate business logic from storage.

CSV repositories:
Read and write equipment and reservation data.

## Overlap rule

Two reservations overlap when:

existingStart < requestedEnd
AND
requestedStart < existingEnd

Date intervals are half-open: [start, end).
git add .
git commit -m "Complete equipment reservation service"
git push origin main
