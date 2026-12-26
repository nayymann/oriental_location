import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class OrientalLocation extends JFrame {

    private JTextField txtCin, txtNom, txtJours;

    private JComboBox<String> cmbCategorie;

    private JRadioButton rbSansChauffeur, rbAvecChauffeur;

    private JCheckBox chkGps, chkSiegeBebe;

    private JLabel lblMontant, lblNombre, lblTotal;

    private JTable tableau;
    private DefaultTableModel modele;

    private List<Location> locations = new ArrayList<>();

    private LocationDAO dao = new LocationDAO();

    private int selectedIndex = -1;

    public OrientalLocation() {

        setTitle("Oriental Location - Gestion des locations");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelFormulaire = new JPanel();
        panelFormulaire.setLayout(new GridLayout(7, 2, 10, 10));
        panelFormulaire.setBorder(
                BorderFactory.createTitledBorder("Informations de location"));

        txtCin = new JTextField();
        txtNom = new JTextField();
        txtJours = new JTextField();

        cmbCategorie = new JComboBox<>(
                new String[]{"Économique", "Berline", "SUV"});

        rbSansChauffeur = new JRadioButton("Sans chauffeur", true);
        rbAvecChauffeur = new JRadioButton("Avec chauffeur");

        ButtonGroup groupe = new ButtonGroup();
        groupe.add(rbSansChauffeur);
        groupe.add(rbAvecChauffeur);

        JPanel panelChauffeur = new JPanel();
        panelChauffeur.add(rbSansChauffeur);
        panelChauffeur.add(rbAvecChauffeur);

        chkGps = new JCheckBox("GPS");
        chkSiegeBebe = new JCheckBox("Siège bébé");

        panelFormulaire.add(new JLabel("CIN :"));
        panelFormulaire.add(txtCin);

        panelFormulaire.add(new JLabel("Nom du client :"));
        panelFormulaire.add(txtNom);

        panelFormulaire.add(new JLabel("Catégorie :"));
        panelFormulaire.add(cmbCategorie);

        panelFormulaire.add(new JLabel("Nombre de jours :"));
        panelFormulaire.add(txtJours);

        panelFormulaire.add(new JLabel("Chauffeur :"));
        panelFormulaire.add(panelChauffeur);

        panelFormulaire.add(new JLabel("Options :"));

        JPanel panelOptions = new JPanel();
        panelOptions.add(chkGps);
        panelOptions.add(chkSiegeBebe);

        panelFormulaire.add(panelOptions);

        panelFormulaire.add(new JLabel("Montant à payer :"));

        lblMontant = new JLabel("0 DH");
        panelFormulaire.add(lblMontant);

        add(panelFormulaire, BorderLayout.NORTH);

        String[] colonnes = {
                "CIN", "Client", "Catégorie", "Jours",
                "Chauffeur", "GPS", "Siège bébé", "Montant"
        };

        modele = new DefaultTableModel(colonnes, 0);

        tableau = new JTable(modele);

        JScrollPane scrollPane = new JScrollPane(tableau);

        add(scrollPane, BorderLayout.CENTER);

        tableau.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int ligne = tableau.getSelectedRow();

                if (ligne != -1) {
                    remplirFormulaire(ligne);
                }
            }
        });

        JPanel panelBas = new JPanel(new BorderLayout());

        JPanel panelInformations = new JPanel();

        lblNombre = new JLabel("Nombre de locations : 0");
        lblTotal = new JLabel("Total : 0 DH");

        panelInformations.add(lblNombre);
        panelInformations.add(lblTotal);

        panelBas.add(panelInformations, BorderLayout.NORTH);

        JPanel panelBoutons = new JPanel();

        JButton btnCalculer = new JButton("Calculer");
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnVider = new JButton("Vider");
        JButton btnEnregistrer = new JButton("Enregistrer");

        panelBoutons.add(btnCalculer);
        panelBoutons.add(btnAjouter);
        panelBoutons.add(btnModifier);
        panelBoutons.add(btnSupprimer);
        panelBoutons.add(btnVider);
        panelBoutons.add(btnEnregistrer);

        panelBas.add(panelBoutons, BorderLayout.SOUTH);

        add(panelBas, BorderLayout.SOUTH);

        btnCalculer.addActionListener(e -> calculer());

        btnAjouter.addActionListener(e -> ajouter());

        btnModifier.addActionListener(e -> modifier());

        btnSupprimer.addActionListener(e -> supprimer());

        btnVider.addActionListener(e -> viderFormulaire());

        btnEnregistrer.addActionListener(e -> enregistrer());

        locations = dao.charger();

        actualiserTableau();

        setVisible(true);
    }

    private Location creerLocation() {

        String cin = txtCin.getText().trim();
        String nom = txtNom.getText().trim();
        String joursTexte = txtJours.getText().trim();

        if (cin.isEmpty() || nom.isEmpty() || joursTexte.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs !");

            return null;
        }

        if (cin.contains(";") || nom.contains(";")) {

            JOptionPane.showMessageDialog(this,
                    "Le CIN et le nom ne doivent pas contenir ;");

            return null;
        }

        int jours;

        try {

            jours = Integer.parseInt(joursTexte);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Le nombre de jours doit être un entier !");

            return null;
        }

        if (jours < 1 || jours > 60) {

            JOptionPane.showMessageDialog(this,
                    "Le nombre de jours doit être entre 1 et 60 !");

            return null;
        }

        String categorie = (String) cmbCategorie.getSelectedItem();

        boolean chauffeur = rbAvecChauffeur.isSelected();

        boolean gps = chkGps.isSelected();

        boolean siegeBebe = chkSiegeBebe.isSelected();

        return new Location(
                cin, nom, categorie, jours,
                chauffeur, gps, siegeBebe);
    }

    private void calculer() {

        Location l = creerLocation();

        if (l != null) {

            lblMontant.setText(l.montant() + " DH");
        }
    }

    private void ajouter() {

        Location l = creerLocation();

        if (l != null) {

            locations.add(l);

            actualiserTableau();

            JOptionPane.showMessageDialog(this,
                    "Location ajoutée avec succès !");

            viderFormulaire();
        }
    }

    private void supprimer() {

        int ligne = tableau.getSelectedRow();

        if (ligne == -1) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une location !");

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment supprimer cette location ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            locations.remove(ligne);

            actualiserTableau();

            viderFormulaire();
        }
    }
    private void viderFormulaire() {

        txtCin.setText("");
        txtNom.setText("");
        txtJours.setText("");

        cmbCategorie.setSelectedIndex(0);

        rbSansChauffeur.setSelected(true);

        chkGps.setSelected(false);
        chkSiegeBebe.setSelected(false);

        lblMontant.setText("0 DH");

        tableau.clearSelection();

        selectedIndex = -1;
    }

    private void enregistrer() {

        dao.sauvegarder(locations);
    }

    private void remplirFormulaire(int ligne) {

        selectedIndex = ligne;

        Location l = locations.get(ligne);

        txtCin.setText(l.getCin());
        txtNom.setText(l.getNom());

        cmbCategorie.setSelectedItem(l.getCategorie());

        txtJours.setText(String.valueOf(l.getJours()));

        if (l.isChauffeur()) {
            rbAvecChauffeur.setSelected(true);
        } else {
            rbSansChauffeur.setSelected(true);
        }

        chkGps.setSelected(l.isGps());

        chkSiegeBebe.setSelected(l.isSiegeBebe());

        lblMontant.setText(l.montant() + " DH");
    }

    private void modifier() {

        if (selectedIndex == -1) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une location à modifier !");

            return;
        }

        Location l = creerLocation();

        if (l != null) {

            locations.set(selectedIndex, l);

            actualiserTableau();

            JOptionPane.showMessageDialog(this,
                    "Location modifiée avec succès !");

            viderFormulaire();
        }
    }

    private void actualiserTableau() {

        modele.setRowCount(0);

        double total = 0;

        for (Location l : locations) {

            Object[] ligne = {
                    l.getCin(),
                    l.getNom(),
                    l.getCategorie(),
                    l.getJours(),
                    l.isChauffeur() ? "Oui" : "Non",
                    l.isGps() ? "Oui" : "Non",
                    l.isSiegeBebe() ? "Oui" : "Non",
                    l.montant()
            };

            modele.addRow(ligne);

            total += l.montant();
        }

        lblNombre.setText(
                "Nombre de locations : " + locations.size());

        lblTotal.setText("Total : " + total + " DH");
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new OrientalLocation();
        });
    }
}