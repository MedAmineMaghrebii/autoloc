package tn.esprit.autoloc.autolocapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.domain.Maintenance;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IClientRepository;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;
import tn.esprit.autoloc.autolocapi.repository.IEquipementRepository;
import tn.esprit.autoloc.autolocapi.repository.IMaintenanceRepository;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import tn.esprit.autoloc.autolocapi.web.mapper.ContratMapper;
import tn.esprit.autoloc.autolocapi.web.mapper.ReservationMapper;

@ExtendWith(MockitoExtension.class)
class AssignmentServicesTest {

  @Mock private IReservationRepository reservationRepository;
  @Mock private IClientRepository clientRepository;
  @Mock private IVehiculeRepository vehiculeRepository;
  @Mock private IContratRepository contratRepository;
  @Mock private IEquipementRepository equipementRepository;
  @Mock private IMaintenanceRepository maintenanceRepository;
  @Mock private ReservationMapper reservationMapper;
  @Mock private ContratMapper contratMapper;

  @InjectMocks private ReservationServiceImpl reservationService;
  @InjectMocks private VehiculeServiceImpl vehiculeService;
  @InjectMocks private ContratServiceImpl contratService;

  @Test
  void affecterReservationAClient_assignsClientAndReturnsDto() {
    Reservation reservation = new Reservation();
    reservation.setIdReservation(10L);
    reservation.setDateDebut(LocalDate.of(2026, 6, 1));
    reservation.setDateFin(LocalDate.of(2026, 6, 5));
    reservation.setStatut(StatutReservation.EN_ATTENTE);

    Client client = new Client();
    client.setIdClient(7L);
    client.setNom("Ben Ali");
    client.setPrenom("Mohamed");

    when(reservationRepository.findById(10L)).thenReturn(Optional.of(reservation));
    when(clientRepository.findByNomAndPrenom("Ben Ali", "Mohamed")).thenReturn(Optional.of(client));
    when(reservationRepository.save(reservation)).thenReturn(reservation);

    ReservationResponseDTO result = reservationService.affecterReservationAClient(10L, " Ben Ali ", " Mohamed ");

    assertEquals(10L, result.idReservation());
    assertEquals(7L, result.clientId());
    assertEquals(client, reservation.getClient());
  }

  @Test
  void affecterReservationAClient_rejectsBlankName() {
    assertThrows(IllegalArgumentException.class,
      () -> reservationService.affecterReservationAClient(10L, " ", "Mohamed"));
    verify(reservationRepository, never()).save(any());
  }

  @Test
  void affecterVehiculeAEquipement_addsEquipmentWithoutDuplicates() {
    Agence agence = new Agence();
    agence.setIdAgence(1L);

    Equipement equipement = new Equipement();
    equipement.setIdEquipement(2L);
    equipement.setLibelle("GPS");

    Vehicule vehicule = new Vehicule();
    vehicule.setIdVehicule(5L);
    vehicule.setImmatriculation("TU-1234");
    vehicule.setMarque("Peugeot");
    vehicule.setModele("208");
    vehicule.setCategorie(CategorieVehicule.CITADINE);
    vehicule.setTarifJournalier(new BigDecimal("85.50"));
    vehicule.setStatut(StatutVehicule.DISPONIBLE);
    vehicule.setAgence(agence);
    vehicule.setEquipements(new ArrayList<>());

    when(vehiculeRepository.findById(5L)).thenReturn(Optional.of(vehicule));
    when(equipementRepository.findById(2L)).thenReturn(Optional.of(equipement));
    when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

    VehiculeDTO first = vehiculeService.affecterVehiculeAEquipement(5L, 2L);
    VehiculeDTO second = vehiculeService.affecterVehiculeAEquipement(5L, 2L);

    assertEquals(List.of(2L), first.equipementIds());
    assertEquals(List.of(2L), second.equipementIds());
    assertEquals(1, vehicule.getEquipements().size());
  }

