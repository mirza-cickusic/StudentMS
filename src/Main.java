// Uvozimo klasu koja služi za povezivanje sa bazom podataka.
import database.DatabaseConnection;

// Uvozimo glavni prozor aplikacije.
import gui.MainFrame;

// Uvozimo Swing komponente koje koristimo za grafički interfejs.
import javax.swing.*;

// Kreiramo glavnu klasu aplikacije.
public class Main {

    // Glavna metoda od koje počinje izvršavanje programa.
    public static void main(String[] args) {

        // Pokrećemo grafički dio aplikacije na način koji Swing preporučuje.
        SwingUtilities.invokeLater(() -> {

            // Pokrećemo dio koda u kojem može doći do greške.
            try {

                // Postavljamo izgled aplikacije da odgovara izgledu Windows sistema.
                UIManager.setLookAndFeel(

                        // Uzimamo izgled koji koristi operativni sistem.
                        UIManager.getSystemLookAndFeelClassName()
                );

                // Kreiramo novi glavni prozor aplikacije.
                MainFrame frame = new MainFrame();

                // Prikazujemo glavni prozor na ekranu.
                frame.setVisible(true);

                // Ako dođe do greške tokom pokretanja aplikacije, izvršava se ovaj dio.
            } catch (Exception e) {

                // Prikazujemo prozor sa informacijama o nastaloj grešci.
                JOptionPane.showMessageDialog(

                        // Ne povezujemo poruku sa posebnim roditeljskim prozorom.
                        null,

                        // Prikazujemo opis greške.
                        "Application error: " + e.getMessage(),

                        // Postavljamo naslov prozora sa greškom.
                        "Error",

                        // Određujemo da se prikazuje ikona greške.
                        JOptionPane.ERROR_MESSAGE
                );

                // Ispisujemo detaljne informacije o grešci radi lakšeg pronalaženja problema.
                e.printStackTrace();

                // Zatvaramo vezu sa bazom podataka ako je otvorena.
                DatabaseConnection.closeConnection();
            }
        });
    }
}
