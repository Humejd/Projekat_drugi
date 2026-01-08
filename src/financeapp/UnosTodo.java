package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class UnosTodo {

    public static final DateTimeFormatter UI_DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter UI_VRIJEME = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DB_ROK = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private String id;
    private String korisnickoIme;
    private String rokDb;
    private boolean hasTime;
    private String zadatak;
    private boolean zavrseno;

    public UnosTodo() {}

    public UnosTodo(String id, String korisnickoIme, String rokDb, boolean hasTime, String zadatak, boolean zavrseno) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.rokDb = rokDb;
        this.hasTime = hasTime;
        this.zadatak = zadatak;
        this.zavrseno = zavrseno;
    }

    public String getRokDatumUi() {
        LocalDateTime dt = getRokDateTime();
        if (dt == null) return "";
        return dt.toLocalDate().format(UI_DATUM);
    }

    public String getRokVrijemeUi() {
        if (!hasTime) return "";
        LocalDateTime dt = getRokDateTime();
        if (dt == null) return "";
        return dt.toLocalTime().format(UI_VRIJEME);
    }

    public LocalDateTime getRokDateTime() {
        if (rokDb == null || rokDb.isBlank()) return null;
        return LocalDateTime.parse(rokDb, DB_ROK);
    }

    public LocalDate getRokDatum() {
        LocalDateTime dt = getRokDateTime();
        return dt == null ? null : dt.toLocalDate();
    }

    public LocalTime getRokVrijemeZaSort() {
        LocalDateTime dt = getRokDateTime();
        if (dt == null) return null;
        return dt.toLocalTime();
    }

    public Document uDokument() {
        Document d = new Document();
        if (id != null) d.append("_id", new ObjectId(id));
        d.append("username", korisnickoIme);
        d.append("rok", rokDb);
        d.append("hasTime", hasTime);
        d.append("zadatak", zadatak);
        d.append("zavrseno", zavrseno);
        return d;
    }

    public static UnosTodo izDokumenta(Document d) {
        ObjectId oid = d.getObjectId("_id");
        String id = oid == null ? null : oid.toHexString();

        String rok = d.getString("rok");
        Boolean ht = d.getBoolean("hasTime", true);

        if (rok == null || rok.isBlank()) {
            String stariDatum = d.getString("datum");
            if (stariDatum != null && !stariDatum.isBlank()) {
                LocalDate dd = LocalDate.parse(stariDatum, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                rok = LocalDateTime.of(dd, LocalTime.of(23, 59)).format(DB_ROK);
                ht = false;
            }
        }

        return new UnosTodo(
                id,
                d.getString("username"),
                rok,
                ht != null && ht,
                d.getString("zadatak"),
                d.getBoolean("zavrseno", false)
        );
    }
    public String getId() { return id; }
    public String getZadatak() { return zadatak; }
    public boolean isZavrseno() { return zavrseno; }
    public boolean isHasTime() { return hasTime; }
    }
