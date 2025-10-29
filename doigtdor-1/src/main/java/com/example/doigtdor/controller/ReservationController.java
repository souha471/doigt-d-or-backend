package com.example.doigtdor.controller;

import com.example.doigtdor.entity.Reservation;
import com.example.doigtdor.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "http://localhost:4200")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationService.getAllReservations();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Long id) {
        Optional<Reservation> reservation = reservationService.getReservationById(id);
        return reservation.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody Reservation reservation) {
        // Vérifier si l'email a déjà une réservation pour cette date
        if (reservationService.hasReservationForDate(reservation.getEmail(), reservation.getDate())) {
            return ResponseEntity.badRequest().body("Vous avez déjà une réservation pour cette date");
        }
        
        Reservation savedReservation = reservationService.saveReservation(reservation);
        return ResponseEntity.ok(savedReservation);
    }
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateReservationStatus(@PathVariable("id") Long id, @RequestBody String status) {
        Optional<Reservation> optionalReservation = reservationService.getReservationById(id);
        if (optionalReservation.isPresent()) {
            Reservation reservation = optionalReservation.get();
            reservation.setStatus(status);
            reservationService.saveReservation(reservation); // Enregistrer les modifications
            return ResponseEntity.ok(reservation);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    
    @GetMapping("/date/{date}")
    public List<Reservation> getReservationsByDate(@PathVariable String date) {
        LocalDate localDate = LocalDate.parse(date);
        return reservationService.getReservationsByDate(localDate);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable("id") Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.ok().build();
    }
    
}