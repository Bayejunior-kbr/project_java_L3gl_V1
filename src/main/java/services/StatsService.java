package services;

import config.Dbconfig;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

//ici k'on fait toutes les calcules avec des requette sql pas de boucle ou de java
public class StatsService {
    Dbconfig db=new Dbconfig();
    private ResultSet rs;
    private int ok;


    //quel pourcentage du fonds est actuellement emprunter
    //NULLIF ttrnasforme un 0 en Null donc division parNull=Null;
    //COALESCE si le diviseur est NULL on affiche 0
    public double occupancyRate(){
        double rate=0;
        String sql="SELECT COALESCE( ROUND ( 100.0*SUM(total_copies-available_copies)/NULLIF(SUM(total_copies),0),2),0) as rate FROM book ";
        try {
            db.initPrepar(sql);
            rs=db.executeSelect();
            if(rs.next()){
                rate=rs.getDouble("rate");
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return rate;
    }


    //Les livre les plus empruntes (colonne impose lable totale)
    public List<String> topBorrowedBooks(int limit){
        List<String>liste=new ArrayList<>();
        String sql = "SELECT b.title AS label, COUNT(l.id) AS total " +
                "FROM book b " +
                "JOIN loan l ON l.book_id = b.id " +
                "GROUP BY b.id, b.title " +
                "ORDER BY total DESC, b.title " +
                "LIMIT ?";
        try{
            db.initPrepar(sql);
            db.getPstm().setInt(1,limit);
            rs=db.executeSelect();
            while (rs.next()){
                liste.add(rs.getString("label")+":"+rs.getInt("total"));
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    //Combien d'emprunts par categories
    public List<String>loansByCategory(){
        List<String>liste=new ArrayList<>();
        String sql = "SELECT c.label AS label, COUNT(l.id) AS total " +
                "FROM category c " +
                "LEFT JOIN book b ON b.category_id = c.id " +
                "LEFT JOIN loan l ON l.book_id = b.id " +
                "GROUP BY c.id, c.label " +
                "ORDER BY total DESC, c.label";

        try{
            db.initPrepar(sql);
            rs=db.executeSelect();
            while(rs.next()){
                liste.add(rs.getString("label")+":"+rs.getInt("total"));
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    //Quels sont les étudiants les plus actifs ?
    public List<String>topStudents(int limit){
        List<String>liste=new ArrayList<>();
        String sql="SELECT s.first_name || ' ' || s.last_name AS label, COUNT(l.id) AS total\n" +
                "FROM student s\n" +
                "JOIN loan l ON l.student_id = s.id\n" +
                "GROUP BY s.id, s.first_name, s.last_name\n" +
                "ORDER BY total DESC, s.last_name\n" +
                "LIMIT ?";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1,limit);
            rs=db.executeSelect();
            while (rs.next()){
                liste.add(rs.getString("label") + " : " + rs.getInt("total"));           }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }
}
