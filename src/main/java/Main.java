import entities.*;
import services.*;

void main() {
//    Dbconfig db=new Dbconfig();
//    String sql="SELECT COUNT(*) FROM book";
//    try {
//        db.initPrepar(sql);
//        ResultSet rs=db.executeSelect();
//        if(rs.next()){
//            IO.println(rs.getInt(1));
//        }
//        db.close();
//    }catch (SQLException e){
//        e.printStackTrace();
//    }

    // ==============testCATEGORY/AUTHOR
//    CategoryService cs=new CategoryService();
//    AuthorService as=new AuthorService();
//    Category c=new Category();
//    c.setLabel("teste");
//    int ok =cs.create(c);
//    if(ok==1){
//        IO.println("reussi");
//    }else{
//        IO.println("non reussi");
//    }

//    for(Category c:cs.list())IO.println(c);
//
//    for(Book b:as.listBooks(2))IO.println(b);
//    Author a=new Author();

//    a.setLastName("fall");
//    a.setFirstName("rama");
//    a.setNationality("mboro");
//    int ok=as.create(a);
//    if(ok==1){
//        IO.println("reussi");
//    }else
//        IO.println("echouer");


//    int ok=as.delete(12);
//    if(ok==0){
//        IO.println("reussi");
//    }else
//        IO.println("echouer");

//    a.setLastName("Baye");
//    a.setFirstName("Kobar");
//    a.setNationality("MBAO");
//    a.setId(11);//author a modfier
//    int ok=as.update(a);

//    for(Author c: as.list())IO.println(c);

    //==========testeBookservice=========================

//    BookService bs=new BookService();
//    for(Book b: bs.list())IO.println(b);
//    IO.println(bs.search("clean"));
//    IO.println(bs.findDetails(22));
//    IO.println(bs.findDetails(999));
//    IO.println(bs.delete(22));

    //==========testStudentservice===========================
//    StudentService ss=new StudentService();
//    //for (Student s:ss.list())IO.println(s);
//        IO.println(ss.search("ndiaye"));
//        IO.println(ss.history(1));
//        IO.println(ss.delete(1));

    //==========testLoanServices==============================
//    LoanService ls=new LoanService();
//    IO.println(ls.countActiveLoans(1));
//    IO.println(ls.countOverdue(10));
//    IO.println(ls.listActive());
//    IO.println(ls.listOverdue());

    //=========testStatsServices===============================
    //StatsService st=new StatsService();
    //IO.println(st.occupancyRate());
    //IO.println(st.topBorrowedBooks(5));
    //IO.println(st.loansByCategory());
    //IO.println(st.topStudents(5));


//=============Menu du console==========================================================
    CategoryService cs = new CategoryService();
    AuthorService as =new AuthorService();
    BookService bs=new BookService();
    StudentService ss=new StudentService();
    LoanService ls=new LoanService();
    StatsService st=new StatsService();

    Scanner sc = new Scanner(System.in);
    int choix = 0;

    do {
        IO.println("===== BIBLIO L3 =====");
        IO.println("1. Categories");
        IO.println("2. Auteurs");
        IO.println("3. Livres");
        IO.println("4. Etudiants");
        IO.println("5. Emprunts");
        IO.println("6. Statistiques");
        IO.println("0. Quitter");

        IO.println("Entre dans un menu : ");
        choix = sc.nextInt();
        sc.nextLine();

        switch (choix) {
            case 1:
               menuCategories(sc,cs);
                break;
            case 2:
                menuAuteurs(sc,as);
                break;
            case 3:
                menuLivres(sc,bs);
                break;
            case 4:
                menuStudent(sc,ss);
                break;
            case 5:
                menuEmprunts(sc,ls);
                break;
            case 6:
                menuStats(sc,st);
                break;
            case 0:
                IO.println("Au revoir");
            default:
                IO.println("Choix Invalid");
        }
    } while (choix != 0);
}



    void menuCategories(Scanner sc, CategoryService cs) {
        int choix = 0;
        do {
            //menu
            IO.println("--- CATEGORIES ---");
            IO.println("1. Lister");
            IO.println("2. Ajouter");
            IO.println("3. Modifier");
            IO.println("4. Supprimer");
            IO.println("0. Retour");
            //choix
            IO.println("Votre choix : ");
            choix = sc.nextInt();
            sc.nextLine();
            //swicth case
            switch (choix) {
                case 1:
                    IO.println("==========================");
                    for (Category c : cs.list())
                        IO.println(c.getLabel() + " : " + cs.CountBooks(c.getId()) + "livres");
                    break;

                case 2:
                    IO.println("==========================");
                    IO.println("Label :");
                    String lable=sc.nextLine();
                    Category c=new Category();
                    c.setLabel(lable);
                    int ok=cs.create(c);
                    if(ok==1){
                         IO.println("Categorie ajoutee");
                  }else {
                        IO.println("Echec");
                    }
                    break;


                case 3:
                    IO.println("==========================");
                    IO.println("Id de la categorie : ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    IO.println("Nouveau label : ");
                    String label = sc.nextLine();
                    Category a=new Category();
                    a.setId(id);
                    a.setLabel(label);
                    ok= cs.update(a);
                    if(ok==1){
                        IO.println("Categorie modifier");
                    }else {
                        IO.println("Id introuvable");
                    }
                    break;

                case 4:
                    IO.println("==========================");
                    IO.println("Id de la categorie : ");
                    id = sc.nextInt();
                    sc.nextLine();
                    ok=cs.delete(id);
                    if(ok==1){
                        IO.println("Supprime avec succes");
                    }else {
                        IO.println("Echec de suppression");
                    }
                    break;
                case 0:
                    IO.println("AU revoir");
                    break;
                default:IO.println("Erreur resseye");


            }

        } while (choix != 0);
    }

    void menuAuteurs(Scanner sc,AuthorService as){
        int choix=0;
        int id;
        int ok;
        do {
            IO.println("--- AUTEURS ---");
            IO.println("1. Lister");
            IO.println("2. Ajouter");
            IO.println("3. Modifier");
            IO.println("4. Supprimer");
            IO.println("5. Rechercher par nom");
            IO.println("6. Livres d'un auteur");
            IO.println("0. Retour");
            IO.println("Votre choix : ");

            choix = sc.nextInt();
            sc.nextLine();

            switch (choix){
                case 1:
                    for(Author a:as.list()){
                        IO.println(a);
                    }
                    break;
                case 2:
                    IO.println("Entre nom : ");
                    String last_name= sc.nextLine();
                    IO.println("Entre prenom : ");
                    String firs_name= sc.nextLine();
                    IO.println("Entre nationaliter : ");
                    String nationality= sc.nextLine();
                    Author a=new Author();
                    a.setLastName(last_name);
                    a.setFirstName(firs_name);
                    a.setNationality(nationality);
                    ok=as.create(a);
                    if(ok==1){
                        IO.println("Author  cree avec suuces");
                    }else {
                        IO.println("echec de la creation Autheur");
                    }
                    break;
                case 3:
                    IO.println("Id de l'auteur : ");
                    id = sc.nextInt();
                    sc.nextLine();
                    IO.println("Nouveau nom : ");
                    String lastName = sc.nextLine();
                    IO.println("Nouveau prenom : ");
                    String firstName = sc.nextLine();
                    IO.println("Nouvelle nationalite : ");
                    nationality = sc.nextLine();

                    Author ax = new Author();
                    ax.setId(id);
                    ax.setLastName(lastName);
                    ax.setFirstName(firstName);
                    ax.setNationality(nationality);

                    ok = as.update(ax);
                    if (ok == 1) {
                        IO.println("Auteur modifie");
                    } else {
                        IO.println("Id introuvable");
                    }
                    break;

                case 4:
                    IO.println("Id de l'auteur : ");
                    id = sc.nextInt();
                    sc.nextLine();
                    ok=as.delete(id);
                    if(ok==1){
                        IO.println("Supprime avec succes");
                    }else {
                        IO.println("Echec de suppression");
                    }
                    break;
                case 5:
                    IO.println("Entre un nom : ");
                    String name=sc.nextLine();
                    for(Author axs:as.searchByName(name)){
                        IO.println(axs);
                    }
                    break;
                case 6:
                    IO.println("ID de l'auteur : ");
                    id=sc.nextInt();
                    sc.nextLine();
                    for(Book axse:as.listBooks(id)){
                        IO.println(axse);
                    }
                    break;
                case 0:
                    break;
                default:
                    IO.println("Choix invalide");
            }

        }while (choix !=0);
    }

void menuLivres(Scanner sc, BookService bs){
    int choix = 0;
    int id;
    do {
        IO.println("--- LIVRES ---");
        IO.println("1. Lister");
        IO.println("2. Rechercher (titre ou ISBN)");
        IO.println("3. Detail d'un livre");
        IO.println("4. Supprimer");
        IO.println("5. Ajouter");
        IO.println("6. Modifier");
        IO.println("0. Retour");
        IO.println("Votre choix : ");
        choix = sc.nextInt();
        sc.nextLine();
        switch (choix){
            case 1:
                for (Book b : bs.list())
                    IO.println(b);
                break;

            case 2:
                IO.println("Entre un titre ou isbn :");
                String titre_isbn= sc.nextLine();
                for(Book b : bs.search(titre_isbn)){
                    IO.println(b);
                }
                break;
            case 3:
                IO.println("Id du livre : ");
                id = sc.nextInt();
                sc.nextLine();
                IO.println(bs.findDetails(id));
                break;
            case 4:
                IO.println("Id du livre : ");
                id = sc.nextInt();
                sc.nextLine();
                if (bs.delete(id) == 1) {
                    IO.println("Livre supprime");
                } else {
                    IO.println("Echec de suppression");
                }
                break;

            case 5: {
                IO.println("ISBN : ");
                String isbn = sc.nextLine();
                IO.println("Titre : ");
                String title = sc.nextLine();
                IO.println("Annee de publication : ");
                int year = sc.nextInt();
                sc.nextLine();
                IO.println("Editeur : ");
                String publisher = sc.nextLine();
                IO.println("Nombre de pages : ");
                int pages = sc.nextInt();
                IO.println("Nombre d'exemplaires : ");
                int total = sc.nextInt();
                IO.println("Id categorie : ");
                int categoryId = sc.nextInt();
                IO.println("Id auteur : ");
                int authorId = sc.nextInt();
                sc.nextLine();

                Book b = new Book();
                b.setIsbn(isbn);
                b.setTitle(title);
                b.setPublicationYear(year);
                b.setPublisher(publisher);
                b.setPageCount(pages);
                b.setTotalCopies(total);
                b.setAvailableCopies(total);   // livre neuf = tout disponible
                b.setCategoryId(categoryId);
                b.setAuthorId(authorId);

                if (bs.create(b) == 1) {
                    IO.println("Livre ajoute");
                } else {
                    IO.println("Echec de l'ajout");
                }
                break;
            }

            case 6: {
                IO.println("Id du livre : ");
                int bookId = sc.nextInt(); sc.nextLine();

                IO.println("ISBN : ");
                String isbn = sc.nextLine();
                IO.println("Titre : ");
                String title = sc.nextLine();
                IO.println("Annee de publication : ");
                int year = sc.nextInt();
                sc.nextLine();
                IO.println("Editeur : ");
                String publisher = sc.nextLine();
                IO.println("Nombre de pages : ");
                int pages = sc.nextInt();
                IO.println("Nombre d'exemplaires : ");
                int total = sc.nextInt();
                IO.println("Id categorie : ");
                int categoryId = sc.nextInt();
                IO.println("Id auteur : ");
                int authorId = sc.nextInt();
                sc.nextLine();

                Book b = new Book();
                b.setId(bookId);
                b.setIsbn(isbn);
                b.setTitle(title);
                b.setPublicationYear(year);
                b.setPublisher(publisher);
                b.setPageCount(pages);
                b.setTotalCopies(total);
                b.setAvailableCopies(total);   // livre neuf = tout disponible
                b.setCategoryId(categoryId);
                b.setAuthorId(authorId);

                if (bs.create(b) == 1) {
                    IO.println("Livre Modifier");
                } else {
                    IO.println("Echec de la modification");
                }
                break;
            }

            case 0:
                break;
            default:
                IO.println("Choix invalide");
        }
    } while (choix != 0);
}

void menuStudent(Scanner sc ,StudentService ss){
    int choix=0;
    int ok;
    int id;
    do {
        IO.println("--- STUDENT ---");
        IO.println("1. Lister");
        IO.println("2. Ajouter");
        IO.println("3. Modifier");
        IO.println("4. Supprimer");
        IO.println("5. Rechercher par numero ou nom");
        IO.println("6. L'historique");
        IO.println("0. Retour");
        IO.println("Votre choix : ");

        choix = sc.nextInt();
        sc.nextLine();
        switch (choix){
            case 1:
                for(Student s:ss.list()){
                    IO.println(s);
                }
                break;
            case 2:
                IO.println("Nouveau student_number :");
                String student_number=sc.nextLine();
                IO.println("Nouveau last_name:");
                String last_name=sc.nextLine();
                IO.println("Nouveau first_name:");
                String first_name=sc.nextLine();
                IO.println("Nouveau email :");
                String email=sc.nextLine();
                IO.println("Nouveau program :");
                String program= sc.nextLine();
                IO.println("Nouveau level :");
                String level=sc.nextLine();

                Student s=new Student();
                s.setStudentsNumber(student_number);
                s.setLastName(last_name);
                s.setFirstName(first_name);
                s.setEmail(email);
                s.setProgram(program);
                s.setLevel(level);
                ok=ss.create(s);

                if(ok==1){
                    IO.println("Student cree avec succes");
                }else {
                    IO.println("echec de la creation de student ");
                }
                break;

            case 3:
                IO.println("Id du livre : ");
                int bookId = sc.nextInt(); sc.nextLine();

                IO.println("Nouveau student_number :");
                String studentnumber=sc.nextLine();
                IO.println("Nouveau last_name:");
                String lastname=sc.nextLine();
                IO.println("Nouveau first_name:");
                String firstname=sc.nextLine();
                IO.println("Nouveau email :");
                String emails=sc.nextLine();
                IO.println("Nouveau program :");
                String programs= sc.nextLine();
                IO.println("Nouveau level :");
                String levels=sc.nextLine();

                Student se=new Student();
                se.setId(bookId);
                se.setStudentsNumber(studentnumber);
                se.setLastName(lastname);
                se.setFirstName(firstname);
                se.setEmail(emails);
                se.setProgram(programs);
                se.setLevel(levels);
                ok=ss.update(se);

                if(ok==1){
                    IO.println("Student modifier avec succes");
                }else {
                    IO.println("echec de la modification de student ");
                }
                break;

            case 4:
                IO.println("Id du livre : ");
                id = sc.nextInt();
                sc.nextLine();
                if (ss.delete(id) == 1) {
                    IO.println("Student supprime");
                } else {
                    IO.println("Echec de suppression de students");
                }
                break;

            case 5:
                IO.println("Entre un  numero etudiant ou nom :");
                String recherche= sc.nextLine();
                for(Student sss : ss.search(recherche)){
                    IO.println(sss);
                }
                break;

            case 6:
                IO.println("Id du Studient : ");
                id = sc.nextInt();
                sc.nextLine();
                IO.println(ss.history(id));
                break;

            case 0:
                break;
            default:   IO.println("Choix invalide");
        }
    }while(choix!=0);

}

    void menuEmprunts(Scanner sc, LoanService ls){
        int choix=0;
        int ok;
        int id;
        int ids;

        do{
            IO.println("--- EMPRUNTS ---");
            IO.println("1. Emprunter un livre");
            IO.println("2. Retourner un livre");
            IO.println("3. Emprunts en cours");
            IO.println("4. Emprunts en retard");
            IO.println("0. Retour");
            IO.println("Votre choix : ");

            choix = sc.nextInt();
            sc.nextLine();

            switch (choix){
                case 1:
                    // demander id étudiant et id livre (nextInt + nextLine)
                    IO.println("ID du livre");
                    id=sc.nextInt();sc.nextLine();
                    IO.println("ID de l'etudiant");
                    ids=sc.nextInt();sc.nextLine();
                    // ok = ls.borrowBook(idEtudiant, idLivre) → boolean
                    boolean ook=ls.borrowBook(ids,id);
                    if(ook==true){
                        IO.println("Emprunt enregistre");
                    }else{
                        IO.println("Emprunt refuse");
                    }
                    // true → "Emprunt enregistre", false → "Emprunt refuse"
                    break;
                case 2:
                    // demander id de l'emprunt
                    IO.println("ID de l'emprunte");
                    id=sc.nextInt();sc.nextLine();
                    // ls.returnBook(idEmprunt) → boolean
                    boolean r=ls.returnBook(id);
                    if(r==true){
                        IO.println("Retour enregistre");
                    }else{
                        IO.println("Retour impossible");
                    }
                    // true → "Retour enregistre", false → "Retour impossible"
                    break;
                case 3:
                    for (Loan l : ls.listActive()) IO.println(l);
                    break;
                case 4:
                    for (String s : ls.listOverdue()) IO.println(s);
                    break;
                case 0:
                    break;
                default:
                    IO.println("Choix invalide");
            }

        }while (choix!=0);


    }
void menuStats(Scanner sc, StatsService st){
    int choix = 0;
    do {
        IO.println("--- STATISTIQUES ---");
        IO.println("1. Top 5 des livres les plus empruntes");
        IO.println("2. Emprunts par categorie");
        IO.println("3. Top 5 des etudiants les plus actifs");
        IO.println("4. Taux d'occupation du fonds");
        IO.println("0. Retour");
        IO.println("Votre choix : ");
        choix = sc.nextInt();
        sc.nextLine();
        switch (choix){
            case 1:
                for (String s : st.topBorrowedBooks(5)) IO.println(s);
                break;
            case 2:
                // à toi : même chose avec st.loansByCategory()
                for (String s : st.loansByCategory()) IO.println(s);
                break;
            case 3:
                for (String s : st.topStudents(5)) IO.println(s);
                // à toi : même chose avec st.topStudents(5)
                break;
            case 4:
                IO.println("Taux d'occupation : " + st.occupancyRate() + " %");
                // à toi : IO.println("Taux d'occupation : " + st.occupancyRate() + " %");
                break;
            case 0:
                break;
            default:
                IO.println("Choix invalide");
        }
    } while (choix != 0);
}

