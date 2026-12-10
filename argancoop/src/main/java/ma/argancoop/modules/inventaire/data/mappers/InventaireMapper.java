package ma.argancoop.modules.inventaire.data.mappers;

import ma.argancoop.modules.inventaire.data.entities.InventaireJpaEntity;
import ma.argancoop.modules.inventaire.data.entities.LigneInventaireJpaEntity;
import ma.argancoop.modules.inventaire.domain.entities.Inventaire;
import ma.argancoop.modules.inventaire.domain.entities.LigneInventaire;
import ma.argancoop.modules.inventaire.domain.entities.StatutInventaire;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventaireMapper {

    @Mapping(target = "statut", source = "statut", qualifiedByName = "statutToString")
    InventaireJpaEntity toJpa(Inventaire domain);

    @Mapping(target = "statut", source = "statut", qualifiedByName = "stringToStatut")
    @Mapping(target = "lignes", ignore = true)
    Inventaire toDomain(InventaireJpaEntity entity);

    LigneInventaireJpaEntity toJpa(LigneInventaire domain);

    @Mapping(target = "inventaireId", source = "inventaireId")
    LigneInventaire toDomain(LigneInventaireJpaEntity entity);

    List<LigneInventaire> toDomainList(List<LigneInventaireJpaEntity> entities);

    @Named("statutToString")
    default String statutToString(StatutInventaire statut) {
        return statut != null ? statut.name() : "EN_COURS";
    }

    @Named("stringToStatut")
    default StatutInventaire stringToStatut(String statut) {
        if (statut == null) return StatutInventaire.EN_COURS;
        try {
            return StatutInventaire.valueOf(statut);
        } catch (IllegalArgumentException e) {
            return StatutInventaire.EN_COURS;
        }
    }
}
