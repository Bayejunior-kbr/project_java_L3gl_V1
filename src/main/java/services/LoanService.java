package services;

import config.Dbconfig;
import entities.Loan;
import entities.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoanService {
    Dbconfig db=new Dbconfig();
    private ResultSet rs;
    private int ok;

    private Loan mapRow() throws SQLException {
        Loan l=new Loan();
        l.setId(rs.getInt("id"));
        l.setStudentId(rs.getInt("student_id"));
        l.setBookId(rs.getInt("book_id"));
        l.setLoanDate(rs.getDate("loan_date").toLocalDate());
        l.setDueDate(rs.getDate("due_date").toLocalDate());
        if (rs.getDate("return_date") != null) {
            l.setReturnDate(rs.getDate("return_date").toLocalDate());
        }
        l.setPenalty(rs.getInt("penalty"));
        return l;
    }

    //compte les empruntes en cour d'une etudiant(livre pas encore rendu return_date is Null)
    public int countActiveLoans(int studentId){
        int total=0;
        String sql="SELECT COUNT(*) FROM loan WHERE student_id=? AND return_date IS null";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1,studentId);
            rs=db.executeSelect();
            while(rs.next()){
                total= rs.getInt(1);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return total;
    }

    // compte les emprunte en cours dont la date d'echeance est depassee
    public int countOverdue(int studentId){
        int total=0;
        String sql="SELECT COUNT(*) FROM loan WHERE student_id=? AND return_date IS null AND due_date < CURRENT_DATE";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1,studentId);
            rs=db.executeSelect();
            while(rs.next()){
                total= rs.getInt(1);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return total;
    }

    //retoune la liste de tous les emprunte en cours trie pae date decheance
    public List<Loan>listActive(){
        List<Loan>liste=new ArrayList<>();
        String sql="SELECT * FROM loan WHERE return_date IS NULL ORDER BY due_date";
        try{
            db.initPrepar(sql);
            rs=db.executeSelect();
            while(rs.next()){
                liste.add(mapRow());

            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    //retourne les emprunts en retatrd (en cours et echeance depasse)
    public List<String>listOverdue(){
        List<String>liste=new ArrayList<>();
        String sql="SELECT id, student_id, book_id, CURRENT_DATE - due_date AS days_late\n" +
                "FROM loan\n" +
                "WHERE return_date IS NULL AND due_date < CURRENT_DATE\n" +
                "ORDER BY due_date";

        try{
            db.initPrepar(sql);
            rs=db.executeSelect();
            while (rs.next()){
                liste.add("Emprunt " + rs.getInt("id")
                        + " - etudiant " + rs.getInt("student_id")
                        + " - livre " + rs.getInt("book_id")
                        + " - retard : " + rs.getInt("days_late") + " jour(s)");
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }


    //==================================parti2
// borrowBook : enregistre l'emprunt d'un livre par un étudiant après vérification des 3 règles
// (moins de 3 emprunts en cours, aucun retard, exemplaire disponible).
// Dans une seule transaction : INSERT dans loan (échéance = aujourd'hui + 14 jours) + available_copies - 1.
// commit si tout réussit, rollback si une erreur arrive. Retourne true/false.

    public boolean borrowBook(int studentId, int bookId){
        // On utilise une transaction : l'emprunt (INSERT dans loan) et la
        // décrémentation du stock (UPDATE book) doivent réussir ensemble ou
        // échouer ensemble. initPrepar ouvre une nouvelle connexion à chaque
        // requête, donc on utilise une seule connexion avec commit/rollback.

        if(countActiveLoans(studentId)>=3){
            IO.println("Emprunt refuse : 3 emprunts en cours maximum");
            return false;
        }
        if(countOverdue(studentId)>0){
            IO.println("Emprunt refuse : vous avez un emprunt en retard");
            return false;
        }
        if(getAvailableCopies(bookId) <= 0){
            IO.println("Emprunt refuse : aucun exemplaire disponible");
            return false;
        }

        Connection cnx = null;
        try{
            db.connectOnly();
            cnx=db.getCnx();
            cnx.setAutoCommit(false);//debut de la trasaction;

            //Insert dans  loan
            PreparedStatement p1= cnx.prepareStatement(
                    "INSERT INTO loan (student_id,book_id,due_date) VALUES (?,?,CURRENT_DATE + 14)"
            );
            p1.setInt(1,studentId);
            p1.setInt(2,bookId);
            p1.executeUpdate();

            //update book available_copies
            PreparedStatement p2=cnx.prepareStatement(
                    "UPDATE book SET available_copies=available_copies - 1 WHERE id=?"
            );
            p2.setInt(1,bookId);
            p2.executeUpdate();

            cnx.commit();
            db.close();
            return true;
        }catch (SQLException e){
            try {
                if (cnx != null) cnx.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        }
    }

    // getAvailableCopies : retourne le nombre d'exemplaires disponibles d'un livre (colonne available_copies de book)
    public int  getAvailableCopies(int bookId){
        int total=0;
        String sql="SELECT available_copies FROM book WHERE id=?";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1,bookId);
            rs=db.executeSelect();
            while(rs.next()){
                total= rs.getInt(1);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
       return total;
    }

    public int getBookIdOfActiveLoan(int loanId){
        String sql="SELECT book_id FROM loan WHERE id=? AND return_date IS NULL";
        int total=0;
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1,loanId);
            rs=db.executeSelect();
            while (rs.next()){
                total=rs.getInt(1);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return total;

    }


    // 1) lire book_id de cet emprunt (et vérifier qu'il n'est pas déjà rendu)
    public boolean returnBook(int loanId){
        int bookId=getBookIdOfActiveLoan(loanId);
        if (bookId==0){
            IO.println("retour impossible :emprunt introuvable ou deja rendu");
            return false;
        }
        Connection cnx=null;
        try {
            db.connectOnly();
            cnx=db.getCnx();
            cnx.setAutoCommit(false);//ouvre la connexion
            //Insert dans  loan
            PreparedStatement p1 = cnx.prepareStatement(
                    "UPDATE loan SET return_date = CURRENT_DATE WHERE id = ?"
            );
            p1.setInt(1, loanId);
            p1.executeUpdate();

            //update book available_copies
            PreparedStatement p2=cnx.prepareStatement(
                    "UPDATE book SET available_copies=available_copies + 1 WHERE id=?"
            );
            p2.setInt(1,bookId);
            p2.executeUpdate();

            cnx.commit();
            db.close();
            return true;
        }catch (SQLException e){
            try {
                if (cnx != null) cnx.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        }

        }

    }


