package tn.esprit.autoloc.autolocapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Scheduled;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;

@ExtendWith(MockitoExtension.class)
class SchedulerServicesTest {

  private static final ZoneId SCHEDULER_ZONE = ZoneId.of("Europe/Paris");

  @Mock private IContratRepository contratRepository;
  @Mock private IReservationRepository reservationRepository;
  @Mock private IVehiculeRepository vehiculeRepository;

  @InjectMocks private ContratSchedulerService contratSchedulerService;
  @InjectMocks private VehiculeSchedulerService vehiculeSchedulerService;

  @Test
  void cronAnnotationsMatchSchedule() throws NoSuchMethodException {
    Method contratMethod = ContratSchedulerService.class.getMethod("identifierContratsArrivantAEcheance");
    Scheduled contratScheduled = contratMethod.getAnnotation(Scheduled.class);
    assertNotNull(contratScheduled);
    assertEquals("0 0 7 * * *", contratScheduled.cron());
    assertEquals("Europe/Paris", contratScheduled.zone());

    Method vehiculeMethod = VehiculeSchedulerService.class.getMethod("terminerLocationsEtLibererVehicules");
    Scheduled vehiculeScheduled = vehiculeMethod.getAnnotation(Scheduled.class);
    assertNotNull(vehiculeScheduled);
    assertEquals("0 0 1 * * *", vehiculeScheduled.cron());
    assertEquals("Europe/Paris", vehiculeScheduled.zone());
  }

  @Test
  void identifierContratsArrivantAEcheance_checks48HourWindow() {
    LocalDate today = LocalDate.now(SCHEDULER_ZONE);
    Reservation reservation = new Reservation();
    reservation.setDateFin(today.plusDays(2));

    Contrat contrat = new Contrat();
    contrat.setIdContrat(1L);
    contrat.setValide(true);
    contrat.setReservation(reservation);

    when(contratRepository.findByReservation_DateFinBetween(today, today.plusDays(2)))
      .thenReturn(List.of(contrat));

    contratSchedulerService.identifierContratsArrivantAEcheance();

    verify(contratRepository).findByReservation_DateFinBetween(today, today.plusDays(2));
  }

  @Test
  void terminerLocationsEtLibererVehicules_closesReservationsAndFreesLoueVehiclesOnly() {
    LocalDate today = LocalDate.now(SCHEDULER_ZONE);

    Vehicule loue = new Vehicule();
    loue.setIdVehicule(1L);
    loue.setStatut(StatutVehicule.LOUE);

    Vehicule enMaintenance = new Vehicule();
    enMaintenance.setIdVehicule(2L);
    enMaintenance.setStatut(StatutVehicule.MAINTENANCE);

    Vehicule loueAvecAutreReservation = new Vehicule();
    loueAvecAutreReservation.setIdVehicule(3L);
    loueAvecAutreReservation.setStatut(StatutVehicule.LOUE);

    Reservation r1 = new Reservation();
    r1.setIdReservation(10L);
    r1.setStatut(StatutReservation.CONFIRMEE);
    r1.setDateFin(today.minusDays(1));
    r1.setVehicule(loue);

    Reservation r2 = new Reservation();
    r2.setIdReservation(11L);
    r2.setStatut(StatutReservation.CONFIRMEE);
    r2.setDateFin(today.minusDays(1));
    r2.setVehicule(enMaintenance);

    Reservation r3 = new Reservation();
    r3.setIdReservation(12L);
    r3.setStatut(StatutReservation.CONFIRMEE);
    r3.setDateFin(today.minusDays(1));
    r3.setVehicule(loueAvecAutreReservation);

    when(reservationRepository.findByStatutAndDateFinLessThan(StatutReservation.CONFIRMEE, today))
      .thenReturn(List.of(r1, r2, r3));
    when(reservationRepository.existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
      eq(1L), eq(StatutReservation.CONFIRMEE), eq(today), eq(today))).thenReturn(false);
    when(reservationRepository.existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
      eq(2L), eq(StatutReservation.CONFIRMEE), eq(today), eq(today))).thenReturn(false);
    when(reservationRepository.existsByVehicule_IdVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
      eq(3L), eq(StatutReservation.CONFIRMEE), eq(today), eq(today))).thenReturn(true);

    vehiculeSchedulerService.terminerLocationsEtLibererVehicules();

    assertEquals(StatutReservation.TERMINEE, r1.getStatut());
    assertEquals(StatutReservation.TERMINEE, r2.getStatut());
    assertEquals(StatutReservation.TERMINEE, r3.getStatut());
    assertEquals(StatutVehicule.DISPONIBLE, loue.getStatut());
    assertEquals(StatutVehicule.MAINTENANCE, enMaintenance.getStatut());
    assertEquals(StatutVehicule.LOUE, loueAvecAutreReservation.getStatut());

    verify(reservationRepository).saveAll(List.of(r1, r2, r3));
    verify(vehiculeRepository).save(loue);
    verify(vehiculeRepository, never()).save(enMaintenance);
    verify(vehiculeRepository, never()).save(loueAvecAutreReservation);
  }
}
