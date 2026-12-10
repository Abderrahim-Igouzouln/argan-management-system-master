package ma.argancoop.modules.dashboard.data.mappers;

import ma.argancoop.modules.dashboard.data.models.StatsDTO;
import ma.argancoop.modules.dashboard.domain.entities.DashboardStats;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StatsMapper {

    DashboardStats toDomain(StatsDTO dto);

    StatsDTO toDto(DashboardStats stats);
}
