package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

public class EvidencijaSpavanja {

    private final MongoCollection<Document> kolekcija;
    private static final int MIN_TRAJANJE_MIN = 60;
    private static final int MAX_TRAJANJE_MIN = 1200;
    private static final int CILJ_MIN = 8 * 60;

    public EvidencijaSpavanja() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        this.kolekcija = db.getCollection("sleep");
    }

    public void dodajUnos(String korisnickoIme, String datumUi, String zaspao, String ustao) {
        String datumDb = uiDatumUdb(datumUi);
        if (postojiUnosZaDatum(korisnickoIme, datumDb, null)) {
            throw new IllegalStateException("Već postoji unos za ovaj datum");
        }
        int trajanjeMin = izracunajTrajanjeMin(zaspao, ustao);
        UnosSpavanja u = new UnosSpavanja(korisnickoIme, datumUi, zaspao, ustao, trajanjeMin);
        kolekcija.insertOne(u.uDokument());
    }

    public void azurirajUnos(String korisnickoIme, String id, String datumUi, String zaspao, String ustao) {
        String datumDb = uiDatumUdb(datumUi);
        if (postojiUnosZaDatum(korisnickoIme, datumDb, id)) {
            throw new IllegalStateException("Već postoji unos za ovaj datum");
        }
        int trajanjeMin = izracunajTrajanjeMin(zaspao, ustao);

        Document novi = new Document("datum", datumDb)
                .append("zaspao", zaspao)
                .append("ustao", ustao)
                .append("trajanjeMin", trajanjeMin);

        kolekcija.updateOne(
                and(eq("_id", new ObjectId(id)), eq("username", korisnickoIme)),
                new Document("$set", novi)
        );
    }

    public List<UnosSpavanja> dohvatiSve(String korisnickoIme) {
        List<UnosSpavanja> lista = new ArrayList<>();
        for (Document d : kolekcija.find(eq("username", korisnickoIme)).sort(Sorts.descending("datum"))) {
            lista.add(UnosSpavanja.izDokumenta(d));
        }
        return lista;
    }

    public String generisiStatistikuTekst(String korisnickoIme) {
        List<UnosSpavanja> lista = dohvatiSve(korisnickoIme);
        if (lista.isEmpty()) return "Nema podataka";

        UnosSpavanja max = lista.stream().max(Comparator.comparingInt(UnosSpavanja::getTrajanjeMin)).orElse(null);
        UnosSpavanja min = lista.stream().min(Comparator.comparingInt(UnosSpavanja::getTrajanjeMin)).orElse(null);
        int suma = lista.stream().mapToInt(UnosSpavanja::getTrajanjeMin).sum();
        int prosjek = suma / lista.size();

        return "SLEEP TRACKER – STATISTIKA\n" +
                "Korisnik: " + korisnickoIme + "\n" +
                "Najviše spavao: " + max.getDatumUi() + " (" + max.getTrajanjeTekst() + ")\n" +
                "Najmanje spavao: " + min.getDatumUi() + " (" + min.getTrajanjeTekst() + ")\n" +
                "Prosjek: " + formatMinute(prosjek);
    }

    public String generisiNotifikacijuTekst(String korisnickoIme) {
        List<UnosSpavanja> lista = dohvatiSve(korisnickoIme);
        if (lista.isEmpty()) return null;

        int suma = lista.stream().mapToInt(UnosSpavanja::getTrajanjeMin).sum();
        int prosjek = suma / lista.size();

        if (prosjek < CILJ_MIN) {
            return "⚠️ U prosjeku spavate manje od 8 sati.\n" +
                    "Prosjek: " + formatMinute(prosjek) + "\n" +
                    "Pokušajte spavati više.";
        } else {
            return "🎉 Čestitamo! U prosjeku spavate dovoljno.\n" +
                    "Prosjek: " + formatMinute(prosjek);
        }
    }

    public int izracunajTrajanjeMin(String zaspao, String ustao) {
        LocalTime tZ = LocalTime.parse(zaspao.trim(), UnosSpavanja.VRIJEME);
        LocalTime tU = LocalTime.parse(ustao.trim(), UnosSpavanja.VRIJEME);

        int start = tZ.getHour() * 60 + tZ.getMinute();
        int end = tU.getHour() * 60 + tU.getMinute();
        if (end <= start) end += 1440;

        int min = end - start;
        if (min < MIN_TRAJANJE_MIN || min > MAX_TRAJANJE_MIN) {
            throw new IllegalArgumentException("Trajanje sna nije realno");
        }
        return min;
    }

    private boolean postojiUnosZaDatum(String korisnickoIme, String datumDb, String excludeId) {
        Document d;
        if (excludeId == null) {
            d = kolekcija.find(and(eq("username", korisnickoIme), eq("datum", datumDb))).first();
        } else {
            d = kolekcija.find(and(eq("username", korisnickoIme), eq("datum", datumDb), ne("_id", new ObjectId(excludeId)))).first();
        }
        return d != null;
    }

    private String uiDatumUdb(String datumUi) {
        String s = datumUi.trim();
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return LocalDate.parse(s, UnosSpavanja.UI_DATUM).format(UnosSpavanja.DB_DATUM);
    }

    private String formatMinute(int m) {
        return (m / 60) + "h " + (m % 60) + "m";
    }
}
