package services;

import config.Dbconfig;
import entities.Book;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookService {
    Dbconfig db=new Dbconfig();
    private ResultSet rs;
    private  int ok;

    public int create(Book b){
        String sql="INSERT INTO book (isbn,title,publication_year,publisher,page_count,total_copies,available_copies,category_id,author_id) VALUES(?,?,?,?,?,?,?,?,?)";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, b.getIsbn());
            db.getPstm().setString(2,b.getTitle());
            db.getPstm().setInt(3, b.getPublicationYear());
            db.getPstm().setString(4,b.getPublisher());
            db.getPstm().setInt(5,b.getPageCount());
            db.getPstm().setInt(6,b.getTotalCopies());
            db.getPstm().setInt(7,b.getAvailableCopies());
            db.getPstm().setInt(8,b.getCategoryId());
            db.getPstm().setInt(9,b.getAuthorId());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return  ok;
    }

    private Book mapRow() throws SQLException{
        Book b=new Book();
        b.setId(rs.getInt(1));
        b.setIsbn(rs.getString(2));
        b.setTitle(rs.getString(3));
        b.setPublicationYear(rs.getInt(4));
        b.setPublisher(rs.getString(5));
        b.setPageCount(rs.getInt(6));
        b.setTotalCopies(rs.getInt(7));
        b.setAvailableCopies(rs.getInt(8));
        b.setCategoryId(rs.getInt(9));
        b.setAuthorId(rs.getInt(10));
        return b;
    }

    public List<Book>list(){
        List<Book>liste=new ArrayList<>();
        String sql="SELECT * FROM book ORDER BY id";
        try {
            db.initPrepar(sql);
            rs=db.executeSelect();
            if (rs.next()){
                liste.add(mapRow());
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    // BookService.countActiveLoans(bookId) : compte les emprunts en cours d'un livre, pour refuser sa suppression

    private int countActiveLoans(int bookId){
        int total=0;
        String sql="SELECT COUNT(*) FROM loan WHERE book_id=? AND return_date IS NULL";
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

    public int  delete (int id){
        if(countActiveLoans(id)>0){
            IO.println("Suppression refusee : emprunt en cours pour ce livre");
            return 0;
        }
        String sql="DELETE FROM  book WHERE id=?";
        try{
            db.initPrepar(sql);
            db.getPstm().setInt(1,id);
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    public int update(Book b){
        String sql="UPDATE book SET isbn=?,title=?,publication_year=?,publisher=?,page_count=?,total_copies=?,available_copies=?,category_id=?,author_id=? WHERE id=? ";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, b.getIsbn());
            db.getPstm().setString(2,b.getTitle());
            db.getPstm().setInt(3, b.getPublicationYear());
            db.getPstm().setString(4,b.getPublisher());
            db.getPstm().setInt(5,b.getPageCount());
            db.getPstm().setInt(6,b.getTotalCopies());
            db.getPstm().setInt(7,b.getAvailableCopies());
            db.getPstm().setInt(8,b.getCategoryId());
            db.getPstm().setInt(9,b.getAuthorId());
            db.getPstm().setInt(10,b.getId());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    public List<Book> search(String keyword){
        String sql="SELECT * FROM book WHERE title ILIKE ? OR isbn ILIKE ? ORDER BY title";
        List<Book>liste=new ArrayList<>();
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1,"%" + keyword + "%");
            db.getPstm().setString(2,"%" + keyword + "%");
            rs= db.executeSelect();
            while(rs.next()){
               liste.add(mapRow());
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }


    public String findDetails(int id){
        String detail = "Livre introuvable";
        String sql="SELECT b.title,a.last_name,a.first_name,c.label,b.available_copies,b.total_copies" +
                " FROM book b " +
                "JOIN author a ON b.author_id=a.id " +
                "JOIN category c ON b.category_id=c.id" +
                " WHERE b.id=?";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1,id);
            rs=db.executeSelect();
            while(rs.next()){
                detail = rs.getString("title") + " - "
                        + rs.getString("first_name") + " " + rs.getString("last_name") + " - "
                        + rs.getString("label") + " - "
                        + rs.getInt("available_copies") + "/" + rs.getInt("total_copies");
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return detail;
    }
}
