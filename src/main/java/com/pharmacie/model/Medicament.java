package com.pharmacie.model;
public record Medicament(int id, String nom, String description, double prix, int stock, int seuil, int idCategorie, String categorie) {
    public boolean stockFaible() { return stock < seuil; }
    @Override public String toString() { return nom + " (stock : " + stock + ")"; }
}
