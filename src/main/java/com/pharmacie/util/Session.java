package com.pharmacie.util;

import com.pharmacie.model.Utilisateur;

public class Session {
    private static Utilisateur current;
    private Session() { }
    public static void set(Utilisateur u) { current = u; }
    public static Utilisateur get() { return current; }
    public static void clear() { current = null; }
}
