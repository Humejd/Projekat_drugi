package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

public class EvidencijaTodo {

    private final MongoCollection<Document> kolekcija;

    public EvidencijaTodo() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        this.kolekcija = db.getCollection("todo");
    }

    public void dodajUnos(String korisnickoIme, String rokDatumUi, String rokVrijemeUi, String zadatak) {
        String t = (zadatak == null) ? "" : zadatak.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Unesi zadatak");

        if (rokDatumUi == null || rokDatumUi.trim().isEmpty()) throw new IllegalArgumentException("Unesi rok datum");

        RokInfo rok = uiRokUinfo(rokDatumUi, rokVrijemeUi);

        Document d = new Document("username", korisnickoIme)
                .append("rok", rok.rokDb)
                .append("hasTime", rok.hasTime)
                .append("zadatak", t)
                .append("zavrseno", false);

        kolekcija.insertOne(d);
    }

    public void azurirajUnos(String korisnickoIme, String id, String rokDatumUi, String rokVrijemeUi, String zadatak, boolean zavrseno) {
        String t = (zadatak == null) ? "" : zadatak.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Unesi zadatak");

        if (rokDatumUi == null || rokDatumUi.trim().isEmpty()) throw new IllegalArgumentException("Unesi rok datum");

        RokInfo rok = uiRokUinfo(rokDatumUi, rokVrijemeUi);

        Document novi = new Document("rok", rok.rokDb)
                .append("hasTime", rok.hasTime)
                .append("zadatak", t)
                .append("zavrseno", zavrseno);

        kolekcija.updateOne(
                and(eq("_id", new ObjectId(id)), eq("username", korisnickoIme)),
                new Document("$set", novi)
        );
    }

    public void promijeniStatus(String korisnickoIme, String id, boolean zavrseno) {
        kolekcija.updateOne(
                and(eq("_id", new ObjectId(id)), eq("username", korisnickoIme)),
                new Document("$set", new Document("zavrseno", zavrseno))
        );
    }

    public List<UnosTodo> dohvatiSveNezavrseneSortirano(String korisnickoIme) {
        List<UnosTodo> lista = new ArrayList<>();
        for (Document d : kolekcija.find(and(eq("username", korisnickoIme), ne("zavrseno", true)))) {
            lista.add(UnosTodo.izDokumenta(d));
        }

        lista.sort(Comparator
                .comparing(UnosTodo::getRokDatum, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing((UnosTodo u) -> u.isHasTime() ? 0 : 1)
                .thenComparing(UnosTodo::getRokVrijemeZaSort, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(UnosTodo::getId, Comparator.nullsLast(Comparator.naturalOrder()))
        );

        return lista;
    }

    public List<UnosTodo> dohvatiSve(String korisnickoIme) {
        List<UnosTodo> lista = new ArrayList<>();
        for (Document d : kolekcija.find(eq("username", korisnickoIme))) {
            lista.add(UnosTodo.izDokumenta(d));
        }
        return lista;
    }

    public String generisiStatistikuTekst(String korisnickoIme) {
        List<UnosTodo> lista = dohvatiSve(korisnickoIme);
        if (lista.isEmpty()) return "Nema podataka";

        long zavrseno = lista.stream().filter(UnosTodo::isZavrseno).count();
        long ukupno = lista.size();
        long nezavrseno = ukupno - zavrseno;

        LocalDateTime sada = LocalDateTime.now();
        long zakasnili = lista.stream()
                .filter(u -> !u.isZavrseno())
                .filter(u -> {
                    LocalDateTime rok = u.getRokDateTime();
                    return rok != null && rok.isBefore(sada);
                })
                .count();

        int procenat = (int) Math.round((zavrseno * 100.0) / ukupno);

        return "TODO TRACKER – STATISTIKA\n" +
                "Korisnik: " + korisnickoIme + "\n" +
                "Ukupno zadataka: " + ukupno + "\n" +
                "Završeno: " + zavrseno + "\n" +
                "Nezavršeno: " + nezavrseno + "\n" +
                "Zakasnili rokovi: " + zakasnili + "\n" +
                "Procenat završetka: " + procenat + "%";
    }

    private RokInfo uiRokUinfo(String rokDatumUi, String rokVrijemeUi) {
        String d = rokDatumUi.trim();
        if (d.endsWith(".")) d = d.substring(0, d.length() - 1);
        LocalDate datum = LocalDate.parse(d, UnosTodo.UI_DATUM);

        String t = rokVrijemeUi == null ? "" : rokVrijemeUi.trim();
        boolean hasTime = !t.isEmpty();

        LocalTime vrijeme = hasTime ? LocalTime.parse(t, UnosTodo.UI_VRIJEME) : LocalTime.of(23, 59);

        String rokDb = LocalDateTime.of(datum, vrijeme).format(UnosTodo.DB_ROK);
        return new RokInfo(rokDb, hasTime);
    }

    private static class RokInfo {
        final String rokDb;
        final boolean hasTime;
        RokInfo(String rokDb, boolean hasTime) {
            this.rokDb = rokDb;
            this.hasTime = hasTime;
        }
    }
}
