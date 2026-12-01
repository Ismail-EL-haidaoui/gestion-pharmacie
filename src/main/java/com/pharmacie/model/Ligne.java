package com.pharmacie.model;
/** Ligne d'une vente (prix de vente) ou d'un approvisionnement (prix d'achat). */
public record Ligne(int idMedicament, String nom, int quantite, double prix) {
    public double total() { return quantite * prix; }
}
