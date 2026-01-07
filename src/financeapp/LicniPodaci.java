package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;
import static com.mongodb.client.model.Updates.unset;

public class LicniPodaci extends JFrame {

    private final MongoCollection<Document> korisnici;
    private final String korisnickoIme;
    private final String tema;

    private JTextField ime, prezime, email, telefon;
    private JLabel status;

    public LicniPodaci(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;

        MongoDatabase db = MongoDBConnection.getDatabase();
        korisnici = db.getCollection("users");

        setTitle("Lični podaci - " + korisnickoIme);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(430, 290);
        setLocationRelativeTo(null);
        setResizable(false);

        setContentPane(kreirajLicniPanel());

        Prijava.primijeniTemuNaProzor(this, tema);

        ucitajPodatke();
    }

    private JPanel kreirajLicniPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ime = new JTextField(18);
        prezime = new JTextField(18);
        email = new JTextField(18);
        telefon = new JTextField(18);

        int red = 0;
        dodajRed(p, gbc, red++, "Ime:", ime);
        dodajRed(p, gbc, red++, "Prezime:", prezime);
        dodajRed(p, gbc, red++, "Email:", email);
        dodajRed(p, gbc, red++, "Telefon:", telefon);

        JButton dugmeUcitaj = new JButton("UČITAJ");
        JButton dugmeSacuvaj = new JButton("SAČUVAJ");
        JButton dugmeObrisi = new JButton("OBRIŠI");

        JPanel dugmad = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        dugmad.add(dugmeUcitaj);
        dugmad.add(dugmeSacuvaj);
        dugmad.add(dugmeObrisi);

        gbc.gridx = 0;
        gbc.gridy = red;
        gbc.gridwidth = 2;
        p.add(dugmad, gbc);

        red++;
        status = new JLabel(" ");
        gbc.gridx = 0;
        gbc.gridy = red;
        gbc.gridwidth = 2;
        p.add(status, gbc);

        dugmeUcitaj.addActionListener(e -> ucitajPodatke());
        dugmeSacuvaj.addActionListener(e -> sacuvajPodatke());
        dugmeObrisi.addActionListener(e -> obrisiPodatke());

        return p;
    }

    private void ucitajPodatke() {
        Document doc = korisnici.find(eq("username", korisnickoIme)).first();
        if (doc == null) {
            status.setText("Korisnik ne postoji.");
            return;
        }

        Document licni = doc.get("personalData", Document.class);
        if (licni == null) {
            ime.setText("");
            prezime.setText("");
            email.setText("");
            telefon.setText("");
            status.setText("Nema ličnih podataka.");
            return;
        }

        ime.setText(provjeriNullString(licni.getString("ime")));
        prezime.setText(provjeriNullString(licni.getString("prezime")));
        email.setText(provjeriNullString(licni.getString("email")));
        telefon.setText(provjeriNullString(licni.getString("telefon")));
        status.setText("Učitano.");
    }

    private void sacuvajPodatke() {
        Document licni = new Document()
                .append("ime", ime.getText().trim())
                .append("prezime", prezime.getText().trim())
                .append("email", email.getText().trim())
                .append("telefon", telefon.getText().trim());

        korisnici.updateOne(eq("username", korisnickoIme), set("personalData", licni));
        status.setText("Sačuvano.");
    }

    private void obrisiPodatke() {
        korisnici.updateOne(eq("username", korisnickoIme), unset("personalData"));
        status.setText("Obrisano.");
    }

    private void dodajRed(JPanel p, GridBagConstraints gbc, int red, String labela, JComponent polje) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = red;
        p.add(new JLabel(labela), gbc);

        gbc.gridx = 1;
        p.add(polje, gbc);
    }

    private String provjeriNullString(String s) {
        return s == null ? "" : s;
    }
}
