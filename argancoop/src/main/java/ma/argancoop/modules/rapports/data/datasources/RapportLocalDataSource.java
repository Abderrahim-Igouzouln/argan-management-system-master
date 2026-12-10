package ma.argancoop.modules.rapports.data.datasources;

import ma.argancoop.modules.rapports.domain.entities.Rapport;
import ma.argancoop.modules.rapports.domain.entities.TypeRapport;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RapportLocalDataSource {

    private final Map<UUID, Rapport> store = new ConcurrentHashMap<>();

    public Rapport save(Rapport rapport) {
        UUID id = rapport.getId() != null ? rapport.getId() : UUID.randomUUID();
        Rapport saved = Rapport.builder()
                .id(id)
                .typeRapport(rapport.getTypeRapport())
                .titre(rapport.getTitre())
                .dateGeneration(LocalDateTime.now())
                .donnees(rapport.getDonnees())
                .build();
        store.put(id, saved);
        return saved;
    }

    public List<Rapport> findAll() {
        return List.copyOf(store.values());
    }

    public Optional<Rapport> findByType(TypeRapport type) {
        return store.values().stream()
                .filter(r -> r.getTypeRapport() == type)
                .findFirst();
    }
}
