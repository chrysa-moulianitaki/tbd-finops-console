# FinOps Cost Console

Εργασία για το μάθημα Τεχνολογία Βάσεων Δεδομένων (1743).

Εφαρμογή Java με Swing και Hibernate 6.6 πάνω σε PostgreSQL. Διαβάζει τα δεδομένα χρέωσης cloud μιας εταιρείας, σε μορφή FOCUS (AWS, Azure, Oracle Cloud). Αντιστοιχίζει κάθε χρέωση στην ομάδα της εταιρείας που την προκάλεσε και τη συγκρίνει με το μηνιαίο budget της ομάδας, για να φαίνεται ποια ξεπερνά τον προϋπολογισμό.

Ο χρήστης μπορεί να καταχωρεί διάφορες συστάσεις εξοικονόμησης, να τις αναλαμβάνει και να αποφασίζει ποιες θα εφαρμοστούν. Η εφαρμογή εμποδίζει δύο χρήστες να αναλάβουν την ίδια σύσταση ταυτόχρονα.

## Τι χρειάζεται

- JDK 17+
- Maven 
- PostgreSQL 11+ (η εργασία τρέχει στον dblabs του τμήματος με OpenVPN)

## Εγκατάσταση

1. Τρέξε τα scripts του φακέλου `sql/` με τη σειρά της αρίθμησης. Ανάμεσα στο `01` και στο `02` φόρτωσε το CSV στο `stg_focus`:
   ```
   \copy stg_focus FROM 'focus_sample_100000.csv' WITH (FORMAT csv, HEADER true, NULL 'NULL')
   ```
   Στο pgAdmin: Import/Export Data, Header ON, NULL Strings `NULL`.
2. Αντέγραψε το `db.properties.example` σε `db.properties` και συμπλήρωσε URL, όνομα χρήστη και κωδικό. 

## Εκτέλεση

Άνοιξε τον φάκελο στο IntelliJ ως Maven project και τρέξε το `gr.ihu.finops.ui.App`.

## Δεδομένα

FOCUS Sample Data (FOCUS 1.0, `focus_sample_100000.csv`), FinOps Foundation,
https://github.com/FinOps-Open-Cost-and-Usage-Spec/FOCUS-Sample-Data, άδεια CC BY 4.0.

Οι ομάδες, η αντιστοίχιση λογαριασμών σε ομάδες και οι συστάσεις εξοικονόμησης (`03_seed.sql`) είναι δεδομένα δοκιμής που φτιάχτηκαν για την εργασία. Οι συστάσεις αφορούν τους 30 ακριβότερους πόρους, με υποθετική εξοικονόμηση 20% του κόστους τους. 