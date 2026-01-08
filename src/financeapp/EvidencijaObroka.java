package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.*;

import static com.mongodb.client.model.Filters.*;

public class EvidencijaObroka {

    private final MongoCollection<Document> kolekcija;

    private static final List<String> DANII = Arrays.asList(
            "Ponedjeljak", "Utorak", "Srijeda", "Četvrtak", "Petak", "Subota", "Nedjelja"
    );

    public EvidencijaObroka() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        this.kolekcija = db.getCollection("meal");
    }

    public void dodajUnos(String korisnickoIme, String dan, String jelo) {
        String d = (dan == null) ? "" : dan.trim();
        String j = (jelo == null) ? "" : jelo.trim();
        if (d.isEmpty()) throw new IllegalArgumentException("Odaberi dan");
        if (j.isEmpty()) throw new IllegalArgumentException("Unesi jelo");

        Document postoji = kolekcija.find(and(eq("username", korisnickoIme), eq("dan", d))).first();
        if (postoji != null) throw new IllegalArgumentException("Taj dan već postoji. Koristi Edit.");

        Document doc = new Document("username", korisnickoIme)
                .append("dan", d)
                .append("jelo", j);

        kolekcija.insertOne(doc);
    }
    public void obrisiUnos(String korisnickoIme, String id) {
        kolekcija.deleteOne(and(eq("_id", new ObjectId(id)), eq("username", korisnickoIme)));
    }


    public void azurirajUnos(String korisnickoIme, String id, String dan, String jelo) {
        String d = (dan == null) ? "" : dan.trim();
        String j = (jelo == null) ? "" : jelo.trim();
        if (d.isEmpty()) throw new IllegalArgumentException("Odaberi dan");
        if (j.isEmpty()) throw new IllegalArgumentException("Unesi jelo");

        Document novi = new Document("dan", d).append("jelo", j);

        kolekcija.updateOne(
                and(eq("_id", new ObjectId(id)), eq("username", korisnickoIme)),
                new Document("$set", novi)
        );
    }

    public List<UnosObroka> dohvatiSve(String korisnickoIme) {
        List<UnosObroka> lista = new ArrayList<>();

        for (Document d : kolekcija.find(eq("username", korisnickoIme)).sort(Sorts.ascending("dan"))) {
            String dan = d.getString("dan");
            String jelo = d.getString("jelo");

            if (dan == null || dan.trim().isEmpty()) continue;
            if (jelo == null || jelo.trim().isEmpty()) continue;

            lista.add(UnosObroka.izDokumenta(d));
        }

        lista.sort(Comparator.comparingInt(u -> {
            int idx = DANII.indexOf(u.getDan());
            return (idx < 0) ? 999 : idx;
        }));

        return lista;
    }

    public String generisiStatistikuTekst(String korisnickoIme) {
        List<UnosObroka> lista = dohvatiSve(korisnickoIme);

        Map<String, String> mapa = new LinkedHashMap<>();
        for (String dan : DANII) mapa.put(dan, "-");

        for (UnosObroka u : lista) {
            String dan = u.getDan();
            String jelo = u.getJelo();
            if (dan != null && !dan.trim().isEmpty() && jelo != null && !jelo.trim().isEmpty()) {
                mapa.put(dan, jelo.trim());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("OBROCI – SEDMIČNI JELOVNIK\n");
        sb.append("Korisnik: ").append(korisnickoIme).append("\n");
        sb.append("---------------------------\n");

        for (String dan : DANII) {
            sb.append(dan).append(": ").append(mapa.get(dan)).append("\n");
        }
        return sb.toString().trim();
    }
}
