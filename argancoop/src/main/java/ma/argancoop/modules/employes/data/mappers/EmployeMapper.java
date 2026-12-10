package ma.argancoop.modules.employes.data.mappers;

import ma.argancoop.modules.employes.data.entities.EmployeJpaEntity;
import ma.argancoop.modules.employes.data.models.EmployeDTO;
import ma.argancoop.modules.employes.domain.entities.Employe;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmployeMapper {

    Employe toDomain(EmployeJpaEntity entity);

    EmployeJpaEntity toJpa(Employe domain);

    EmployeDTO toDto(Employe domain);
}
