package tn.esprit.autoloc.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.service.IReservationService;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationDto;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.autolocapi.web.mapper.ReservationMapper;

@RestController @RequestMapping("/reservations") @RequiredArgsConstructor
@Tag(name = "Réservations", description = "Gestion des réservations")
public class ReservationController {
  private final IReservationService reservationService;
  private final ReservationMapper reservationMapper;

  @GetMapping("/recherche/client-vehicule")
  @Operation(summary = "Rechercher les réservations d'un client pour un véhicule par date de fin")
  public List<ReservationDto> reservationsDuClientPourVehicule(
    @RequestParam Long clientId,
    @RequestParam Long vehiculeId,
    @RequestParam LocalDate dateDebut,
    @RequestParam LocalDate dateFin
  ) {
    return reservationService.getReservationsDuClientPourVehicule(clientId, vehiculeId, dateDebut, dateFin);
  }

  @GetMapping @Operation(summary = "Lister les réservations") @ApiResponse(responseCode = "200", description = "Liste des réservations")
  public List<ReservationDto> findAll() { return reservationService.getAllReservations().stream().map(reservationMapper::toDto).toList(); }
  @GetMapping("/{id}") @Operation(summary = "Consulter une réservation") @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation trouvée"), @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
  public ReservationDto findById(@PathVariable Long id) { return reservationMapper.toDto(reservationService.getReservationById(id)); }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Créer une réservation") @ApiResponses({@ApiResponse(responseCode = "201", description = "Réservation créée"), @ApiResponse(responseCode = "400", description = "Données invalides")})
  public ReservationDto create(@Valid @RequestBody ReservationDto dto) { return reservationMapper.toDto(reservationService.saveReservation(reservationMapper.toEntity(dto))); }
  @PutMapping("/{id}") @Operation(summary = "Modifier une réservation") @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation modifiée"), @ApiResponse(responseCode = "404", description = "Réservation introuvable"), @ApiResponse(responseCode = "400", description = "Données invalides")})
  public ReservationDto update(@PathVariable Long id, @Valid @RequestBody ReservationDto dto) { return reservationMapper.toDto(reservationService.updateReservation(id, reservationMapper.toEntity(dto))); }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Supprimer une réservation") @ApiResponses({@ApiResponse(responseCode = "204", description = "Réservation supprimée"), @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
  public void delete(@PathVariable Long id) { reservationService.deleteReservation(id); }
  @PutMapping("/{id}/client")
  @Operation(summary = "Affecter une réservation à un client par nom et prénom")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation affectée au client"), @ApiResponse(responseCode = "400", description = "Données invalides"), @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable")})
  public ReservationResponseDTO affecterAClient(
    @PathVariable Long id,
    @RequestParam String nom,
    @RequestParam String prenom
  ) {
    return reservationService.affecterReservationAClient(id, nom, prenom);
  }
  @PostMapping("/with-contract")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Créer une réservation et son contrat associé")
  @ApiResponses({@ApiResponse(responseCode = "201", description = "Réservation et contrat créés"), @ApiResponse(responseCode = "400", description = "Données invalides"), @ApiResponse(responseCode = "404", description = "Véhicule ou client introuvable")})
  public ReservationResponseDTO creerAvecContrat(@Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
    return reservationService.creerReservationEtContratAssocie(requestDTO);
  }
}