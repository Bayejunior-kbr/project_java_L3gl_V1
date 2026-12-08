package services;

import config.Dbconfig;
import entities.Author;
import entities.Book;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class AuthorService {
    Dbconfig db=new Dbconfig();
    private int ok;
    private ResultSet rs;

    public int create(Author a){
        String sql="INSERT INTO author (last_name,first_name,nationality) VALUES (?,?,?)";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(2, a.getFirstName());
            db.getPstm().setString(1, a.getLastName());
            db.getPstm().setString(3, a.getNationality());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    private Author mapRow() throws SQLException{
        Author a=new Author();
        a.setId(rs.getInt("id"));
        a.setLastName(rs.getString("last_name"));
        a.setFirstName(rs.getString("first_name"));
        a.setNationality(rs.getString("nationality"));
        return a;
    }

    public List<Author>list(){
        List<Author> liste=new ArrayList<>();
        String sql="SELECT * FROM author ORDER BY id";
        try {
            db.initPrepar(sql);
            rs=db.executeSelect();
            while (rs.next()){
                liste.add(mapRow());
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    public int update(Author a){
        String sql="UPDATE author SET last_name=? ,first_name=?,nationality=? WHERE id=?";
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(4,a.getId());
            db.getPstm().setString(1,a.getLastName());
            db.getPstm().setString(2,a.getFirstName());
            db.getPstm().setString(3,a.getNationality());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }
    public int countBooks(int  authorId){
        String sql="SELECT COUNT(*) FROM book WHERE author_id=?";
        int total=0;
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1, authorId);
            rs=db.executeSelect();
            if(rs.next()){
                total= rs.getInt(1);
            }
            db.close();

        }catch (SQLException e){
            e.printStackTrace();
        }
        return total;
    }

    public int  delete (int id){
        if(countBooks(id)>0){
            IO.println("Suppression refusee : cette cautheur a des livres");
            return 0;
        }
        String sql="DELETE FROM  author WHERE id=?";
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


   public List<Author> searchByName(String name){
        List<Author>liste=new ArrayList<>();
        String sql="SELECT * FROM author WHERE last_name ILIKE ?";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, "%" + name + "%");
            rs=db.executeSelect();
            while (rs.next()){
                liste.add(mapRow());
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    public List<Book>listBooks(int authorId){
        List<Book>liste=new ArrayList<>();
        String sql="SELECT * FROM book WHERE author_id=? ORDER BY title";
        try{
            db.initPrepar(sql);
            db.getPstm().setInt(1,authorId);
            rs=db.executeSelect();
            while (rs.next()){
                Book b=new Book();
                b.setId(rs.getInt(1));
                b.setIsbn(rs.getString(2));
                b.setTitle(rs.getString(3));
                liste.add(b);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

}
