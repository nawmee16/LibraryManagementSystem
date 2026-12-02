package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class LibraryApp {
    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = DATA_DIR + File.separator + "library-data.ser";
    private static LibraryData data;
    private static JFrame frame;
    private static User currentUser;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            data = loadData();
            showLogin();
        });
    }

    // -------------------- DATA STORAGE --------------------
    private static LibraryData loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                return (LibraryData) in.readObject();
            } catch (IOException | ClassNotFoundException ex) {
                JOptionPane.showMessageDialog(null, "Saved data could not be loaded. Sample data will be created.");
            }
        }
        LibraryData fresh = new LibraryData();
        fresh.users.add(new Admin("Administrator", "admin@library.com", "admin123"));
        fresh.users.add(new Member("Demo Member", "member@library.com", "member123"));
        fresh.books.add(new Book("B001", "Introduction to Java", "Herbert Schildt", "Programming", 5));
        fresh.books.add(new Book("B002", "Clean Code", "Robert C. Martin", "Programming", 3));
        fresh.books.add(new Book("B003", "The Alchemist", "Paulo Coelho", "Fiction", 4));
        fresh.books.add(new Book("B004", "A Brief History of Time", "Stephen Hawking", "Science", 2));
        saveData(fresh);
        return fresh;
    }

    private static void saveData() { saveData(data); }

    private static void saveData(LibraryData value) {
        try {
            File directory = new File(DATA_DIR);
            if (!directory.exists()) directory.mkdirs();
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
                out.writeObject(value);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Could not save data: " + ex.getMessage(), "Storage Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------- LOGIN AND REGISTRATION --------------------
    private static void showLogin() {
        if (frame != null) frame.dispose();
        frame = new JFrame("Greenfield Library Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(470, 390);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        panel.setBackground(new Color(244, 248, 245));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("GREENFIELD LIBRARY", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(new Color(34, 92, 66));
        panel.add(title, c);
        c.gridy++;
        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setForeground(Color.DARK_GRAY);
        panel.add(subtitle, c);
        c.gridwidth = 1; c.gridy++;
        panel.add(new JLabel("Email:"), c);
        JTextField email = new JTextField(20);
        c.gridx = 1; panel.add(email, c);
        c.gridx = 0; c.gridy++;
        panel.add(new JLabel("Password:"), c);
        JPasswordField password = new JPasswordField(20);
        c.gridx = 1; panel.add(password, c);
        c.gridx = 0; c.gridy++; c.gridwidth = 2;
        JButton login = new JButton("Login");
        styleButton(login);
        panel.add(login, c);
        c.gridy++;
        JButton register = new JButton("Create Member Account");
        panel.add(register, c);
        c.gridy++;
        JLabel hint = new JLabel("Admin: admin@library.com / admin123", SwingConstants.CENTER);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panel.add(hint, c);
        login.addActionListener(e -> {
            String mail = email.getText().trim();
            String pass = new String(password.getPassword());
            for (User user : data.users) {
                if (user.email.equalsIgnoreCase(mail) && user.password.equals(pass)) {
                    currentUser = user;
                    showDashboard();
                    return;
                }
            }
            JOptionPane.showMessageDialog(frame, "Invalid email or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        });
        password.addActionListener(e -> login.doClick());
        register.addActionListener(e -> registerMember());
        frame.setContentPane(panel);
        frame.setVisible(true);
    }

    private static void registerMember() {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] fields = {"Full name:", name, "Email:", email, "Password:", pass};
        int result = JOptionPane.showConfirmDialog(frame, fields, "Member Registration", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        if (name.getText().trim().isEmpty() || email.getText().trim().isEmpty() || pass.getPassword().length == 0) {
            message("Please fill in all fields."); return;
        }
        for (User u : data.users) if (u.email.equalsIgnoreCase(email.getText().trim())) {
            message("An account with this email already exists."); return;
        }
        data.users.add(new Member(name.getText().trim(), email.getText().trim(), new String(pass.getPassword())));
        saveData();
        message("Account created. You can now log in.");
    }

    // -------------------- DASHBOARD --------------------
    private static void showDashboard() {
        frame.getContentPane().removeAll();
        frame.setTitle("Greenfield Library - " + currentUser.name);
        frame.setSize(1000, 650);
        frame.setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 248, 246));
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(34, 92, 66));
        top.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel heading = new JLabel("Greenfield Library Management System");
        heading.setForeground(Color.WHITE); heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        top.add(heading, BorderLayout.WEST);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { currentUser = null; showLogin(); });
        top.add(logout, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(0, 1, 8, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(18, 15, 18, 15));
        menu.setBackground(new Color(232, 240, 234));
        addMenuButton(menu, "Dashboard", thisAction(() -> showHome(root)));
        addMenuButton(menu, "Browse / Search Books", thisAction(() -> showBooks(root)));
        if (currentUser instanceof Admin) {
            addMenuButton(menu, "Manage Books", thisAction(() -> manageBooks(root)));
            addMenuButton(menu, "Manage Members", thisAction(() -> manageMembers(root)));
            addMenuButton(menu, "All Borrow Records", thisAction(() -> showAllLoans(root)));
        } else {
            addMenuButton(menu, "Borrow a Book", thisAction(() -> borrowBook(root)));
            addMenuButton(menu, "My Borrowed Books", thisAction(() -> showMyLoans(root)));
        }
        root.add(menu, BorderLayout.WEST);
        root.add(new JPanel(), BorderLayout.CENTER);
        frame.setContentPane(root);
        showHome(root);
        frame.revalidate(); frame.repaint();
    }

    private static Runnable thisAction(Runnable action) { return action; }
    private static void addMenuButton(JPanel menu, String text, Runnable action) {
        JButton button = new JButton(text); button.setHorizontalAlignment(SwingConstants.LEFT);
        button.addActionListener(e -> action.run()); menu.add(button);
    }

    private static void showHome(JPanel root) {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(new Color(245, 248, 246));
        GridBagConstraints c = new GridBagConstraints(); c.gridx = 0; c.gridy = 0; c.insets = new Insets(12, 12, 12, 12);
        JLabel welcome = new JLabel("Welcome, " + currentUser.name + "!");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 25)); welcome.setForeground(new Color(34, 92, 66));
        content.add(welcome, c); c.gridy++;
        int totalCopies = data.books.stream().mapToInt(b -> b.totalCopies).sum();
        int available = data.books.stream().mapToInt(b -> b.availableCopies).sum();
        int borrowed = data.loans.size();
        String stats = "Book titles: " + data.books.size() + "     Total copies: " + totalCopies +
                "     Available copies: " + available + "     Active loans: " + borrowed;
        JLabel summary = new JLabel("<html><div style='text-align:center'>" + stats + "</div></html>");
        summary.setFont(new Font("SansSerif", Font.PLAIN, 16)); content.add(summary, c); c.gridy++;
        JLabel note = new JLabel(currentUser instanceof Admin ? "Use the menu to manage books, members, and loans." : "Use the menu to find books and manage your borrowed items.");
        content.add(note, c);
        replaceCenter(root, content);
    }

    // -------------------- BOOK LIST AND SEARCH --------------------
    private static void showBooks(JPanel root) {
        JPanel panel = new JPanel(new BorderLayout(10, 10)); panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JPanel searchBar = new JPanel(new BorderLayout(8, 8));
        JTextField search = new JTextField(); JButton find = new JButton("Search"); JButton reset = new JButton("Show All");
        searchBar.add(new JLabel("Search title, author, category, or book ID:"), BorderLayout.NORTH);
        JPanel controls = new JPanel(new BorderLayout(8, 8)); controls.add(search, BorderLayout.CENTER);
        JPanel actions = new JPanel(); actions.add(find); actions.add(reset); controls.add(actions, BorderLayout.EAST);
        searchBar.add(controls, BorderLayout.CENTER); panel.add(searchBar, BorderLayout.NORTH);
        String[] columns = {"Book ID", "Title", "Author", "Category", "Available", "Total Copies"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); table.setRowHeight(25); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        Runnable refresh = () -> {
            model.setRowCount(0); String q = search.getText().trim().toLowerCase();
            for (Book b : data.books) if (q.isEmpty() || (b.id + " " + b.title + " " + b.author + " " + b.category).toLowerCase().contains(q))
                model.addRow(new Object[]{b.id, b.title, b.author, b.category, b.availableCopies, b.totalCopies});
        };
        find.addActionListener(e -> refresh.run()); reset.addActionListener(e -> { search.setText(""); refresh.run(); });
        refresh.run(); replaceCenter(root, panel);
    }

    // -------------------- ADMIN: BOOK MANAGEMENT --------------------
    private static void manageBooks(JPanel root) {
        JPanel panel = new JPanel(new BorderLayout(10, 10)); panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        String[] cols = {"Book ID", "Title", "Author", "Category", "Available", "Total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable table = new JTable(model); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setRowHeight(24);
        Runnable refresh = () -> { model.setRowCount(0); for (Book b : data.books) model.addRow(new Object[]{b.id,b.title,b.author,b.category,b.availableCopies,b.totalCopies}); };
        JPanel buttons = new JPanel(); JButton add = new JButton("Add Book"); JButton edit = new JButton("Edit Selected"); JButton remove = new JButton("Delete Selected");
        buttons.add(add); buttons.add(edit); buttons.add(remove);
        add.addActionListener(e -> editBookDialog(null, refresh));
        edit.addActionListener(e -> { int r = table.getSelectedRow(); if (r < 0) { message("Select a book first."); return; } editBookDialog(findBook(model.getValueAt(r,0).toString()), refresh); });
        remove.addActionListener(e -> { int r = table.getSelectedRow(); if (r < 0) { message("Select a book first."); return; }
            String id = model.getValueAt(r,0).toString(); Book b = findBook(id);
            if (b != null && hasActiveLoan(id)) { message("This book has active loans and cannot be deleted."); return; }
            if (JOptionPane.showConfirmDialog(frame,"Delete this book?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) { data.books.removeIf(x -> x.id.equals(id)); saveData(); refresh.run(); }
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(buttons, BorderLayout.SOUTH); refresh.run(); replaceCenter(root,panel);
    }

    private static void editBookDialog(Book existing, Runnable refresh) {
        JTextField id = new JTextField(existing == null ? "" : existing.id);
        JTextField title = new JTextField(existing == null ? "" : existing.title);
        JTextField author = new JTextField(existing == null ? "" : existing.author);
        JTextField category = new JTextField(existing == null ? "" : existing.category);
        JTextField total = new JTextField(existing == null ? "1" : String.valueOf(existing.totalCopies));
        Object[] fields = {"Book ID:",id,"Title:",title,"Author:",author,"Category:",category,"Total copies:",total};
        if (JOptionPane.showConfirmDialog(frame,fields,existing==null?"Add Book":"Edit Book",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        try {
            String bookId=id.getText().trim(); int copies=Integer.parseInt(total.getText().trim());
            if (bookId.isEmpty()||title.getText().trim().isEmpty()||author.getText().trim().isEmpty()||category.getText().trim().isEmpty()||copies<1) throw new IllegalArgumentException();
            if (existing == null) {
                if (findBook(bookId)!=null) { message("Book ID already exists."); return; }
                data.books.add(new Book(bookId,title.getText().trim(),author.getText().trim(),category.getText().trim(),copies));
            } else {
                if (!existing.id.equals(bookId) && findBook(bookId)!=null) { message("Book ID already exists."); return; }
                int borrowed = existing.totalCopies-existing.availableCopies;
                if (copies < borrowed) { message("Total copies cannot be less than copies currently borrowed ("+borrowed+")."); return; }
                existing.id=bookId; existing.title=title.getText().trim(); existing.author=author.getText().trim(); existing.category=category.getText().trim();
                existing.totalCopies=copies; existing.availableCopies=copies-borrowed;
            }
            saveData(); refresh.run();
        } catch (IllegalArgumentException ex) { message("Enter valid book details and a whole number of copies (at least 1)."); }
    }

    // -------------------- MEMBERS --------------------
    private static void manageMembers(JPanel root) {
        JPanel panel = new JPanel(new BorderLayout(10,10)); panel.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        String[] cols={"Name","Email","Role"}; DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model); table.setRowHeight(24);
        for(User u:data.users) model.addRow(new Object[]{u.name,u.email,u instanceof Admin?"Admin":"Member"});
        panel.add(new JScrollPane(table),BorderLayout.CENTER); replaceCenter(root,panel);
    }

    // -------------------- BORROW / RETURN --------------------
    private static void borrowBook(JPanel root) {
        ArrayList<Book> availableBooks = new ArrayList<>();
        for(Book b:data.books) if(b.availableCopies>0) availableBooks.add(b);
        if(availableBooks.isEmpty()){message("No books are currently available.");return;}
        String[] choices=new String[availableBooks.size()];
        for(int i=0;i<availableBooks.size();i++){Book b=availableBooks.get(i);choices[i]=b.id+" - "+b.title+" ("+b.availableCopies+" available)";}
        String selected=(String)JOptionPane.showInputDialog(frame,"Choose a book to borrow:","Borrow Book",JOptionPane.QUESTION_MESSAGE,null,choices,choices[0]);
        if(selected==null)return;
        String id=selected.substring(0,selected.indexOf(" - ")); Book book=findBook(id);
        for(Loan loan:data.loans) if(loan.memberEmail.equalsIgnoreCase(currentUser.email)&&loan.bookId.equals(id)){message("You already have this book borrowed.");return;}
        if(book!=null&&book.availableCopies>0){book.availableCopies--;data.loans.add(new Loan(id,currentUser.email,LocalDate.now().toString()));saveData();message("Book borrowed successfully. Please return it to the library.");showHome(root);}
    }

    private static void showMyLoans(JPanel root) {
        JPanel panel=new JPanel(new BorderLayout(10,10));panel.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        String[] cols={"Book ID","Book Title","Borrow Date"};DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);table.setRowHeight(24);
        for(Loan loan:data.loans)if(loan.memberEmail.equalsIgnoreCase(currentUser.email)){Book b=findBook(loan.bookId);model.addRow(new Object[]{loan.bookId,b==null?"(Book unavailable)":b.title,loan.borrowDate});}
        JButton returnButton=new JButton("Return Selected Book");returnButton.addActionListener(e->{int r=table.getSelectedRow();if(r<0){message("Select a borrowed book first.");return;}String id=model.getValueAt(r,0).toString();returnLoan(id,currentUser.email);model.removeRow(r);});
        panel.add(new JScrollPane(table),BorderLayout.CENTER);panel.add(returnButton,BorderLayout.SOUTH);replaceCenter(root,panel);
    }

    private static void showAllLoans(JPanel root) {
        JPanel panel=new JPanel(new BorderLayout(10,10));panel.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        String[] cols={"Book ID","Book Title","Member Email","Borrow Date"};DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);table.setRowHeight(24);
        for(Loan loan:data.loans){Book b=findBook(loan.bookId);model.addRow(new Object[]{loan.bookId,b==null?"(Book unavailable)":b.title,loan.memberEmail,loan.borrowDate});}
        JButton returnButton=new JButton("Mark Selected as Returned");returnButton.addActionListener(e->{int r=table.getSelectedRow();if(r<0){message("Select a loan first.");return;}String id=model.getValueAt(r,0).toString();String email=model.getValueAt(r,2).toString();returnLoan(id,email);model.removeRow(r);});
        panel.add(new JScrollPane(table),BorderLayout.CENTER);panel.add(returnButton,BorderLayout.SOUTH);replaceCenter(root,panel);
    }

    private static void returnLoan(String bookId,String email){
        Iterator<Loan> it=data.loans.iterator();while(it.hasNext()){Loan loan=it.next();if(loan.bookId.equals(bookId)&&loan.memberEmail.equalsIgnoreCase(email)){Book b=findBook(bookId);if(b!=null)b.availableCopies++;it.remove();saveData();message("Book returned successfully.");return;}}
        message("The selected loan could not be found.");
    }

    // -------------------- HELPERS --------------------
    private static Book findBook(String id){for(Book b:data.books)if(b.id.equalsIgnoreCase(id))return b;return null;}
    private static boolean hasActiveLoan(String id){for(Loan l:data.loans)if(l.bookId.equalsIgnoreCase(id))return true;return false;}
    private static void replaceCenter(JPanel root,Component component){Component old=((BorderLayout)root.getLayout()).getLayoutComponent(BorderLayout.CENTER);if(old!=null)root.remove(old);root.add(component,BorderLayout.CENTER);root.revalidate();root.repaint();}
    private static void styleButton(JButton button){button.setBackground(new Color(34,92,66));button.setForeground(Color.WHITE);button.setFocusPainted(false);}
    private static void message(String text){JOptionPane.showMessageDialog(frame,text);}

    // -------------------- OOP MODEL CLASSES --------------------
    interface Borrowable { void borrowCopy(); void returnCopy(); }
    interface Identifiable { String getId(); }

    static abstract class User implements Serializable {
        private static final long serialVersionUID=1L;
        protected String name,email,password;
        User(String name,String email,String password){this.name=name;this.email=email;this.password=password;}
        public String getName(){return name;} public String getEmail(){return email;}
    }
    static class Admin extends User { private static final long serialVersionUID=1L; Admin(String n,String e,String p){super(n,e,p);} }
    static class Member extends User { private static final long serialVersionUID=1L; Member(String n,String e,String p){super(n,e,p);} }

    static class Book implements Serializable, Borrowable, Identifiable {
        private static final long serialVersionUID=1L;
        private String id,title,author,category; private int totalCopies,availableCopies;
        Book(String id,String title,String author,String category,int copies){this.id=id;this.title=title;this.author=author;this.category=category;this.totalCopies=copies;this.availableCopies=copies;}
        public String getId(){return id;} public void borrowCopy(){if(availableCopies>0)availableCopies--;} public void returnCopy(){if(availableCopies<totalCopies)availableCopies++;}
    }
    static class Loan implements Serializable {
        private static final long serialVersionUID=1L;
        private String bookId,memberEmail,borrowDate;
        Loan(String bookId,String memberEmail,String borrowDate){this.bookId=bookId;this.memberEmail=memberEmail;this.borrowDate=borrowDate;}
    }
    static class LibraryData implements Serializable {
        private static final long serialVersionUID=1L;
        ArrayList<User> users=new ArrayList<>(); ArrayList<Book> books=new ArrayList<>(); ArrayList<Loan> loans=new ArrayList<>();
    }
}
