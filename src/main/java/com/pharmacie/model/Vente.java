package com.pharmacie.model;
import java.sql.Timestamp;
public record Vente(int id, Timestamp date, double montant, String client, String vendeur) { }
