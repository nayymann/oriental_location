public class Location {

    private String cin;
    private String nom;
    private String categorie;
    private int jours;
    private boolean chauffeur;
    private boolean gps;
    private boolean siegeBebe;

    public Location(String cin, String nom, String categorie,
                    int jours, boolean chauffeur,
                    boolean gps, boolean siegeBebe) {

        this.cin = cin;
        this.nom = nom;
        this.categorie = categorie;
        this.jours = jours;
        this.chauffeur = chauffeur;
        this.gps = gps;
        this.siegeBebe = siegeBebe;
    }

    public String getCin() {
        return cin;
    }

    public String getNom() {
        return nom;
    }

    public String getCategorie() {
        return categorie;
    }

    public int getJours() {
        return jours;
    }

    public boolean isChauffeur() {
        return chauffeur;
    }

    public boolean isGps() {
        return gps;
    }

    public boolean isSiegeBebe() {
        return siegeBebe;
    }

    public double tarifJournalier(){
        double prix = 0;

        if(categorie.equals("Economique")){
            prix = 250;
        }else if(categorie.equals("Berline")){
            prix = 400;
        }
        else if(categorie.equals("SUV")){
            prix = 600;
        }

        if(chauffeur){
            prix += 200;
        }
        if(gps){
            prix += 30;
        }
        if(siegeBebe){
            prix += 20;
        }

        return prix;
    }

    public double montant(){

        double total = tarifJournalier() * jours;

        if(jours >= 7){
            total = total * 0.90;
        }
        return total;
    }
}