package ma.argancoop.modules.produits.data.mappers;

import ma.argancoop.modules.produits.data.entities.ProduitJpaEntity;
import ma.argancoop.modules.produits.data.models.ProduitDTO;
import ma.argancoop.modules.produits.domain.entities.Produit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProduitMapper {

    Produit toDomain(ProduitJpaEntity entity);

    ProduitJpaEntity toJpa(Produit domain);

    ProduitDTO toDto(Produit domain);

    Produit toDomainFromDto(ProduitDTO dto);
}
