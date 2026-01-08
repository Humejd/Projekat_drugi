package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import static com.mongodb.client.model.Filters.eq;

public class Prijava extends JFrame {

    private final MongoCollection<Document> korisnici;

    private final CardLayout rasporedEkrana = new CardLayout();
    private final JPanel glavniPanel = new JPanel(rasporedEkrana);

    private JTextField poljeKorisnickoIme;
    private JPasswordField poljeSifra;
    private JLabel statusPrijave;

    private JTextField poljeNovoKorisnickoIme;
    private JPasswordField poljeNovaSifra1, poljeNovaSifra2;
    private JComboBox<String> izborTeme;
    private JLabel statusRegistracije;

    public Prijava() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        korisnici = db.getCollection("users");

        setTitle("Life Management System - Prijava");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        glavniPanel.add(panelPrijave(), "PRIJAVA");
        glavniPanel.add(panelRegistracije(), "REGISTRACIJA");
        setContentPane(glavniPanel);

        rasporedEkrana.show(glavniPanel, "PRIJAVA");
        primijeniTemuNaProzor(this, "CRNA");
    }

    private JPanel wrapperKartica(JPanel unutra) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 120, 120), 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        card.add(unutra, BorderLayout.CENTER);
        outer.add(card);
        return outer;
    }

    private JPanel panelPrijave() {
        JPanel sadrzaj = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = kreirajOgranicenja();

        JLabel naslov = new JLabel("Prijava");
        naslov.setFont(naslov.getFont().deriveFont(Font.BOLD, 22f));

        JLabel podnaslov = new JLabel("Unesite podatke za pristup");
        podnaslov.setFont(podnaslov.getFont().deriveFont(Font.PLAIN, 13f));

        poljeKorisnickoIme = new JTextField(20);
        poljeSifra = new JPasswordField(20);

        statusPrijave = new JLabel(" ");
        statusPrijave.setForeground(new Color(160, 0, 0));

        JButton dugmePrijava = new JButton("LOGIN");
        JButton dugmeRegistracija = new JButton("REGISTER");
        JButton dugmeIzlaz = new JButton("EXIT");

        int red = 0;

        gbc.gridx = 0;
        gbc.gridy = red;
        gbc.gridwidth = 2;
        sadrzaj.add(naslov, gbc);

        red++;
        gbc.gridy = red;
        sadrzaj.add(podnaslov, gbc);

        red++;
        gbc.gridwidth = 1;
        dodajRed(sadrzaj, gbc, red, "Korisničko ime", poljeKorisnickoIme);

        red++;
        dodajRed(sadrzaj, gbc, red, "Šifra", poljeSifra);

        red++;
        JPanel dugmad = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        dugmad.add(dugmePrijava);
        dugmad.add(dugmeRegistracija);
        dugmad.add(dugmeIzlaz);

        gbc.gridx = 0;
        gbc.gridy = red;
        gbc.gridwidth = 2;
        sadrzaj.add(dugmad, gbc);

        red++;
        gbc.gridy = red;
        sadrzaj.add(statusPrijave, gbc);

        getRootPane().setDefaultButton(dugmePrijava);

        dugmePrijava.addActionListener(e -> izvrsiPrijavu());
        dugmeRegistracija.addActionListener(e -> {
            statusPrijave.setText(" ");
            rasporedEkrana.show(glavniPanel, "REGISTRACIJA");
            primijeniTemuNaProzor(this, "CRNA");
        });
        dugmeIzlaz.addActionListener(e -> System.exit(0));

        return wrapperKartica(sadrzaj);
    }

    private JPanel panelRegistracije() {
        JPanel sadrzaj = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = kreirajOgranicenja();

        JLabel naslov = new JLabel("Registracija");
        naslov.setFont(naslov.getFont().deriveFont(Font.BOLD, 22f));

        JLabel podnaslov = new JLabel("Kreiraj novi nalog");
        podnaslov.setFont(podnaslov.getFont().deriveFont(Font.PLAIN, 13f));

        poljeNovoKorisnickoIme = new JTextField(20);
        poljeNovaSifra1 = new JPasswordField(20);
        poljeNovaSifra2 = new JPasswordField(20);

        izborTeme = new JComboBox<>(new String[]{
                "CRNA", "PLAVA", "CRVENA", "ZELENA", "ROZA", "SIVA", "BEZ"
        });

        statusRegistracije = new JLabel(" ");
        statusRegistracije.setForeground(new Color(160, 0, 0));

        JButton dugmeKreiraj = new JButton("KREIRAJ NALOG");
        JButton dugmeNazad = new JButton("NAZAD");
        JButton dugmeIzlaz = new JButton("EXIT");

        int red = 0;

        gbc.gridx = 0;
        gbc.gridy = red;
        gbc.gridwidth = 2;
        sadrzaj.add(naslov, gbc);

        red++;
        gbc.gridy = red;
        sadrzaj.add(podnaslov, gbc);

        red++;
        gbc.gridwidth = 1;
        dodajRed(sadrzaj, gbc, red, "Korisničko ime", poljeNovoKorisnickoIme);

        red++;
        dodajRed(sadrzaj, gbc, red, "Šifra", poljeNovaSifra1);

        red++;
        dodajRed(sadrzaj, gbc, red, "Potvrdi šifru", poljeNovaSifra2);

        red++;
        dodajRed(sadrzaj, gbc, red, "Tema", izborTeme);

        red++;
        JPanel dugmad = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        dugmad.add(dugmeKreiraj);
        dugmad.add(dugmeNazad);
        dugmad.add(dugmeIzlaz);

        gbc.gridx = 0;
        gbc.gridy = red;
        gbc.gridwidth = 2;
        sadrzaj.add(dugmad, gbc);

        red++;
        gbc.gridy = red;
        sadrzaj.add(statusRegistracije, gbc);

        getRootPane().setDefaultButton(dugmeKreiraj);

        izborTeme.addActionListener(e -> {
            String t = (String) izborTeme.getSelectedItem();
            primijeniTemuNaProzor(this, t);
        });

        dugmeKreiraj.addActionListener(e -> izvrsiRegistraciju());
        dugmeNazad.addActionListener(e -> {
            statusRegistracije.setText(" ");
            rasporedEkrana.show(glavniPanel, "PRIJAVA");
            primijeniTemuNaProzor(this, "CRNA");
        });
        dugmeIzlaz.addActionListener(e -> System.exit(0));

        return wrapperKartica(sadrzaj);
    }

    private GridBagConstraints kreirajOgranicenja() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void dodajRed(JPanel panel, GridBagConstraints gbc, int red, String labela, Component polje) {
        gbc.gridx = 0;
        gbc.gridy = red;
        panel.add(new JLabel(labela), gbc);
        gbc.gridx = 1;
        panel.add(polje, gbc);
    }

    private void izvrsiPrijavu() {
        String korisnickoIme = poljeKorisnickoIme.getText().trim();
        String sifra = new String(poljeSifra.getPassword());

        if (korisnickoIme.isEmpty() || sifra.isEmpty()) {
            statusPrijave.setText("Unesite korisničko ime i šifru.");
            return;
        }

        Document doc = korisnici.find(eq("username", korisnickoIme)).first();
        if (doc == null) {
            statusPrijave.setText("Niste registrovani.");
            return;
        }

        if (!provjeriSifru(sifra, doc.getString("passwordHash"))) {
            statusPrijave.setText("Pogrešno korisničko ime ili šifra.");
            return;
        }

        String tema = doc.getString("theme");
        if (tema == null) tema = "CRNA";

        dispose();
        new GlavniMeni(korisnickoIme, tema).setVisible(true);
    }

    private void izvrsiRegistraciju() {
        String korisnickoIme = poljeNovoKorisnickoIme.getText().trim();
        String sifra1 = new String(poljeNovaSifra1.getPassword());
        String sifra2 = new String(poljeNovaSifra2.getPassword());
        String tema = (String) izborTeme.getSelectedItem();
        if (tema == null) tema = "CRNA";

        if (korisnickoIme.isEmpty() || sifra1.isEmpty() || sifra2.isEmpty()) {
            statusRegistracije.setText("Popunite sva polja.");
            return;
        }
        if (!sifra1.equals(sifra2)) {
            statusRegistracije.setText("Šifre se ne poklapaju.");
            return;
        }
        if (korisnici.find(eq("username", korisnickoIme)).first() != null) {
            statusRegistracije.setText("Korisničko ime već postoji.");
            return;
        }

        Document novi = new Document("username", korisnickoIme)
                .append("passwordHash", sacuvajSifru(sifra1))
                .append("theme", tema);

        korisnici.insertOne(novi);

        primijeniTemuNaProzor(this, tema);
        rasporedEkrana.show(glavniPanel, "PRIJAVA");
    }

    private String sacuvajSifru(String sifra) {
        try {
            byte[] so = new byte[16];
            new SecureRandom().nextBytes(so);
            byte[] hash = sha256(so, sifra.getBytes());
            return Base64.getEncoder().encodeToString(so) + ":" +
                    Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private boolean provjeriSifru(String unijeta, String sacuvana) {
        try {
            String[] d = sacuvana.split(":");
            if (d.length != 2) return false;
            byte[] so = Base64.getDecoder().decode(d[0]);
            byte[] h = Base64.getDecoder().decode(d[1]);
            byte[] s = sha256(so, unijeta.getBytes());
            if (s.length != h.length) return false;
            for (int i = 0; i < s.length; i++) if (s[i] != h[i]) return false;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] sha256(byte[] so, byte[] data) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(so);
        md.update(data);
        return md.digest();
    }

    public static void primijeniTemuNaProzor(JFrame prozor, String tema) {
        TemaBoje tb = dohvatiBojeTeme(tema);
        Container sadrzaj = prozor.getContentPane();
        sadrzaj.setBackground(tb.pozadina);
        obojiKomponente(sadrzaj, tb);
        prozor.repaint();
    }

    private static void obojiKomponente(Container roditelj, TemaBoje tb) {
        for (Component comp : roditelj.getComponents()) {

            if (comp instanceof JPanel) comp.setBackground(tb.pozadina);

            if (comp instanceof JLabel) {
                comp.setForeground(tb.tekst);
                comp.setBackground(tb.pozadina);
            }

            if (comp instanceof JButton) {
                JButton b = (JButton) comp;
                b.setBackground(tb.dugme);
                b.setForeground(tb.tekstDugmeta);
                b.setFocusPainted(false);
            }

            if (comp instanceof JTextField || comp instanceof JPasswordField) {
                comp.setBackground(tb.polje);
                comp.setForeground(tb.tekstPolja);
            }

            if (comp instanceof JComboBox) {
                comp.setBackground(tb.polje);
                comp.setForeground(tb.tekstPolja);
            }

            if (comp instanceof JScrollPane) comp.setBackground(tb.pozadina);

            if (comp instanceof Container) obojiKomponente((Container) comp, tb);
        }
    }

    private static TemaBoje dohvatiBojeTeme(String tema) {
        if (tema == null) tema = "CRNA";

        switch (tema) {
            case "PLAVA":
                return new TemaBoje(
                        new Color(225, 240, 255),
                        new Color(20, 20, 20),
                        new Color(120, 180, 255),
                        Color.WHITE,
                        Color.WHITE,
                        new Color(20, 20, 20)
                );
            case "CRVENA":
                return new TemaBoje(
                        new Color(255, 235, 235),
                        new Color(20, 20, 20),
                        new Color(220, 60, 60),
                        Color.WHITE,
                        Color.WHITE,
                        new Color(20, 20, 20)
                );
            case "ZELENA":
                return new TemaBoje(
                        new Color(235, 245, 235),
                        new Color(20, 40, 20),
                        new Color(60, 160, 90),
                        Color.WHITE,
                        Color.WHITE,
                        new Color(20, 40, 20)
                );
            case "ROZA":
                return new TemaBoje(
                        new Color(255, 235, 245),
                        new Color(60, 20, 40),
                        new Color(230, 120, 170),
                        Color.WHITE,
                        Color.WHITE,
                        new Color(60, 20, 40)
                );
            case "SIVA":
                return new TemaBoje(
                        new Color(190, 190, 190),
                        Color.BLACK,
                        Color.WHITE,
                        Color.BLACK,
                        Color.WHITE,
                        Color.BLACK
                );
            case "BEZ":
                return new TemaBoje(
                        new Color(245, 235, 220),
                        new Color(40, 30, 20),
                        new Color(210, 170, 120),
                        new Color(40, 30, 20),
                        Color.WHITE,
                        new Color(40, 30, 20)
                );
            case "CRNA":
            default:
                return new TemaBoje(
                        new Color(25, 25, 25),
                        Color.WHITE,
                        new Color(55, 55, 55),
                        Color.WHITE,
                        new Color(240, 240, 240),
                        new Color(20, 20, 20)
                );
        }
    }

    private static class TemaBoje {
        final Color pozadina;
        final Color tekst;
        final Color dugme;
        final Color tekstDugmeta;
        final Color polje;
        final Color tekstPolja;

        TemaBoje(Color pozadina, Color tekst, Color dugme, Color tekstDugmeta, Color polje, Color tekstPolja) {
            this.pozadina = pozadina;
            this.tekst = tekst;
            this.dugme = dugme;
            this.tekstDugmeta = tekstDugmeta;
            this.polje = polje;
            this.tekstPolja = tekstPolja;
        }
    }
}
