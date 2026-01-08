package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class UnosVode {

    public static final DateTimeFormatter DB_DATUM = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter UI_DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private String id;
    private String korisnickoIme;
    private String datumDb;
    private int mililitri;

    public UnosVode() {}

    public UnosVode(String korisnickoIme, String datumUi, int mililitri) {
        this.korisnickoIme = korisnickoIme;
        setDatumUi(datumUi);
        this.mililitri = mililitri;
    }

    public UnosVode(String id, String korisnickoIme, String datumDb, int mililitri) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.datumDb = datumDb;
        this.mililitri = mililitri;
    }

    public void setDatumUi(String datumUi) {
        String s = datumUi.trim();
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        LocalDate d = LocalDate.parse(s, UI_DATUM);
        this.datumDb = d.format(DB_DATUM);
    }

    public String getDatumUi() {
        LocalDate d = LocalDate.parse(datumDb, DB_DATUM);
        return d.format(UI_DATUM);
    }

    public Document uDokument() {
        Document d = new Document();
        if (id != null) d.append("_id", new ObjectId(id));
        d.append("username", korisnickoIme);
        d.append("datum", datumDb);
        d.append("ml", mililitri);
        return d;
    }

    public static UnosVode izDokumenta(Document d) {
        ObjectId oid = d.getObjectId("_id");
        String id = oid == null ? null : oid.toHexString();

        return new UnosVode(
                id,
                d.getString("username"),
                d.getString("datum"),
                d.getInteger("ml", 0)
        );
    }

    public String getId() { return id; }
    public int getMililitri() { return mililitri; }
}
