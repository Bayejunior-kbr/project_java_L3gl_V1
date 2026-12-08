package services;

import config.Dbconfig;
import entities.Category;

import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
import java.sql.SQLException;

public class
CategoryService {
    Dbconfig db =new Dbconfig();
    private ResultSet rs;
    private int ok;

    public int create(Category c){
        String sql="INSERT INTO category (label) VALUES (?)";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(1, c.getLabel());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }
    public List<Category>list(){
        List<Category> liste=new ArrayList<>();
        String sql="SELECT * FROM  category ORDER BY label";
        try{
            db.initPrepar(sql);
            rs=db.executeSelect();
            while(rs.next()){
                Category c=new Category();
                c.setId(rs.getInt(1));
                c.setLabel(rs.getString("label"));
                liste.add(c);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return liste;
    }

    public int update(Category c){
        String sql="UPDATE category SET label=? WHERE id=?";
        try{
            db.initPrepar(sql);
            db.getPstm().setInt(2, c.getId());
            db.getPstm().setString(1, c.getLabel());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    public int CountBooks(int  categoryId){
        String sql="SELECT COUNT(*) FROM book WHERE category_id=?";
        int total=0;
        try {
            db.initPrepar(sql);
            db.getPstm().setInt(1, categoryId);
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
        if(CountBooks(id)>0){
            IO.println("Suppression refusee : cette categorie contient des livres");
            return 0;
        }
        String sql="DELETE FROM  category WHERE id=?";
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
}
