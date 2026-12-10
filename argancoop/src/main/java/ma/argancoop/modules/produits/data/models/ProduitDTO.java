package ma.argancoop.modules.produits.data.models;

public record ProduitDTO(
    Long id,
    String nom,
    String description,
    Double prix,
    Integer stock
) {}
