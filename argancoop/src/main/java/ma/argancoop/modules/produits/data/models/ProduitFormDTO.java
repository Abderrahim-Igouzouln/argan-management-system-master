package ma.argancoop.modules.produits.data.models;

public record ProduitFormDTO(
    String nom,
    String description,
    Double prix,
    Integer stock
) {}
