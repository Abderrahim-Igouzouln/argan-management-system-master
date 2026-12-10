package ma.argancoop.modules.auth.data.mappers;

import ma.argancoop.modules.auth.data.entities.UserJpaEntity;
import ma.argancoop.modules.auth.domain.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "permissions", expression = "java(mapPermissionsToString(domain.getPermissions()))")
    UserJpaEntity toJpa(User domain);

    @Mapping(target = "permissions", expression = "java(mapStringToPermissions(entity.getPermissions()))")
    User toDomain(UserJpaEntity entity);

    default String mapPermissionsToString(Set<String> permissions) {
        if (permissions == null || permissions.isEmpty()) return "";
        return String.join(",", permissions);
    }

    default Set<String> mapStringToPermissions(String permissions) {
        if (permissions == null || permissions.isBlank()) return Collections.emptySet();
        return Arrays.stream(permissions.split(",")).collect(Collectors.toSet());
    }
}
