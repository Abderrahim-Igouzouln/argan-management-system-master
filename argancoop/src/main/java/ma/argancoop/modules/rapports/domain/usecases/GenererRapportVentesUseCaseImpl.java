package ma.argancoop.modules.rapports.domain.usecases;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.rapports.domain.entities.Rapport;
import ma.argancoop.modules.rapports.domain.entities.TypeRapport;
import ma.argancoop.modules.rapports.domain.repositories.RapportRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GenererRapportVentesUseCaseImpl implements GenererRapportVentesUseCase {

    private final RapportRepository rapportRepository;

    @Override
    public Rapport execute() {
        Map<String, Object> donnees = new HashMap<>();
        donnees.put("lignes", List.of());
        donnees.put("total_ventes", 0);
        donnees.put("nombre_commandes", 0);

        Rapport rapport = Rapport.builder()
                .id(UUID.randomUUID())
                .typeRapport(TypeRapport.VENTES)
                .titre("Rapport des Ventes")
                .dateGeneration(LocalDateTime.now())
                .donnees(donnees)
                .build();

        return rapportRepository.save(rapport);
    }
}
