package services;

import config.Dbconfig;
import entities.Book;
import entities.Loan;
import entities.Student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentService {
    Dbconfig db=new Dbconfig();
    private ResultSet rs;
    private int ok;

    public int create(Student s){
        String sql="INSERT INTO student (student_number,last_name,first_name,email,program,level) VALUES (?,?,?,?,?,?)";
        try{
            db.initPrepar(sql);
            db.getPstm().setString(2,s.getLastName());
            db.getPstm().setString(3,s.getFirstName());
            db.getPstm().setString(1,s.getStudentsNumber());
            db.getPstm().setString(4,s.getEmail());
            db.getPstm().setString(5,s.getProgram());
            db.getPstm().setString(6,s.getLevel());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }
    private Student mapRow()throws SQLException{
        Student s=new Student();
        s.setId(rs.getInt("id"));
        s.setStudentsNumber(rs.getString("student_number"));
        s.setLastName(rs.getString("last_name"));
        s.setFirstName(rs.getString("first_name"));
        s.setEmail(rs.getString("email"));
        s.setProgram(rs.getString("program"));
        s.setLevel(rs.getString("level"));
        return s;
    }

    public List<Student>list(){
        List<Student>liste=new ArrayList<>();
        String sql="SELECT * FROM student ORDER BY id";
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

    public int update(Student s){
        String sql="UPDATE student SET student_number=?,last_name=?,first_name=?,email=?,program=?,level=? WHERE id=? ";
        try {
            db.initPrepar(sql);
            db.getPstm().setString(2,s.getLastName());
            db.getPstm().setString(3,s.getFirstName());
            db.getPstm().setString(1,s.getStudentsNumber());
            db.getPstm().setString(4,s.getEmail());
            db.getPstm().setString(5,s.getProgram());
            db.getPstm().setString(6,s.getLevel());
            db.getPstm().setInt(7,s.getId());
            ok=db.executeMAJ();
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return ok;
    }

    // countLoans : compte tous les emprunts d'un étudiant (rendus ou non), utilisé pour refuser sa suppression s'il en a
    private int countLoans(int studentId){
        int total=0;
        String sql="SELECT COUNT(*) FROM loan WHERE student_id=?";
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

    public int  delete (int id){
        if(countLoans(id)>0){
            IO.println("Suppression refusee : emprunt en cours pour ce student");
            return 0;
        }
        String sql="DELETE FROM  student WHERE id=?";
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

    public List<Student> search(String keyword){
        String sql="SELECT * FROM student WHERE student_number ILIKE ? OR last_name ILIKE ? ORDER BY last_name";
        List<Student>liste=new ArrayList<>();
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

    public List<Loan>history(int student){
        List<Loan>listeHistory=new ArrayList<>();
        String sql="SELECT * FROM loan WHERE student_id=? ORDER BY loan_date DESC";
        try{
            db.initPrepar(sql);
            db.getPstm().setInt(1,student);
            rs=db.executeSelect();
            while(rs.next()){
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
                listeHistory.add(l);
            }
            db.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return listeHistory;
    }


}
