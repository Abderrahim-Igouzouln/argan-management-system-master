package ma.argancoop.core.cache;

import jakarta.annotation.PostConstruct;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import ma.argancoop.modules.clients.data.entities.ClientJpaEntity;
import ma.argancoop.modules.clients.data.repositories.ClientJpaRepository;
import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class ReferenceDataCache {

    private final ProduitJpaRepository produitRepo;
    private final ClientJpaRepository clientRepo;

    @Getter
    private ObservableList<ProduitJpaEntity> produits;
    @Getter
    private ObservableList<ClientJpaEntity> clients;

    private LocalDateTime lastRefresh;
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    public ReferenceDataCache(ProduitJpaRepository produitRepo, ClientJpaRepository clientRepo) {
        this.produitRepo = produitRepo;
        this.clientRepo = clientRepo;
    }

    @PostConstruct
    public void init() {
        refresh();
    }

    public void invalidate() {
        lastRefresh = null;
    }

    private boolean isExpired() {
        return lastRefresh == null
                || Duration.between(lastRefresh, LocalDateTime.now()).compareTo(CACHE_TTL) > 0;
    }

    private void refresh() {
        produits = FXCollections.observableArrayList(produitRepo.findAll());
        clients = FXCollections.observableArrayList(clientRepo.findAll());
        lastRefresh = LocalDateTime.now();
    }
}
