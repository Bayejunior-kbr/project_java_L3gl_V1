package config;

import org.postgresql.util.PSQLException;

import java.sql.*;

public class Dbconfig {
    private Connection cnx; //etablie la connexion
    private PreparedStatement pstm;//pour les requette prepare
    private ResultSet rs; // execute les requette de types select
    private int ok;//execute les requete de type MAJ

    private void connect(){
        try (java.io.InputStream in = Dbconfig.class.getResourceAsStream("/db.properties")) {
            java.util.Properties p = new java.util.Properties();
            p.load(in);
            Class.forName("org.postgresql.Driver");
            cnx = DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user"),
                    p.getProperty("db.password"));
        } catch (java.io.IOException | SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void initPrepar(String sql){
        try{
            connect();
            pstm=cnx.prepareStatement(sql);
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public ResultSet executeSelect(){
        rs=null;
        try{
            rs=pstm.executeQuery();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return rs;
    }

    public int executeMAJ(){
        try {
            ok= pstm.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    public void close(){
        try{
            if(cnx !=null)cnx.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public PreparedStatement getPstm(){
        return pstm;
    }

    //=====================partie 2 pour les trasaction=======================
    public Connection getCnx(){
        return cnx;
    }

    public void connectOnly(){
        connect();
    }

}
