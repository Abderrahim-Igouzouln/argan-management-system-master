package ma.argancoop.modules.fournisseurs.data.mappers;

import ma.argancoop.modules.fournisseurs.data.entities.FournisseurJpaEntity;
import ma.argancoop.modules.fournisseurs.data.models.FournisseurDTO;
import ma.argancoop.modules.fournisseurs.domain.entities.Fournisseur;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FournisseurMapper {

    Fournisseur toDomain(FournisseurJpaEntity entity);

    FournisseurJpaEntity toJpa(Fournisseur domain);

    FournisseurDTO toDto(Fournisseur domain);
}
