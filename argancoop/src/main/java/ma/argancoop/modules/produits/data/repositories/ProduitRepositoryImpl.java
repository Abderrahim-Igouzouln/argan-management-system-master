package ma.argancoop.modules.produits.data.repositories;

import ma.argancoop.modules.produits.data.datasources.ProduitLocalDataSource;
import ma.argancoop.modules.produits.data.mappers.ProduitMapper;
import ma.argancoop.modules.produits.domain.entities.Produit;
import ma.argancoop.modules.produits.domain.repositories.ProduitRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of ProduitRepository.
 */
@Repository
public class ProduitRepositoryImpl implements ProduitRepository {

    private final ProduitLocalDataSource dataSource;
    private final ProduitMapper produitMapper;

    public ProduitRepositoryImpl(ProduitLocalDataSource dataSource, ProduitMapper produitMapper) {
        this.dataSource = dataSource;
        this.produitMapper = produitMapper;
    }

    @Override
    public Produit save(Produit produit) {
        var entity = produitMapper.toJpa(produit);
        return produitMapper.toDomain(dataSource.save(entity));
    }

    @Override
    public Optional<Produit> findById(Long id) {
        return dataSource.findById(id).map(produitMapper::toDomain);
    }

    @Override
    public List<Produit> findAll() {
        return dataSource.findAll().stream()
                .map(produitMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        dataSource.deleteById(id);
    }
}
