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
public class GenererRapportStocksUseCaseImpl implements GenererRapportStocksUseCase {

    private final RapportRepository rapportRepository;

    @Override
    public Rapport execute() {
        Map<String, Object> donnees = new HashMap<>();
        donnees.put("lignes", List.of());
        donnees.put("total_produits", 0);
        donnees.put("valeur_stock", 0);

        Rapport rapport = Rapport.builder()
                .id(UUID.randomUUID())
                .typeRapport(TypeRapport.STOCKS)
                .titre("Rapport des Stocks")
                .dateGeneration(LocalDateTime.now())
                .donnees(donnees)
                .build();

        return rapportRepository.save(rapport);
    }
}
