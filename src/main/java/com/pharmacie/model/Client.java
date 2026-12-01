package com.pharmacie.model;
public record Client(int id, String nom, String prenom, String telephone, String adresse) {
    @Override public String toString() { return nom + " " + prenom; }
}
