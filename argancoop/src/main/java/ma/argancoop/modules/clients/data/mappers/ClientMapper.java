package ma.argancoop.modules.clients.data.mappers;

import ma.argancoop.modules.clients.data.entities.ClientJpaEntity;
import ma.argancoop.modules.clients.data.models.ClientDTO;
import ma.argancoop.modules.clients.domain.entities.Client;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    Client toDomain(ClientJpaEntity entity);

    ClientJpaEntity toJpa(Client domain);

    ClientDTO toDto(Client domain);
}
