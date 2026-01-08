                                              Praćenje ličnih finansija

Life Management System

Life Management System je desktop aplikacija razvijena u programskom jeziku Java koristeći Swing GUI i MongoDB bazu podataka. Aplikacija je namijenjena za praćenje svakodnevnih životnih navika kroz više različitih trackera. Sistem je višekorisnički, a svaki korisnik ima svoje podatke i podešavanja.

Funkcionalnosti
Prijava i registracija

Registracija korisnika omogućava unos korisničkog imena, sigurne lozinke (hash + salt) i izbor teme aplikacije. Prijava omogućava pristup postojećim korisnicima, a svi podaci su odvojeni po korisniku u bazi.

Glavni meni

Glavni meni sadrži opcije: lični podaci, Finance Tracker, Sleep Tracker, Meal Tracker, Water Tracker, To-Do Tracker, Workout Tracker (placeholder) i odjavu.

Trackeri
Finance Tracker

Omogućava dodavanje, izmjenu i brisanje transakcija, evidenciju prihoda i rashoda, kategorizaciju troškova, automatski izračun ukupnih prihoda, rashoda i salda, te export finansijskog izvještaja u PDF.

Sleep Tracker

Omogućava unos datuma i vremena spavanja, automatski izračun trajanja sna, prikaz statistike (najkraći san, najduži san i prosjek). Pri ulasku u tracker prikazuje se notifikacija u zavisnosti od prosječnog sna. Podaci se mogu eksportovati u PDF.

Meal Tracker

Služi za vođenje sedmičnog jelovnika po danima. Unosi su u potpunosti korisnički, mogu se mijenjati i brisati. Statistika i export u PDF bazirani su na stvarnim unosima. Prilikom ulaska u tracker prikazuje se motivaciona poruka.

Water Tracker

Omogućava unos količine popijene vode po danu u mililitrima. Sistem računa prosječnu dnevnu količinu i pri ulasku prikazuje notifikaciju u zavisnosti od rezultata. Statistika se može eksportovati u PDF.

To-Do Tracker

Omogućava evidenciju zadataka sa osnovnim upravljanjem. Pri ulasku u tracker prikazuje se motivaciona poruka.

Workout Tracker

Workout Tracker je trenutno placeholder. Dostupan je u glavnom meniju, a klik na njega prikazuje poruku da je funkcionalnost u izradi.

Teme

Korisnik prilikom registracije bira temu aplikacije koja se primjenjuje na cijeli interfejs. Dostupne su crna, plava, crvena, zelena, roza, siva i neutralna tema.

Tehnologije

Java, Swing, MongoDB, MongoDB Java Driver, Apache PDFBox i IntelliJ IDEA.

Struktura projekta

Projekat je organizovan u logičke cjeline koje obuhvataju korisnički interfejs, poslovnu logiku i modele podataka. Svaki tracker ima svoju logiku, UI i kolekciju u bazi podataka.

Pokretanje aplikacije

Potrebno je pokrenuti MongoDB, otvoriti projekat u IntelliJ IDEA, provjeriti konekciju u klasi MongoDBConnection i pokrenuti aplikaciju iz klase Prijava.

Pokretanje
1.	Startati MongoDB server
2.	Otvoriti projekat u IntelliJ IDEA
3.	Pokrenuti Main.java

