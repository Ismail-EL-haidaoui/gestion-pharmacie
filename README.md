# Gestion de pharmacie (Java Swing + JDBC + MySQL)

## Lancer le projet
1. Importer `sql/pharmacie.sql` dans MySQL (Workbench, phpMyAdmin ou `mysql -u root -p < sql/pharmacie.sql`).
2. Ouvrir `src/main/java/com/pharmacie/util/DBConnection.java` et adapter `USER` / `PASSWORD`.
3. Ouvrir le dossier dans IntelliJ / Eclipse / NetBeans (projet Maven, Java 17+), ou en terminal :
   `mvn compile exec:java -Dexec.mainClass=com.pharmacie.Main`
   (Sans Maven : ajouter le jar `mysql-connector-j` au classpath et lancer `com.pharmacie.Main`.)
4. Connexion : **admin / admin123**

## Architecture
- `model/` : objets métier (Medicament, Client, Fournisseur, Vente, Ligne...)
- `dao/`   : accès base de données (JDBC + PreparedStatement + transactions)
- `ui/`    : interfaces Swing (Login, MainFrame, panneaux)
- `util/`  : connexion, hash de mot de passe, session, helpers
