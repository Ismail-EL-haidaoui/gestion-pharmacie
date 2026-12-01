package com.pharmacie.model;
public record Fournisseur(int id, String nom, String email, String telephone, String adresse) {
    @Override public String toString() { return nom; }
}
