package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

public class EvidencijaVode {

    private final MongoCollection<Document> kolekcija;

    public EvidencijaVode() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        this.kolekcija = db.getCollection("water");
    }

    public void dodajUnos(String korisnickoIme, String datumUi, int mililitri) {
        if (mililitri <= 0) throw new IllegalArgumentException("Unesi litre veće od 0");
        String datumDb = uiDatumUdb(datumUi);

        Document postojeci = kolekcija.find(and(eq("username", korisnickoIme), eq("datum", datumDb))).first();
        if (postojeci != null) throw new IllegalStateException("Već postoji unos za ovaj datum");

        UnosVode u = new UnosVode(korisnickoIme, datumUi, mililitri);
        kolekcija.insertOne(u.uDokument());
    }

    public void azurirajUnos(String korisnickoIme, String id, String datumUi, int mililitri) {
        if (mililitri <= 0) throw new IllegalArgumentException("Unesi litre veće od 0");
        String datumDb = uiDatumUdb(datumUi);

        Document duplikat = kolekcija.find(and(
                eq("username", korisnickoIme),
                eq("datum", datumDb),
                ne("_id", new ObjectId(id))
        )).first();

        if (duplikat != null) throw new IllegalStateException("Već postoji unos za ovaj datum");

        Document novi = new Document("datum", datumDb).append("ml", mililitri);

        kolekcija.updateOne(
                and(eq("_id", new ObjectId(id)), eq("username", korisnickoIme)),
                new Document("$set", novi)
        );
    }

    public List<UnosVode> dohvatiSve(String korisnickoIme) {
        List<UnosVode> lista = new ArrayList<>();
        for (Document d : kolekcija.find(eq("username", korisnickoIme)).sort(Sorts.descending("datum"))) {
            lista.add(UnosVode.izDokumenta(d));
        }
        return lista;
    }

    public String generisiStatistikuTekst(String korisnickoIme) {
        List<UnosVode> lista = dohvatiSve(korisnickoIme);
        if (lista.isEmpty()) return "Nema podataka";

        int suma = lista.stream().mapToInt(UnosVode::getMililitri).sum();
        int prosjek = suma / lista.size();

        UnosVode max = lista.stream().max(Comparator.comparingInt(UnosVode::getMililitri)).orElse(null);
        UnosVode min = lista.stream().min(Comparator.comparingInt(UnosVode::getMililitri)).orElse(null);

        int cilj = 2000;
        long danaCilj = lista.stream().filter(u -> u.getMililitri() >= cilj).count();

        return "WATER TRACKER – STATISTIKA\n" +
                "Korisnik: " + korisnickoIme + "\n" +
                "Ukupno dana: " + lista.size() + "\n" +
                "Ukupno popijeno: " + formatL(suma) + "\n" +
                "Prosjek po danu: " + formatL(prosjek) + "\n" +
                "Najviše: " + max.getDatumUi() + " (" + formatL(max.getMililitri()) + ")\n" +
                "Najmanje: " + min.getDatumUi() + " (" + formatL(min.getMililitri()) + ")\n" +
                "Dani sa 2.0L+: " + danaCilj + "\n";
    }

    public int litriUMililitre(double litri) {
        if (litri <= 0) throw new IllegalArgumentException("Unesi litre veće od 0");
        if (litri > 20) throw new IllegalArgumentException("Unos nije realan");
        return (int) Math.round(litri * 1000.0);
    }

    public double mililitriULitre(int ml) {
        return ml / 1000.0;
    }

    public String formatL(int ml) {
        return String.format("%.2f L", mililitriULitre(ml));
    }

    private String uiDatumUdb(String datumUi) {
        String s = datumUi.trim();
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return LocalDate.parse(s, UnosVode.UI_DATUM).format(UnosVode.DB_DATUM);
    }
    public String generisiNotifikacijuTekst(String korisnickoIme) {
        List<UnosVode> lista = dohvatiSve(korisnickoIme);
        if (lista.isEmpty()) return null;

        int suma = 0;
        for (UnosVode u : lista) {
            suma += u.getMililitri();

        }

        int prosjek = suma / lista.size();

        if (prosjek < 2000) {
            return "💧 U prosjeku unosite manje od 2 litre vode dnevno.\n" +
                    "Pokušajte piti više vode tokom dana.";
        } else {
            return "🎉 Čestitamo!\n" +
                    "U prosjeku unosite 2 litre ili više vode dnevno\n" +
                    "Samo nastavite tako!";
        }
    }

}
