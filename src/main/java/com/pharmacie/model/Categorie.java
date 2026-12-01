package com.pharmacie.model;
public record Categorie(int id, String libelle) {
    @Override public String toString() { return libelle; }
}
