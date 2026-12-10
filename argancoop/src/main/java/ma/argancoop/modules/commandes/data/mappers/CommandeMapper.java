package ma.argancoop.modules.commandes.data.mappers;

import ma.argancoop.modules.commandes.data.entities.CommandeJpaEntity;
import ma.argancoop.modules.commandes.data.entities.LigneCommandeJpaEntity;
import ma.argancoop.modules.commandes.domain.entities.Commande;
import ma.argancoop.modules.commandes.domain.entities.LigneCommande;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommandeMapper {

    @Mapping(target = "lignes", source = "lignes")
    CommandeJpaEntity toJpa(Commande domain);

    @Mapping(target = "lignes", source = "lignes")
    Commande toDomain(CommandeJpaEntity entity);

    LigneCommandeJpaEntity toJpa(LigneCommande domain);
    LigneCommande toDomain(LigneCommandeJpaEntity entity);
    List<LigneCommande> toDomainList(List<LigneCommandeJpaEntity> entities);
}
