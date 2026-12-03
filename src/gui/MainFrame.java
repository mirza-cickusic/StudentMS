// Ovdje određujemo da ova klasa pripada paketu gui.
package gui;

// Uvozimo klasu Student koja predstavlja jednog studenta.
import models.Student;

// Uvozimo klasu koja komunicira sa MongoDB bazom.
import repository.StudentRepository;

// Uvozimo Swing komponente za izradu grafičkog interfejsa.
import javax.swing.*;

// Uvozimo model koji koristimo za prikaz podataka u tabeli.
import javax.swing.table.DefaultTableModel;

// Uvozimo AWT klase za raspored elemenata, boje i fontove.
import java.awt.*;

// Uvozimo ArrayList za čuvanje liste studenata.
import java.util.ArrayList;

// Uvozimo HashMap za čuvanje predmeta i ocjena.
import java.util.HashMap;

// Uvozimo List za rad sa listama.
import java.util.List;

// Uvozimo Map za čuvanje podataka u obliku ključ i vrijednost.
import java.util.Map;

// Kreiramo glavni prozor aplikacije koji nasljeđuje JFrame.
public class MainFrame extends JFrame {

    // Kreiramo vezu sa klasom koja radi sa bazom podataka.
    private final StudentRepository repository;

    // Ova tabela služi za prikaz studenata.
    private JTable studentTable;

    // Ovaj model određuje podatke koji se prikazuju u tabeli.
    private DefaultTableModel tableModel;

    // Polje koje koristimo za unos teksta prilikom pretrage.
    private JTextField searchField;

    // Oznaka na kojoj prikazujemo ukupan broj studenata.
    private JLabel totalStudentsLabel;

    // Oznaka na kojoj prikazujemo prosječnu ocjenu.
    private JLabel averageLabel;

    // Lista u kojoj čuvamo sve studente iz baze.
    private List<Student> allStudents = new ArrayList<>();

    // Lista u kojoj čuvamo studente koji odgovaraju pretrazi.
    private List<Student> visibleStudents = new ArrayList<>();

    // Definišemo tamnoplavu boju koju koristimo u aplikaciji.
    private final Color NAVY = new Color(25, 35, 65);

    // Definišemo svijetlu boju pozadine aplikacije.
    private final Color BACKGROUND = new Color(245, 247, 251);

    // Definišemo plavu boju za dugmad.
    private final Color BLUE = new Color(55, 105, 220);

    // Konstruktor koji se izvršava prilikom pokretanja glavnog prozora.
    public MainFrame() {

        // Kreiramo objekat koji omogućava pristup studentima u bazi.
        repository = new StudentRepository();

        // Postavljamo naziv prozora aplikacije.
        setTitle("Studentski prosjek ocjena");

        // Određujemo početnu širinu i visinu prozora.
        setSize(1150, 720);

        // Određujemo najmanju veličinu prozora.
        setMinimumSize(new Dimension(950, 600));

        // Određujemo da se aplikacija zatvori kada zatvorimo prozor.
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Postavljamo prozor na sredinu ekrana.
        setLocationRelativeTo(null);

        // Određujemo osnovni raspored elemenata u prozoru.
        setLayout(new BorderLayout());

        // Dodajemo bočni meni na lijevu stranu prozora.
        add(createSidebar(), BorderLayout.WEST);

        // Dodajemo glavni sadržaj na sredinu prozora.
        add(createMainContent(), BorderLayout.CENTER);

        // Učitavamo studente iz baze podataka.
        loadStudents();
    }

