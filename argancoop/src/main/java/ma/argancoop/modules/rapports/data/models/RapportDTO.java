package ma.argancoop.modules.rapports.data.models;

import ma.argancoop.modules.rapports.domain.entities.TypeRapport;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record RapportDTO(
    UUID id,
    TypeRapport typeRapport,
    String titre,
    LocalDateTime dateGeneration,
    Map<String, Object> donnees
) {}
