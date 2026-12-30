package tn.esprit.autoloc.autolocapi.service;

import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;

public interface IVehiculeService {
  Vehicule saveVehicule(Vehicule vehicule);
  Vehicule updateVehicule(Long id, Vehicule vehicule);
  Vehicule getVehiculeById(Long id);
  List<Vehicule> getAllVehicules();
  void deleteVehicule(Long id);
  List<VehiculeDTO> getVehiculesDisponibles(
    String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin
  );
  VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
  VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}