    // Metoda koja pravi bočni meni aplikacije.
    private JPanel createSidebar() {

        // Kreiramo panel koji će sadržavati bočni meni.
        JPanel sidebar = new JPanel();

        // Postavljamo tamnoplavu pozadinu bočnog menija.
        sidebar.setBackground(NAVY);

        // Određujemo širinu bočnog menija.
        sidebar.setPreferredSize(new Dimension(220, 0));

        // Postavljamo elemente jedan ispod drugog.
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Dodajemo prostor oko sadržaja menija.
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));

        // Kreiramo naslov koji se prikazuje u bočnom meniju.
        JLabel logo = new JLabel("STUDENT");

        // Postavljamo bijelu boju naslova.
        logo.setForeground(Color.WHITE);

        // Određujemo font, debljinu i veličinu naslova.
        logo.setFont(new Font("Arial", Font.BOLD, 25));

        // Kreiramo tekst koji opisuje aplikaciju.
        JLabel subtitle = new JLabel("Sistem prosjeka ocjena");

        // Postavljamo boju teksta ispod naslova.
        subtitle.setForeground(new Color(180, 190, 215));

        // Određujemo font i veličinu podnaslova.
        subtitle.setFont(new Font("Arial", Font.PLAIN, 10));

        // Dodajemo naslov u bočni meni.
        sidebar.add(logo);

        // Dodajemo mali razmak ispod naslova.
        sidebar.add(Box.createVerticalStrut(5));

        // Dodajemo podnaslov u bočni meni.
        sidebar.add(subtitle);

        // Dodajemo veći razmak ispod podnaslova.
        sidebar.add(Box.createVerticalStrut(55));

        // Dodajemo oznaku za studentsku ploču.
        sidebar.add(createSidebarLabel("Studentska ploča"));

        // Dodajemo razmak između oznaka.
        sidebar.add(Box.createVerticalStrut(20));

        // Dodajemo oznaku za studentsku evidenciju.
        sidebar.add(createSidebarLabel("Studentska evidencija"));

        // Ovaj dio zauzima preostali prostor u meniju.
        sidebar.add(Box.createVerticalGlue());

        // Kreiramo tekst koji se prikazuje na dnu menija.
        JLabel footer = new JLabel("Student System v1.0");

        // Postavljamo boju teksta na dnu menija.
        footer.setForeground(new Color(160, 170, 195));

        // Određujemo font i veličinu teksta.
        footer.setFont(new Font("Arial", Font.PLAIN, 11));

        // Dodajemo tekst na dno bočnog menija.
        sidebar.add(footer);

        // Vraćamo napravljeni bočni meni.
        return sidebar;
    }

    // Metoda koja pravi pojedinačne oznake u bočnom meniju.
    private JLabel createSidebarLabel(String text) {

        // Kreiramo oznaku i dodajemo razmak ispred teksta.
        JLabel label = new JLabel("   " + text);

        // Postavljamo bijelu boju teksta.
        label.setForeground(Color.WHITE);

        // Određujemo font i veličinu teksta.
        label.setFont(new Font("Arial", Font.PLAIN, 15));

        // Određujemo maksimalnu veličinu oznake.
        label.setMaximumSize(new Dimension(200, 40));

        // Vraćamo napravljenu oznaku.
        return label;
    }

    // Metoda koja pravi glavni dio aplikacije.
    private JPanel createMainContent() {

        // Kreiramo panel sa rasporedom koji odvaja gornji i srednji dio.
        JPanel content = new JPanel(new BorderLayout(0, 25));

        // Postavljamo boju pozadine glavnog dijela.
        content.setBackground(BACKGROUND);

        // Dodajemo prostor oko sadržaja.
        content.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        // Kreiramo panel za naslov i opis aplikacije.
        JPanel topPanel = new JPanel(new BorderLayout());

        // Uklanjamo posebnu pozadinu ovog panela.
        topPanel.setOpaque(false);

        // Kreiramo panel koji će sadržavati naslov i opis.
        JPanel heading = new JPanel();

        // Uklanjamo pozadinu panela.
        heading.setOpaque(false);

        // Postavljamo elemente jedan ispod drugog.
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        // Kreiramo glavni naslov aplikacije.
        JLabel title = new JLabel("Studentska ploča");

        // Postavljamo veličinu i debljinu naslova.
        title.setFont(new Font("Arial", Font.BOLD, 29));

        // Postavljamo tamnoplavu boju naslova.
        title.setForeground(NAVY);

        // Kreiramo opis glavnog dijela aplikacije.
        JLabel description = new JLabel(
                "Upravljanje studentima i akademskom evidencijom"
        );

        // Određujemo font i veličinu opisa.
        description.setFont(new Font("Arial", Font.PLAIN, 13));

        // Postavljamo sivu boju opisa.
        description.setForeground(Color.GRAY);

        // Dodajemo naslov u panel.
        heading.add(title);

        // Dodajemo mali razmak između naslova i opisa.
        heading.add(Box.createVerticalStrut(6));

        // Dodajemo opis ispod naslova.
        heading.add(description);

        // Postavljamo naslov i opis na lijevu stranu gornjeg panela.
        topPanel.add(heading, BorderLayout.WEST);

        // Kreiramo panel koji sadrži kartice i tabelu studenata.
        JPanel center = new JPanel(new BorderLayout(0, 20));

        // Uklanjamo posebnu pozadinu ovog panela.
        center.setOpaque(false);

        // Dodajemo kartice sa statistikom na gornji dio.
        center.add(createCards(), BorderLayout.NORTH);

        // Dodajemo panel sa tabelom studenata u sredinu.
        center.add(createStudentPanel(), BorderLayout.CENTER);

        // Dodajemo gornji panel u glavni sadržaj.
        content.add(topPanel, BorderLayout.NORTH);

        // Dodajemo centralni panel u glavni sadržaj.
        content.add(center, BorderLayout.CENTER);

        // Vraćamo kompletan glavni sadržaj aplikacije.
        return content;
    }

    // Metoda koja pravi kartice sa osnovnim informacijama.
    private JPanel createCards() {

        // Kreiramo panel sa dvije kartice u jednom redu.
        JPanel cards = new JPanel(new GridLayout(1, 2, 20, 0));

        // Uklanjamo posebnu pozadinu panela.
        cards.setOpaque(false);

        // Postavljamo početnu vrijednost broja studenata na nulu.
        totalStudentsLabel = new JLabel("0");

        // Postavljamo početnu prosječnu ocjenu na nulu.
        averageLabel = new JLabel("0.00");

        // Dodajemo karticu koja prikazuje broj svih studenata.
        cards.add(createCard("Svi studenti", totalStudentsLabel));

        // Dodajemo karticu koja prikazuje prosječnu ocjenu.
        cards.add(createCard("Prosječna ocjena", averageLabel));

        // Vraćamo panel sa obje kartice.
        return cards;
    }

    // Metoda koja pravi jednu karticu sa naslovom i vrijednošću.
    private JPanel createCard(String title, JLabel value) {

        // Kreiramo panel koji predstavlja jednu karticu.
        JPanel card = new JPanel();

        // Postavljamo bijelu pozadinu kartice.
        card.setBackground(Color.WHITE);

        // Postavljamo elemente jedan ispod drugog.
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Dodajemo ivicu i prostor unutar kartice.
        card.setBorder(BorderFactory.createCompoundBorder(

                // Postavljamo tanku ivicu oko kartice.
                BorderFactory.createLineBorder(
                        new Color(230, 233, 240)
                ),

                // Dodajemo prostor između ivice i sadržaja.
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        // Kreiramo naslov kartice.
        JLabel heading = new JLabel(title);

        // Postavljamo sivu boju naslova kartice.
        heading.setForeground(Color.GRAY);

        // Određujemo font i veličinu naslova.
        heading.setFont(new Font("Arial", Font.BOLD, 12));

        // Postavljamo tamnoplavu boju prikazane vrijednosti.
        value.setForeground(NAVY);

        // Određujemo veličinu i debljinu prikazane vrijednosti.
        value.setFont(new Font("Arial", Font.BOLD, 30));

        // Dodajemo naslov u karticu.
        card.add(heading);

        // Dodajemo razmak između naslova i vrijednosti.
        card.add(Box.createVerticalStrut(12));

        // Dodajemo vrijednost u karticu.
        card.add(value);

        // Vraćamo napravljenu karticu.
        return card;
    }

    // Metoda koja pravi panel za prikaz i upravljanje studentima.
    private JPanel createStudentPanel() {

        // Kreiramo panel sa rasporedom za zaglavlje, tabelu i dugmad.
        JPanel panel = new JPanel(new BorderLayout(0, 15));

        // Postavljamo bijelu pozadinu panela.
        panel.setBackground(Color.WHITE);

        // Dodajemo ivicu i prostor oko sadržaja.
        panel.setBorder(BorderFactory.createCompoundBorder(

                // Postavljamo tanku ivicu oko panela.
                BorderFactory.createLineBorder(
                        new Color(230, 233, 240)
                ),

                // Dodajemo prostor unutar panela.
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Kreiramo zaglavlje panela.
        JPanel header = new JPanel(new BorderLayout());

        // Uklanjamo posebnu pozadinu zaglavlja.
        header.setOpaque(false);

        // Kreiramo naslov dijela u kojem se nalaze studenti.
        JLabel heading = new JLabel("Studentski direktorij");

        // Određujemo font i veličinu naslova.
        heading.setFont(new Font("Arial", Font.BOLD, 19));

        // Postavljamo tamnoplavu boju naslova.
        heading.setForeground(NAVY);

        // Kreiramo polje u koje unosimo tekst za pretragu.
        searchField = new JTextField(18);

        // Određujemo font polja za pretragu.
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));

        // Određujemo širinu i visinu polja za pretragu.
        searchField.setPreferredSize(new Dimension(200, 35));

        // Pokrećemo pretragu kada korisnik pritisne Enter.
        searchField.addActionListener(e -> filterStudents());

        // Kreiramo panel u kojem se nalaze oznaka i polje za pretragu.
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // Uklanjamo posebnu pozadinu panela za pretragu.
        searchPanel.setOpaque(false);

        // Dodajemo tekst koji označava polje za pretragu.
        searchPanel.add(new JLabel("Pretraga:"));

        // Dodajemo polje za unos teksta.
        searchPanel.add(searchField);

        // Postavljamo naslov na lijevu stranu zaglavlja.
        header.add(heading, BorderLayout.WEST);

        // Postavljamo pretragu na desnu stranu zaglavlja.
        header.add(searchPanel, BorderLayout.EAST);

        // Definišemo nazive kolona koje će se prikazivati u tabeli.
        String[] columns = {
                "Ime", "Prezime", "Email", "Godina", "Prosjek"
        };

        // Kreiramo model tabele i određujemo da ćelije nisu za uređivanje.
        tableModel = new DefaultTableModel(columns, 0) {

            // Provjeravamo da li korisnik može mijenjati sadržaj ćelije.
            @Override
            public boolean isCellEditable(int row, int column) {

                // Vraćamo false kako podaci u tabeli ne bi mogli biti mijenjani direktno.
                return false;
            }
        };

        // Kreiramo tabelu koja koristi prethodno definisani model.
        studentTable = new JTable(tableModel);

        // Određujemo visinu svakog reda u tabeli.
        studentTable.setRowHeight(35);

        // Postavljamo font teksta u tabeli.
        studentTable.setFont(new Font("Arial", Font.PLAIN, 13));

        // Postavljamo font zaglavlja tabele.
        studentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        // Postavljamo boju pozadine zaglavlja tabele.
        studentTable.getTableHeader().setBackground(
                new Color(240, 243, 249)
        );

        // Kreiramo prostor koji omogućava pomjeranje tabele.
        JScrollPane scrollPane = new JScrollPane(studentTable);

        // Postavljamo ivicu oko prostora u kojem se nalazi tabela.
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(235, 237, 242)
        ));

        // Kreiramo panel u kojem će se nalaziti dugmad.
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // Uklanjamo posebnu pozadinu panela sa dugmadima.
        buttons.setOpaque(false);

        // Kreiramo dugme za dodavanje novog studenta.
        JButton addButton = createButton("Dodaj studenta", BLUE);

        // Kreiramo dugme za uređivanje podataka studenta.
        JButton editButton = createButton(
                "Uredi", new Color(90, 100, 120)
        );

        // Kreiramo dugme za brisanje studenta.
        JButton deleteButton = createButton(
                "Izbriši", new Color(200, 65, 75)
        );

        // Kreiramo dugme za ponovno učitavanje podataka.
        JButton refreshButton = createButton("Osvježi", NAVY);

        // Povezujemo dugme za dodavanje sa metodom addStudent.
        addButton.addActionListener(e -> addStudent());

        // Povezujemo dugme za uređivanje sa metodom editStudent.
        editButton.addActionListener(e -> editStudent());

        // Povezujemo dugme za brisanje sa metodom deleteStudent.
        deleteButton.addActionListener(e -> deleteStudent());

        // Povezujemo dugme za osvježavanje sa metodom loadStudents.
        refreshButton.addActionListener(e -> loadStudents());

        // Dodajemo dugme za osvježavanje u panel.
        buttons.add(refreshButton);

        // Dodajemo dugme za brisanje u panel.
        buttons.add(deleteButton);

        // Dodajemo dugme za uređivanje u panel.
        buttons.add(editButton);

        // Dodajemo dugme za dodavanje u panel.
        buttons.add(addButton);

        // Postavljamo zaglavlje na gornji dio panela.
        panel.add(header, BorderLayout.NORTH);

        // Postavljamo tabelu na sredinu panela.
        panel.add(scrollPane, BorderLayout.CENTER);

        // Postavljamo dugmad na donji dio panela.
        panel.add(buttons, BorderLayout.SOUTH);

        // Vraćamo kompletan panel za upravljanje studentima.
        return panel;
    }

    // Metoda koja pravi dugmad sa određenim tekstom i bojom.
    private JButton createButton(String text, Color color) {

        // Kreiramo dugme sa tekstom koji smo poslali metodi.
        JButton button = new JButton(text);

        // Postavljamo boju pozadine dugmeta.
        button.setBackground(color);

        // Postavljamo bijelu boju teksta na dugmetu.
        button.setForeground(Color.WHITE);

        // Uklanjamo okvir koji se pojavljuje kada je dugme označeno.
        button.setFocusPainted(false);

        // Uklanjamo dodatnu ivicu dugmeta.
        button.setBorderPainted(false);

        // Postavljamo font i veličinu teksta na dugmetu.
        button.setFont(new Font("Arial", Font.BOLD, 12));

        // Određujemo veličinu dugmeta.
        button.setPreferredSize(new Dimension(115, 36));

        // Mijenjamo pokazivač miša kada pređe preko dugmeta.
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Vraćamo napravljeno dugme.
        return button;
    }

    // Metoda koja učitava studente iz baze podataka.
    private void loadStudents() {

        // Pokrećemo dio koda u kojem može doći do greške.
        try {

            // Učitavamo sve studente iz baze i smještamo ih u listu.
            allStudents = repository.getAllStudents();

            // Pozivamo metodu koja prikazuje i filtrira studente.
            filterStudents();

            // Ako dođe do greške prilikom učitavanja, ulazimo u ovaj dio.
        } catch (Exception e) {

            // Prikazujemo poruku sa informacijama o nastaloj grešci.
            showError("Unable to load students: " + e.getMessage());
        }
    }

    // Metoda koja pretražuje studente i prikazuje odgovarajuće rezultate.
    private void filterStudents() {

        // Uzimamo tekst iz polja za pretragu, uklanjamo razmake i pretvaramo ga u mala slova.
        String query = searchField.getText().trim().toLowerCase();

        // Brišemo prethodne rezultate pretrage.
        visibleStudents.clear();

        // Brišemo sve postojeće redove iz tabele.
        tableModel.setRowCount(0);

        // Prolazimo kroz sve studente koji su učitani iz baze.
        for (Student student : allStudents) {

            // Uzimamo ime studenta i pretvaramo ga u mala slova.
            String name = student.getName().toLowerCase();

            // Uzimamo prezime studenta i pretvaramo ga u mala slova.
            String surname = student.getSurname().toLowerCase();

            // Uzimamo email studenta i pretvaramo ga u mala slova.
            String email = student.getEmail().toLowerCase();

            // Provjeravamo da li uneseni tekst postoji u imenu, prezimenu ili emailu.
            if (name.contains(query)
                    || surname.contains(query)
                    || email.contains(query)) {

                // Dodajemo studenta u listu rezultata pretrage.
                visibleStudents.add(student);

                // Dodajemo podatke studenta u novi red tabele.
                tableModel.addRow(new Object[]{

                        // Prikazujemo ime studenta.
                        student.getName(),

                        // Prikazujemo prezime studenta.
                        student.getSurname(),

                        // Prikazujemo email studenta.
                        student.getEmail(),

                        // Prikazujemo godinu studija.
                        student.getYear(),

                        // Računamo prosjek ocjena i prikazujemo ga sa dvije decimale.
                        String.format(
                                "%.2f",
                                student.calculateAverageGrade()
                        )
                });
            }
        }

        // Prikazujemo ukupan broj svih studenata.
        totalStudentsLabel.setText(
                String.valueOf(allStudents.size())
        );

        // Računamo prosječnu ocjenu svih studenata koji imaju ocjene.
        double average = allStudents.stream()

                // Uzimamo prosječnu ocjenu svakog studenta.
                .mapToDouble(Student::calculateAverageGrade)

                // Izbacujemo vrijednosti koje su nula ili manje.
                .filter(value -> value > 0)

                // Računamo prosjek svih preostalih vrijednosti.
                .average()

                // Ako nema ocjena, postavljamo vrijednost na nulu.
                .orElse(0);

        // Prikazujemo ukupni prosjek sa dvije decimale.
        averageLabel.setText(String.format("%.2f", average));
    }

    // Metoda koja omogućava dodavanje novog studenta.
    private void addStudent() {

        // Otvaramo formu za unos podataka novog studenta.
        Student student = showStudentForm(null);

        // Provjeravamo da li je korisnik odustao od unosa.
        if (student == null) {

            // Prekidamo izvršavanje metode.
            return;
        }

        // Pokrećemo dio koda u kojem može doći do greške.
        try {

            // Provjeravamo da li u bazi već postoji student sa istim emailom.
            if (repository.findByEmail(student.getEmail()) != null) {

                // Prikazujemo poruku da email već postoji.
                showError("A student with this email already exists.");

                // Prekidamo dodavanje studenta.
                return;
            }

            // Dodajemo novog studenta u bazu podataka.
            repository.addStudent(student);

            // Ponovo učitavamo studente kako bi se tabela ažurirala.
            loadStudents();

            // Prikazujemo poruku da je student uspješno dodan.
            JOptionPane.showMessageDialog(
                    this,
                    "Student successfully added."
            );

            // Ako dođe do greške prilikom dodavanja, ulazimo u ovaj dio.
        } catch (Exception e) {

            // Prikazujemo poruku sa informacijama o grešci.
            showError("Unable to add student: " + e.getMessage());
        }
    }

    // Metoda koja omogućava uređivanje podataka postojećeg studenta.
    private void editStudent() {

        // Uzimamo red koji je korisnik označio u tabeli.
        int row = studentTable.getSelectedRow();

        // Provjeravamo da li je neki student označen.
        if (row < 0) {

            // Prikazujemo poruku da prvo treba izabrati studenta.
            showError("Please select a student first.");

            // Prekidamo izvršavanje metode.
            return;
        }

        // Uzimamo podatke označenog studenta iz liste rezultata.
        Student selected = visibleStudents.get(row);

        // Otvaramo formu sa postojećim podacima studenta.
        Student updated = showStudentForm(selected);

        // Provjeravamo da li je korisnik odustao od uređivanja.
        if (updated == null) {

            // Prekidamo izvršavanje metode.
            return;
        }

        // Pokrećemo dio koda u kojem može doći do greške.
        try {

            // Provjeravamo da li drugi student već koristi uneseni email.
            Student existing = repository.findByEmail(
                    updated.getEmail()
            );

            // Provjeravamo da li email postoji i pripada drugom studentu.
            if (existing != null
                    && !existing.getId().equals(selected.getId())) {

                // Prikazujemo poruku da je email već zauzet.
                showError(
                        "This email is already used by another student."
                );

                // Prekidamo uređivanje podataka.
                return;
            }

            // Šaljemo izmijenjene podatke u bazu.
            repository.updateStudent(updated);

            // Ponovo učitavamo podatke kako bi tabela prikazala izmjene.
            loadStudents();

            // Prikazujemo poruku da su podaci uspješno izmijenjeni.
            JOptionPane.showMessageDialog(
                    this,
                    "Student successfully updated."
            );

            // Ako dođe do greške prilikom uređivanja, ulazimo u ovaj dio.
        } catch (Exception e) {

            // Prikazujemo poruku sa informacijama o grešci.
            showError("Unable to update student: " + e.getMessage());
        }
    }

    // Metoda koja omogućava brisanje studenta iz baze.
    private void deleteStudent() {

        // Uzimamo red koji je korisnik označio u tabeli.
        int row = studentTable.getSelectedRow();

        // Provjeravamo da li je neki student označen.
        if (row < 0) {

            // Prikazujemo poruku da prvo treba izabrati studenta.
            showError("Please select a student first.");

            // Prekidamo izvršavanje metode.
            return;
        }

        // Uzimamo podatke označenog studenta iz liste.
        Student selected = visibleStudents.get(row);

        // Prikazujemo prozor u kojem tražimo potvrdu brisanja.
        int confirmation = JOptionPane.showConfirmDialog(
                this,

                // Prikazujemo ime i prezime studenta kojeg želimo obrisati.
                "Are you sure you want to delete "
                        + selected.getName() + " "
                        + selected.getSurname() + "?",

                // Postavljamo naslov prozora za potvrdu.
                "Confirm deletion",

                // Prikazujemo dugmad za potvrdu ili odustajanje.
                JOptionPane.YES_NO_OPTION
        );

        // Provjeravamo da li je korisnik potvrdio brisanje.
        if (confirmation == JOptionPane.YES_OPTION) {

            // Pokrećemo dio koda u kojem može doći do greške.
            try {

                // Brišemo studenta iz baze koristeći njegov ID.
                repository.deleteStudent(selected.getId());

                // Ponovo učitavamo podatke nakon brisanja.
                loadStudents();

                // Prikazujemo poruku da je student uspješno obrisan.
                JOptionPane.showMessageDialog(
                        this,
                        "Student successfully deleted."
                );

                // Ako dođe do greške prilikom brisanja, ulazimo u ovaj dio.
            } catch (Exception e) {

                // Prikazujemo poruku sa informacijama o grešci.
                showError("Unable to delete student: " + e.getMessage());
            }
        }
    }

    // Metoda koja prikazuje formu za dodavanje ili uređivanje studenta.
    private Student showStudentForm(Student existing) {

        // Kreiramo polje za ime i popunjavamo ga ako student već postoji.
        JTextField nameField = new JTextField(
                existing == null ? "" : existing.getName()
        );

        // Kreiramo polje za prezime i popunjavamo ga ako student već postoji.
        JTextField surnameField = new JTextField(
                existing == null ? "" : existing.getSurname()
        );

        // Kreiramo polje za email i popunjavamo ga ako student već postoji.
        JTextField emailField = new JTextField(
                existing == null ? "" : existing.getEmail()
        );

        // Kreiramo polje za godinu studija i prikazujemo postojeću vrijednost.
        JTextField yearField = new JTextField(
                existing == null
                        ? ""
                        : String.valueOf(existing.getYear())
        );

        // Kreiramo polje za ocjene i prikazujemo postojeće ocjene.
        JTextField gradesField = new JTextField(
                existing == null
                        ? ""
                        : formatGrades(existing.getGrades())
        );

        // Kreiramo panel u kojem će polja biti raspoređena u dvije kolone.
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        // Dodajemo oznaku za unos imena.
        form.add(new JLabel("Name:"));

        // Dodajemo polje za unos imena.
        form.add(nameField);

        // Dodajemo oznaku za unos prezimena.
        form.add(new JLabel("Surname:"));

        // Dodajemo polje za unos prezimena.
        form.add(surnameField);

        // Dodajemo oznaku za unos emaila.
        form.add(new JLabel("Email:"));

        // Dodajemo polje za unos emaila.
        form.add(emailField);

        // Dodajemo oznaku za unos godine studija.
        form.add(new JLabel("Study year:"));

        // Dodajemo polje za unos godine studija.
        form.add(yearField);

        // Dodajemo oznaku za unos ocjena.
        form.add(new JLabel("Grades:"));

        // Dodajemo polje za unos ocjena.
        form.add(gradesField);

        // Dodajemo praznu oznaku radi pravilnog rasporeda.
        form.add(new JLabel(""));

        // Prikazujemo primjer kako treba unijeti predmete i ocjene.
        form.add(new JLabel("Example: Java=9, Database=8"));

        // Otvaramo prozor sa formom i dugmadima za potvrdu ili odustajanje.
        int result = JOptionPane.showConfirmDialog(
                this,
                form,

                // Ako dodajemo studenta prikazuje se Add Student, a ako uređujemo Edit Student.
                existing == null ? "Add Student" : "Edit Student",

                // Određujemo da prozor ima dugmad OK i Cancel.
                JOptionPane.OK_CANCEL_OPTION,

                // Određujemo običan izgled prozora.
                JOptionPane.PLAIN_MESSAGE
        );

        // Provjeravamo da li je korisnik pritisnuo dugme OK.
        if (result != JOptionPane.OK_OPTION) {

            // Vraćamo null ako je korisnik odustao.
            return null;
        }

        // Pokrećemo dio koda u kojem može doći do greške prilikom unosa.
        try {

            // Uzimamo ime iz polja i uklanjamo nepotrebne razmake.
            String name = nameField.getText().trim();

            // Uzimamo prezime iz polja i uklanjamo nepotrebne razmake.
            String surname = surnameField.getText().trim();

            // Uzimamo email iz polja i uklanjamo nepotrebne razmake.
            String email = emailField.getText().trim();

            // Uzimamo godinu studija i pretvaramo je u cijeli broj.
            int year = Integer.parseInt(yearField.getText().trim());

            // Provjeravamo da li su ime, prezime ili email ostali prazni.
            if (name.isEmpty()
                    || surname.isEmpty()
                    || email.isEmpty()) {

                // Prikazujemo grešku ako neko od obaveznih polja nije popunjeno.
                throw new IllegalArgumentException(
                        "All fields are required."
                );
            }

            // Provjeravamo da li email ima odgovarajući format.
            if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
            )) {

                // Prikazujemo grešku ako email nije ispravno unesen.
                throw new IllegalArgumentException(
                        "Invalid email address."
                );
            }

            // Provjeravamo da li je godina studija između 1 i 4.
            if (year < 1 || year > 4) {

                // Prikazujemo grešku ako godina nije u dozvoljenom rasponu.
                throw new IllegalArgumentException(
                        "Study year must be between 1 and 4."
                );
            }

            // Uzimamo unesene ocjene i pretvaramo ih u Map kolekciju.
            Map<String, Integer> grades = parseGrades(
                    gradesField.getText()
            );

            // Provjeravamo da li dodajemo potpuno novog studenta.
            if (existing == null) {

                // Kreiramo i vraćamo novog studenta bez postojećeg ID-a.
                return new Student(
                        name, surname, email, year, grades
                );
            }

            // Kreiramo i vraćamo izmijenjenog studenta sa njegovim postojećim ID-em.
            return new Student(
                    existing.getId(),
                    name,
                    surname,
                    email,
                    year,
                    grades
            );

            // Ako podaci nisu ispravno uneseni, ulazimo u ovaj dio.
        } catch (Exception e) {

            // Prikazujemo poruku o grešci prilikom unosa podataka.
            showError("Invalid data: " + e.getMessage());

            // Vraćamo null jer podaci nisu uspješno obrađeni.
            return null;
        }
    }

    // Metoda koja pretvara uneseni tekst u listu predmeta i ocjena.
    private Map<String, Integer> parseGrades(String input) {

        // Kreiramo praznu Map kolekciju za čuvanje predmeta i ocjena.
        Map<String, Integer> grades = new HashMap<>();

        // Provjeravamo da li je korisnik ostavio polje za ocjene prazno.
        if (input.trim().isEmpty()) {

            // Vraćamo praznu kolekciju ako nema unesenih ocjena.
            return grades;
        }

        // Dijelimo uneseni tekst na pojedinačne predmete koristeći zarez.
        String[] entries = input.split(",");

        // Prolazimo kroz svaki uneseni predmet i ocjenu.
        for (String entry : entries) {

            // Dijelimo predmet i ocjenu koristeći znak jednakosti.
            String[] parts = entry.trim().split("=");

            // Provjeravamo da li su predmet i ocjena ispravno uneseni.
            if (parts.length != 2
                    || parts[0].trim().isEmpty()) {

                // Prikazujemo primjer ispravnog načina unosa.
                throw new IllegalArgumentException(
                        "Use format Subject=Grade, for example Java=9"
                );
            }

            // Uzimamo naziv predmeta i uklanjamo nepotrebne razmake.
            String subject = parts[0].trim();

            // Uzimamo ocjenu i pretvaramo je u cijeli broj.
            int grade = Integer.parseInt(parts[1].trim());

            // Provjeravamo da li je ocjena između 5 i 10.
            if (grade < 5 || grade > 10) {

                // Prikazujemo grešku ako ocjena nije u dozvoljenom rasponu.
                throw new IllegalArgumentException(
                        "Grades must be between 5 and 10."
                );
            }

            // Dodajemo predmet i njegovu ocjenu u kolekciju.
            grades.put(subject, grade);
        }

        // Vraćamo kolekciju sa svim unesenim predmetima i ocjenama.
        return grades;
    }

    // Metoda koja pretvara ocjene iz Map kolekcije u običan tekst.
    private String formatGrades(Map<String, Integer> grades) {

        // Kreiramo StringBuilder u koji ćemo sastavljati tekst.
        StringBuilder result = new StringBuilder();

        // Prolazimo kroz sve predmete i njihove ocjene.
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {

            // Provjeravamo da li već postoji neki predmet u tekstu.
            if (result.length() > 0) {

                // Dodajemo zarez i razmak između predmeta.
                result.append(", ");
            }

            // Dodajemo naziv predmeta u tekst.
            result.append(entry.getKey())

                    // Dodajemo znak jednakosti između predmeta i ocjene.
                    .append("=")

                    // Dodajemo ocjenu tog predmeta.
                    .append(entry.getValue());
        }

        // Vraćamo sastavljeni tekst sa svim predmetima i ocjenama.
        return result.toString();
    }

    // Metoda koja prikazuje poruku o grešci korisniku.
    private void showError(String message) {

        // Otvaramo prozor za prikaz poruke o grešci.
        JOptionPane.showMessageDialog(
                this,

                // Prikazujemo tekst greške koji smo poslali metodi.
                message,

                // Postavljamo naslov prozora.
                "Error",

                // Određujemo da se prikazuje ikona greške.
                JOptionPane.ERROR_MESSAGE
        );
    }
}
