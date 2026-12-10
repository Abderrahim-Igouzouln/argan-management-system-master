package ma.argancoop.modules.commandes;

import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.StatutCommande;
import ma.argancoop.modules.commandes.domain.repositories.CommandeRepository;
import ma.argancoop.modules.commandes.domain.usecases.CreateCommandeUseCase;
import ma.argancoop.modules.commandes.domain.usecases.CreateCommandeUseCaseImpl;
import ma.argancoop.shared.events.AppEventBus;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateCommandeUseCaseTest {

    private CommandeRepository commandeRepository;
    private AppEventBus eventBus;
    private CreateCommandeUseCaseImpl useCase;
    private Commande lastSaved;

    @BeforeEach
    void setUp() {
        lastSaved = null;
        commandeRepository = new CommandeRepository() {
            int counter = 0;
            @Override public String generateNextNumero() {
                return String.format("CMD-TEST-%04d", ++counter);
            }
            @Override public Commande save(Commande cmd) { lastSaved = cmd; return cmd; }
            @Override public Optional<Commande> findById(UUID id) { return Optional.empty(); }
            @Override public Optional<Commande> findByNumero(String numero) { return Optional.empty(); }
            @Override public List<Commande> findAll() { return List.of(); }
            @Override public List<Commande> findByStatut(StatutCommande s) { return List.of(); }
            @Override public List<Commande> findByClientId(UUID id) { return List.of(); }
            @Override public List<Commande> findByDateBetween(LocalDateTime d, LocalDateTime f) { return List.of(); }
            @Override public void delete(Commande cmd) {}
            @Override public long count() { return 0; }
            @Override public long countByStatut(StatutCommande s) { return 0; }
        };
        eventBus = new AppEventBus();
        useCase = new CreateCommandeUseCaseImpl(commandeRepository, eventBus);
    }

    @Test
    void execute_shouldCreateCommandeWithGeneratedNumero() {
        var ligne = new CreateCommandeUseCase.LigneInput(UUID.randomUUID(), "Huile d'Argan", 2, BigDecimal.valueOf(25.00));
        var input = new CreateCommandeUseCase.Input(UUID.randomUUID(), List.of(ligne), BigDecimal.TEN, BigDecimal.valueOf(5.00), "Urgent", UUID.randomUUID());
        var result = useCase.execute(input);
        assertNotNull(result.getNumero());
        assertTrue(result.getNumero().startsWith("CMD-TEST-"));
        assertEquals(StatutCommande.EN_ATTENTE, result.getStatut());
        assertNotNull(result.getId());
        assertNotNull(result.getDateCommande());
    }

    @Test
    void execute_shouldSaveCommandeAndPublishEvent() {
        var ligne = new CreateCommandeUseCase.LigneInput(UUID.randomUUID(), "Savon", 3, BigDecimal.valueOf(8.00));
        var input = new CreateCommandeUseCase.Input(UUID.randomUUID(), List.of(ligne), BigDecimal.ZERO, null, null, UUID.randomUUID());
        var result = useCase.execute(input);
        assertNotNull(result);
        assertNotNull(lastSaved);
    }

    @Test
    void execute_withNullRemiseAndFrais_shouldDefaultToZero() {
        var ligne = new CreateCommandeUseCase.LigneInput(UUID.randomUUID(), "Test", 1, BigDecimal.valueOf(10.00));
        var input = new CreateCommandeUseCase.Input(UUID.randomUUID(), List.of(ligne), null, null, null, UUID.randomUUID());
        var result = useCase.execute(input);
        assertEquals(BigDecimal.ZERO, result.getRemise());
        assertEquals(BigDecimal.ZERO, result.getFraisLivraison());
    }

    @Test
    void execute_shouldComputeGrandTotalOfSavedCommande() {
        var ligne1 = new CreateCommandeUseCase.LigneInput(UUID.randomUUID(), "A", 2, BigDecimal.valueOf(10.00));
        var ligne2 = new CreateCommandeUseCase.LigneInput(UUID.randomUUID(), "B", 3, BigDecimal.valueOf(5.00));
        var input = new CreateCommandeUseCase.Input(UUID.randomUUID(), List.of(ligne1, ligne2), BigDecimal.ZERO, BigDecimal.ZERO, null, UUID.randomUUID());
        var result = useCase.execute(input);
        assertEquals(BigDecimal.valueOf(35.00).setScale(2), result.getSousTotal());
        assertEquals(BigDecimal.valueOf(35.00).setScale(2), result.getTotalHT());
    }
}
