package tn.esprit.autoloc.autolocapi.service;

import java.util.List;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.web.dto.ClientReservationCountDTO;

public interface IClientService {
  Client saveClient(Client client);
  Client updateClient(Long id, Client client);
  Client getClientById(Long id);
  List<Client> getAllClients();
  void deleteClient(Long id);
  List<ClientReservationCountDTO> getTopClientsParReservations(int limit);
}
