package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

public class UnosObroka {

    private String id;
    private String korisnickoIme;
    private String dan;
    private String jelo;

    public UnosObroka() {}

    public UnosObroka(String id, String korisnickoIme, String dan, String jelo) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.dan = dan;
        this.jelo = jelo;
    }

    public Document uDokument() {
        Document d = new Document();
        if (id != null) d.append("_id", new ObjectId(id));
        d.append("username", korisnickoIme);
        d.append("dan", dan);
        d.append("jelo", jelo);
        return d;
    }

    public static UnosObroka izDokumenta(Document d) {
        ObjectId oid = d.getObjectId("_id");
        String id = oid == null ? null : oid.toHexString();

        return new UnosObroka(
                id,
                d.getString("username"),
                d.getString("dan"),
                d.getString("jelo")
        );
    }

    public String getId() { return id; }
    public String getDan() { return dan; }
    public String getJelo() { return jelo; }
}
