import java.io.*;
import java.util.*;
import javax.swing.JOptionPane;

public class LocationDAO {

    private String fichier = "locations.csv";


    public void sauvegarder(List<Location> locations) {

        try (PrintWriter pw = new PrintWriter(
                new FileWriter(fichier))) {

            for (Location l : locations) {

                pw.println(
                        l.getCin() + ";" +
                                l.getNom() + ";" +
                                l.getCategorie() + ";" +
                                l.getJours() + ";" +
                                l.isChauffeur() + ";" +
                                l.isGps() + ";" +
                                l.isSiegeBebe()
                );
            }

            JOptionPane.showMessageDialog(null,
                    "Enregistrement effectué avec succès !");

        } catch (IOException e) {

            JOptionPane.showMessageDialog(null,
                    "Erreur d'enregistrement !");
        }
    }


    public List<Location> charger() {

        List<Location> liste = new ArrayList<>();

        File f = new File(fichier);

        if (!f.exists()) {
            return liste;
        }

        try (BufferedReader br =
                     new BufferedReader(new FileReader(f))) {

            String ligne;

            while ((ligne = br.readLine()) != null) {

                String[] t = ligne.split(";");

                if (t.length == 7) {

                    Location l = new Location(
                            t[0],
                            t[1],
                            t[2],
                            Integer.parseInt(t[3]),
                            Boolean.parseBoolean(t[4]),
                            Boolean.parseBoolean(t[5]),
                            Boolean.parseBoolean(t[6])
                    );

                    liste.add(l);
                }
            }

        } catch (IOException | NumberFormatException e) {

            JOptionPane.showMessageDialog(null,
                    "Erreur lors du chargement !");
        }

        return liste;
    }
}