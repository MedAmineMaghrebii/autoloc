package tn.esprit.autoloc.autolocapi.service;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceChiffreAffairesDTO;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceDto;
import tn.esprit.autoloc.autolocapi.web.mapper.AgenceMapper;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

  private final IAgenceRepository agenceRepository;
  private final AgenceMapper agenceMapper;

  @Override
  @Transactional(readOnly = true)
  public List<AgenceDto> getAgencesAvecContratSuperieur(BigDecimal montantMin) {
    if (montantMin == null || montantMin.signum() < 0) {
      throw new IllegalArgumentException("Le montant minimum ne peut pas être négatif.");
    }
    return agenceRepository
      .findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(montantMin)
      .stream()
      .map(agenceMapper::toDto)
      .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<AgenceChiffreAffairesDTO> getChiffreAffairesParAgence() {
    return agenceRepository.calculerChiffreAffairesParAgence();
  }

  @Override
  public Agence saveAgence(Agence agence) {
    validate(agence);
    return agenceRepository.save(agence);
  }

  @Override
  public Agence updateAgence(Long id, Agence agence) {
    Agence existing = getAgenceById(id);
    validate(agence);
    existing.setNom(agence.getNom());
    existing.setVille(agence.getVille());
    existing.setAdresse(agence.getAdresse());
    existing.setTelephone(agence.getTelephone());
    return agenceRepository.save(existing);
  }

  private void validate(Agence agence) {
    if (agence.getNom() == null || agence.getNom().isBlank()
      || agence.getVille() == null || agence.getVille().isBlank()
      || agence.getAdresse() == null || agence.getAdresse().isBlank()
      || agence.getTelephone() == null || agence.getTelephone().isBlank()) {
      throw new IllegalArgumentException("Le nom, la ville, l'adresse et le téléphone sont obligatoires.");
    }
  }

  @Override
  public Agence getAgenceById(Long id) {
    return agenceRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
  }

  @Override
  public List<Agence> getAllAgences() {
    return agenceRepository.findAll();
  }

  @Override
  public void deleteAgence(Long id) {
    if (!agenceRepository.existsById(id)) {
      throw new ResourceNotFoundException("Agence", id);
    }
    agenceRepository.deleteById(id);
  }
}
