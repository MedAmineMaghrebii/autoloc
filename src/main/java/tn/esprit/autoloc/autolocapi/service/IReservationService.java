package tn.esprit.autoloc.autolocapi.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationDto;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationWithContratRequestDTO;

public interface IReservationService {
  Reservation saveReservation(Reservation reservation);
  Reservation updateReservation(Long id, Reservation reservation);
  Reservation getReservationById(Long id);
  List<Reservation> getAllReservations();
  void deleteReservation(Long id);
  List<ReservationDto> getReservationsDuClientPourVehicule(
    Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin
  );
  ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);
  ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