  @Test
  void affecterMaintenanceAvehicule_createsMaintenanceAndMarksVehiculeInMaintenance() {
    Vehicule vehicule = new Vehicule();
    vehicule.setIdVehicule(5L);
    vehicule.setImmatriculation("TU-1234");
    vehicule.setMarque("Peugeot");
    vehicule.setModele("208");
    vehicule.setCategorie(CategorieVehicule.CITADINE);
    vehicule.setTarifJournalier(new BigDecimal("85.50"));
    vehicule.setStatut(StatutVehicule.DISPONIBLE);
    vehicule.setMaintenances(new ArrayList<>());

    when(vehiculeRepository.findByImmatriculation("TU-1234")).thenReturn(Optional.of(vehicule));
    when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(inv -> inv.getArgument(0));
    when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

    VehiculeDTO result = vehiculeService.affecterMaintenanceAvehicule("Vidange", " TU-1234 ");

    assertEquals(StatutVehicule.MAINTENANCE, result.statut());
    assertEquals(1, vehicule.getMaintenances().size());
    assertEquals("Vidange", vehicule.getMaintenances().get(0).getDescription());
  }

  @Test
  void affecterContratAReservation_createsReservationAndLinkedContrat() {
    LocalDate dateSignature = LocalDate.of(2026, 6, 1);
    LocalDate dateDebut = LocalDate.of(2026, 6, 2);
    LocalDate dateFin = LocalDate.of(2026, 6, 6);

    when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
      Reservation r = inv.getArgument(0);
      r.setIdReservation(11L);
      return r;
    });
    when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> {
      Contrat c = inv.getArgument(0);
      c.setIdContrat(21L);
      return c;
    });
    when(contratMapper.toDto(any(Contrat.class))).thenAnswer(inv -> {
      Contrat c = inv.getArgument(0);
      return new ContratDTO(
        c.getIdContrat(), c.getDateSignature(), c.getMontantTotal(), c.isValide(),
        c.getReservation().getIdReservation(), List.of()
      );
    });

    ContratDTO result = contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);

    assertEquals(21L, result.idContrat());
    assertEquals(11L, result.reservationId());
    assertEquals(dateSignature, result.dateSignature());
    assertEquals(BigDecimal.ZERO, result.montantTotal());
    assertFalse(result.valide());
  }

  @Test
  void creerReservationEtContratAssocie_validatesDateSignatureBeforeSavingReservation() {
    ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
    request.setDateDebut(LocalDate.of(2026, 6, 1));
    request.setDateFin(LocalDate.of(2026, 6, 5));

    assertThrows(IllegalArgumentException.class,
      () -> reservationService.creerReservationEtContratAssocie(request));
    verify(reservationRepository, never()).save(any());
    verify(contratRepository, never()).save(any());
  }

  @Test
  void creerReservationEtContratAssocie_loadsManagedVehiculeAndClientAndSavesBoth() {
    Vehicule vehicule = new Vehicule();
    vehicule.setIdVehicule(3L);
    Client client = new Client();
    client.setIdClient(4L);

    ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
    request.setDateDebut(LocalDate.of(2026, 6, 1));
    request.setDateFin(LocalDate.of(2026, 6, 5));
    request.setVehiculeId(3L);
    request.setClientId(4L);
    request.setDateSignature(LocalDate.of(2026, 5, 30));
    request.setMontantTotal(new BigDecimal("350.00"));
    request.setValide(true);

    when(vehiculeRepository.findById(3L)).thenReturn(Optional.of(vehicule));
    when(clientRepository.findById(4L)).thenReturn(Optional.of(client));
    when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
      Reservation r = inv.getArgument(0);
      r.setIdReservation(15L);
      return r;
    });
    when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));

    ReservationResponseDTO result = reservationService.creerReservationEtContratAssocie(request);

    assertEquals(15L, result.idReservation());
    assertEquals(3L, result.vehiculeId());
    assertEquals(4L, result.clientId());
    assertEquals(StatutReservation.EN_ATTENTE, result.statut());
    verify(contratRepository).save(any(Contrat.class));
  }

  @Test
  void creerReservationEtContratAssocie_throwsNotFoundWhenVehiculeMissing() {
    ReservationWithContratRequestDTO request = new ReservationWithContratRequestDTO();
    request.setDateDebut(LocalDate.of(2026, 6, 1));
    request.setDateFin(LocalDate.of(2026, 6, 5));
    request.setVehiculeId(99L);
    request.setDateSignature(LocalDate.of(2026, 5, 30));

    when(vehiculeRepository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class,
      () -> reservationService.creerReservationEtContratAssocie(request));
    verify(reservationRepository, never()).save(any());
    verify(contratRepository, never()).save(any());
  }
}
