package ma.argancoop.modules.dashboard.data.datasources;

import lombok.RequiredArgsConstructor;
import ma.argancoop.modules.clients.data.repositories.ClientJpaRepository;
import ma.argancoop.modules.commandes.data.repositories.CommandeJpaRepository;
import ma.argancoop.modules.employes.data.repositories.EmployeJpaRepository;
import ma.argancoop.modules.produits.data.repositories.ProduitJpaRepository;
import ma.argancoop.modules.dashboard.data.models.StatsDTO;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Repository
@RequiredArgsConstructor
public class DashboardLocalDataSource {
    private final ProduitJpaRepository produitRepo;
    private final CommandeJpaRepository commandeRepo;
    private final ClientJpaRepository clientRepo;
    private final EmployeJpaRepository employeRepo;

    public StatsDTO fetchStats() {
        long produits = produitRepo.count();
        long commandes = commandeRepo.count();
        long clients = clientRepo.count();
        long employes = employeRepo.count();
        double revenue = commandeRepo.findAll().stream()
            .filter(c -> "LIVREE".equals(c.getStatut()))
            .mapToDouble(c -> {
                BigDecimal sousTotal = c.getLignes().stream()
                    .map(l -> l.getSousTotal() != null ? l.getSousTotal() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal remise = c.getRemise() != null ? c.getRemise() : BigDecimal.ZERO;
                BigDecimal frais = c.getFraisLivraison() != null ? c.getFraisLivraison() : BigDecimal.ZERO;
                BigDecimal montantRemise = sousTotal.multiply(remise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal totalHT = sousTotal.subtract(montantRemise);
                BigDecimal tva = totalHT.multiply(BigDecimal.valueOf(0.20)).setScale(2, RoundingMode.HALF_UP);
                return totalHT.add(tva).add(frais).doubleValue();
            })
            .sum();
        return new StatsDTO(produits, commandes, clients, employes, revenue);
    }
}
