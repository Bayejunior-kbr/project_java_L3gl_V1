import org.junit.jupiter.api.Test;
import services.LoanService;
import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {
    LoanService ls = new LoanService();

    @Test
    void emprunt_refuse_ne_change_pas_le_stock() {
        int avant = ls.getAvailableCopies(5);
        boolean ok = ls.borrowBook(10, 5);   // l'etudiant 10 est en retard
        assertFalse(ok);
        assertEquals(avant, ls.getAvailableCopies(5));
    }

    @Test
    void etudiant_10_a_un_emprunt_en_retard() {
        assertEquals(1, ls.countOverdue(10));
    }
}