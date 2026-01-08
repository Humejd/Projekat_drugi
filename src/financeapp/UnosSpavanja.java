package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class UnosSpavanja {

    public static final DateTimeFormatter DB_DATUM = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter UI_DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter VRIJEME = DateTimeFormatter.ofPattern("HH:mm");

    private String id;
    private String korisnickoIme;
    private String datumDb;
    private String zaspao;
    private String ustao;
    private int trajanjeMin;

    public UnosSpavanja() {}

    public UnosSpavanja(String korisnickoIme, String datumUi, String zaspao, String ustao, int trajanjeMin) {
        this.korisnickoIme = korisnickoIme;
        setDatumUi(datumUi);
        this.zaspao = zaspao;
        this.ustao = ustao;
        this.trajanjeMin = trajanjeMin;
    }

    public UnosSpavanja(String id, String korisnickoIme, String datumDb, String zaspao, String ustao, int trajanjeMin) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.datumDb = datumDb;
        this.zaspao = zaspao;
        this.ustao = ustao;
        this.trajanjeMin = trajanjeMin;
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

    public LocalDate getDatumKaoLocalDate() {
        return LocalDate.parse(datumDb, DB_DATUM);
    }

    public String getTrajanjeTekst() {
        int h = trajanjeMin / 60;
        int m = trajanjeMin % 60;
        return h + "h " + m + "m";
    }

    public Document uDokument() {
        Document d = new Document();
        if (id != null) d.append("_id", new ObjectId(id));
        d.append("username", korisnickoIme);
        d.append("datum", datumDb);
        d.append("zaspao", zaspao);
        d.append("ustao", ustao);
        d.append("trajanjeMin", trajanjeMin);
        return d;
    }

    public static UnosSpavanja izDokumenta(Document d) {
        ObjectId oid = d.getObjectId("_id");
        String id = oid == null ? null : oid.toHexString();

        return new UnosSpavanja(
                id,
                d.getString("username"),
                d.getString("datum"),
                d.getString("zaspao"),
                d.getString("ustao"),
                d.getInteger("trajanjeMin", 0)
        );
    }

    public String getId() { return id; }
    public String getZaspao() { return zaspao; }
    public String getUstao() { return ustao; }
    public int getTrajanjeMin() { return trajanjeMin; }
}
