
package com.equipment.repository;

import com.equipment.model.Reservation;
import java.util.*;

public interface ReservationRepository {

    List<Reservation> findAll();

    Optional<Reservation> findById(String id);

    void save(Reservation reservation);
}
