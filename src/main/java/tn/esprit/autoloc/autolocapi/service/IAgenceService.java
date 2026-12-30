package tn.esprit.autoloc.autolocapi.service;

import java.math.BigDecimal;
import java.util.List;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceChiffreAffairesDTO;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceDto;

public interface IAgenceService {
  Agence saveAgence(Agence agence);
  Agence updateAgence(Long id, Agence agence);
  Agence getAgenceById(Long id);
  List<Agence> getAllAgences();
  void deleteAgence(Long id);
  List<AgenceDto> getAgencesAvecContratSuperieur(BigDecimal montantMin);
  List<AgenceChiffreAffairesDTO> getChiffreAffairesParAgence();
}
