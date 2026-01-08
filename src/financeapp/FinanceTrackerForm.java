package financeapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Map;

public class FinanceTrackerForm {

    private JPanel glavniPanel;
    private JTextField poljeIznos;
    private JTextField poljeOpis;
    private JComboBox<String> izborVrste;
    private JButton dugmeDodaj;
    private JTable tabelaTransakcija;
    private JLabel labelaPrihodi;
    private JLabel labelaRashodi;
    private JLabel labelaSaldo;
    private JLabel naslov;
    private JLabel opisPolja;
    private JLabel opisPolja2;
    private JButton dugmeAzuriraj;
    private JButton dugmeBrisanje;
    private JComboBox izborKategorija;
    private JButton dugmeExport;

    private JButton dugmeNazad;

    private final String korisnickoIme;
    private final String tema;

    private String odabraniId = null;

    private TransactionManager menadzer;


    public FinanceTrackerForm(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;

        menadzer = new TransactionManager();

        ucitajTabelu();
        azurirajPregled();

        tabelaTransakcija.getSelectionModel().addListSelectionListener(e -> {
            int red = tabelaTransakcija.getSelectedRow();
            if (red >= 0) {
                odabraniId = (String) tabelaTransakcija.getValueAt(red, 4);
                izborVrste.setSelectedItem(tabelaTransakcija.getValueAt(red, 0));
                poljeIznos.setText(String.valueOf(tabelaTransakcija.getValueAt(red, 1)));
                poljeOpis.setText((String) tabelaTransakcija.getValueAt(red, 2));
                izborKategorija.setSelectedItem(tabelaTransakcija.getValueAt(red, 3));
            }
        });

        dugmeDodaj.addActionListener(e -> {
            try {
                String vrsta = (String) izborVrste.getSelectedItem();
                double iznos = Double.parseDouble(poljeIznos.getText());
                String opis = poljeOpis.getText();
                String kategorija = (String) izborKategorija.getSelectedItem();

                if (opis.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Opis ne može biti prazan!");
                    return;
                }

                Transaction t = new Transaction(vrsta, iznos, opis, kategorija);
                menadzer.dodajTransakciju(t);

                ucitajTabelu();
                azurirajPregled();

                poljeIznos.setText("");
                poljeOpis.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Iznos mora biti broj!");
            }
        });

        dugmeAzuriraj.addActionListener(e -> {
            if (odabraniId == null) {
                JOptionPane.showMessageDialog(null, "Niste odabrali transakciju!");
                return;
            }

            try {
                String vrsta = (String) izborVrste.getSelectedItem();
                double iznos = Double.parseDouble(poljeIznos.getText());
                String opis = poljeOpis.getText();
                String kategorija = (String) izborKategorija.getSelectedItem();

                Transaction t = new Transaction(vrsta, iznos, opis, kategorija, odabraniId);

                menadzer.azurirajTransakciju(t);

                ucitajTabelu();
                azurirajPregled();

                JOptionPane.showMessageDialog(null, "Ažurirano!");

                odabraniId = null;

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Greška pri ažuriranju!");
            }
        });

        dugmeBrisanje.addActionListener(e -> {

            if (odabraniId == null) {
                JOptionPane.showMessageDialog(null, "Niste odabrali transakciju!");
                return;
            }

            Object[] opcije = {"Da", "Ne"};

            int odgovor = JOptionPane.showOptionDialog(
                    null,
                    "Jeste li sigurni da želite izbrisati ovu transakciju?",
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcije,
                    opcije[0]
            );

            if (odgovor == 0) {

                menadzer.obrisiTransakciju(odabraniId);

                JOptionPane.showMessageDialog(null, "Transakcija obrisana!");

                ucitajTabelu();
                azurirajPregled();

                odabraniId = null;
            }
        });

        dugmeExport.addActionListener(e -> {

            try {
                Map<String, Double> p = menadzer.pripremaZaExport();

                double prihodi = p.get("Prihodi");
                double rashodi = p.get("Rashodi");
                double stanje = prihodi - rashodi;

                String tekst =
                        "FINANCE TRACKER – IZVJEŠTAJ\n" +
                                "Korisnik: " + korisnickoIme + "\n" +
                                "---------------------------\n" +
                                "Ukupni prihod: " + prihodi + "\n" +
                                "Ukupni rashod: " + rashodi + "\n" +
                                "Stanje: " + stanje + "\n\n" +
                                "Rashodi po kategorijama:\n" +
                                "Hrana: " + p.get("Hrana") + "\n" +
                                "Plata: " + p.get("Plata") + "\n" +
                                "Prijevoz: " + p.get("Prijevoz") + "\n" +
                                "Zabava: " + p.get("Zabava") + "\n" +
                                "Racuni: " + p.get("Racuni") + "\n" +
                                "Ostalo: " + p.get("Ostalo") + "\n";

                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new java.io.File("izvjestaj.pdf"));

                if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                    java.io.File file = chooser.getSelectedFile();
                    if (!file.getName().toLowerCase().endsWith(".pdf")) {
                        file = new java.io.File(file.getParentFile(), file.getName() + ".pdf");
                    }

                    ExportPdf.snimiTekstUPdf(tekst, file);
                    JOptionPane.showMessageDialog(null, "Uspješno eksportovano!");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Greška pri exportu!");
            }

        });



        if (dugmeNazad != null) {
            dugmeNazad.addActionListener(e -> {
                Window prozor = SwingUtilities.getWindowAncestor(glavniPanel);
                if (prozor != null) prozor.dispose();
                new GlavniMeni(korisnickoIme, tema).setVisible(true);
            });
        }
    }


    public FinanceTrackerForm() {
        this("", "Light");
    }

    private void ucitajTabelu() {
        ArrayList<Transaction> lista = menadzer.dohvatiSveTransakcije();

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Vrsta");
        model.addColumn("Iznos");
        model.addColumn("Opis");
        model.addColumn("Kategorija");
        model.addColumn("ID");

        for (Transaction t : lista) {
            model.addRow(new Object[]{
                    t.getVrsta(),
                    t.getIznos(),
                    t.getOpis(),
                    t.getKategorija(),
                    t.getId()
            });
        }

        tabelaTransakcija.setModel(model);
        tabelaTransakcija.getColumnModel().getColumn(4).setMinWidth(0);
        tabelaTransakcija.getColumnModel().getColumn(4).setMaxWidth(0);
        tabelaTransakcija.getColumnModel().getColumn(4).setWidth(0);
    }

    private void azurirajPregled() {

        Map<String, Double> p = menadzer.pripremaZaExport();

        double prihodi = p.get("Prihodi");
        double rashodi = p.get("Rashodi");
        double saldo = prihodi - rashodi;

        labelaPrihodi.setText("Prihod: " + prihodi);
        labelaRashodi.setText("Rashod: " + rashodi);
        labelaSaldo.setText("Saldo: " + saldo);
    }

    public JPanel getGlavniPanel() {
        return glavniPanel;
    }
}
