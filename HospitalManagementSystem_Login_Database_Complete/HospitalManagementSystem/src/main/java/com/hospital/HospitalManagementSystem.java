package com.hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.Vector;

/**
 * Hospital Patient Management System - PROG209 academic project.
 * Configure MySQL credentials using environment variables HOSPITAL_DB_URL,
 * HOSPITAL_DB_USER and HOSPITAL_DB_PASSWORD before running.
 */
public class HospitalManagementSystem extends JFrame {
    private final String dbUrl = env("HOSPITAL_DB_URL",
            "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&serverTimezone=UTC");
    private final String dbUser = env("HOSPITAL_DB_USER", "root");
    private final String dbPassword = env("HOSPITAL_DB_PASSWORD", "");
    private final JLabel status = new JLabel("Ready");
    private final Color navy = new Color(28, 48, 78);
    private final Color pale = new Color(240, 245, 250);

    public HospitalManagementSystem(String loggedInUser, String role) {
        super("Hospital Patient Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("HOSPITAL PATIENT MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Tahoma", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Patient • Doctor • Appointment • Medical Record • Billing");
        subtitle.setForeground(new Color(220, 230, 242));
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);
        JPanel account = new JPanel(new GridLayout(2, 1, 0, 5));
        account.setOpaque(false);
        JLabel signedIn = new JLabel("Signed in: " + loggedInUser + " (" + role + ")");
        signedIn.setForeground(Color.WHITE);
        signedIn.setHorizontalAlignment(SwingConstants.RIGHT);
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(LoginFrame::new);
        });
        account.add(signedIn);
        account.add(logout);
        header.add(account, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", new DashboardPanel());
        tabs.addTab("Patients", new PatientPanel());
        tabs.addTab("Doctors", new DoctorPanel());
        tabs.addTab("Appointments", new AppointmentPanel());
        tabs.addTab("Medical Records", new MedicalRecordPanel());
        tabs.addTab("Billing", new BillingPanel());
        add(tabs, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        status.getAccessibleContext().setAccessibleName("Application status");
        add(status, BorderLayout.SOUTH);
        setVisible(true);
        checkDatabase();
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    private void checkDatabase() {
        try (Connection c = connect()) {
            status.setText("Database connected successfully.");
        } catch (SQLException ex) {
            status.setText("Database not connected. Check MySQL settings and run database/schema.sql.");
        }
    }

    private void showError(Exception ex) {
        status.setText("Operation failed: " + ex.getMessage());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Database / Input Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        status.setText(message);
        JOptionPane.showMessageDialog(this, message, "Hospital Management", JOptionPane.INFORMATION_MESSAGE);
    }

    private DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getAccessibleContext().setAccessibleName("Records table");
        return t;
    }

    private JPanel page(String titleText, String helpText) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(pale);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Tahoma", Font.BOLD, 20));
        JLabel help = new JLabel(helpText);
        help.setFont(new Font("Tahoma", Font.PLAIN, 12));
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 5));
        top.setOpaque(false);
        top.add(title);
        top.add(help);
        p.add(top, BorderLayout.NORTH);
        return p;
    }

    private JTextField field(JPanel form, String label) {
        JLabel l = new JLabel(label);
        JTextField f = new JTextField(18);
        l.setLabelFor(f);
        f.getAccessibleContext().setAccessibleName(label);
        form.add(l);
        form.add(f);
        return f;
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(true);
        b.getAccessibleContext().setAccessibleName(text);
        return b;
    }

    private class DashboardPanel extends JPanel {
        DashboardPanel() {
            super(new BorderLayout(15, 15));
            setBackground(pale);
            setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            JLabel welcome = new JLabel("<html><h1>Welcome to the Hospital Management System</h1>"
                    + "<p>Use the tabs to manage hospital operations.</p></html>");
            welcome.getAccessibleContext().setAccessibleName("Welcome message");
            add(welcome, BorderLayout.NORTH);

            JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
            cards.setOpaque(false);
            cards.add(statCard("PATIENTS", "SELECT COUNT(*) FROM patients"));
            cards.add(statCard("DOCTORS", "SELECT COUNT(*) FROM doctors"));
            cards.add(statCard("APPOINTMENTS", "SELECT COUNT(*) FROM appointments"));
            cards.add(statCard("UNPAID BILLS", "SELECT COUNT(*) FROM bills WHERE payment_status <> 'PAID'"));
            add(cards, BorderLayout.CENTER);

            JButton refresh = button("Refresh dashboard");
            refresh.addActionListener(e -> {
                removeAll(); revalidate(); repaint();
                add(welcome, BorderLayout.NORTH);
                JPanel refreshed = new JPanel(new GridLayout(2, 2, 15, 15));
                refreshed.setOpaque(false);
                refreshed.add(statCard("PATIENTS", "SELECT COUNT(*) FROM patients"));
                refreshed.add(statCard("DOCTORS", "SELECT COUNT(*) FROM doctors"));
                refreshed.add(statCard("APPOINTMENTS", "SELECT COUNT(*) FROM appointments"));
                refreshed.add(statCard("UNPAID BILLS", "SELECT COUNT(*) FROM bills WHERE payment_status <> 'PAID'"));
                add(refreshed, BorderLayout.CENTER); add(refresh, BorderLayout.SOUTH);
                revalidate(); repaint();
            });
            add(refresh, BorderLayout.SOUTH);
        }
        private JPanel statCard(String caption, String sql) {
            JPanel card = new JPanel(new GridLayout(2, 1, 0, 8));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(210, 220, 230)),
                    BorderFactory.createEmptyBorder(18, 18, 18, 18)));
            JLabel c = new JLabel(caption);
            c.setFont(new Font("Tahoma", Font.BOLD, 13));
            JLabel value = new JLabel(count(sql));
            value.setFont(new Font("Tahoma", Font.BOLD, 30));
            card.add(c); card.add(value);
            return card;
        }
        private String count(String sql) {
            try (Connection c = connect(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
                return r.next() ? r.getString(1) : "0";
            } catch (SQLException e) { return "—"; }
        }
    }

    private class PatientPanel extends JPanel {
        private final DefaultTableModel data = model("ID", "Patient No.", "First name", "Last name", "Phone", "Email", "Gender", "Date of birth");
        private final JTable grid = table(data);
        private final JTextField first = new JTextField(12), last = new JTextField(12),
                phone = new JTextField(12), email = new JTextField(14), dob = new JTextField(10);
        private final JComboBox<String> gender = new JComboBox<>(new String[]{"Female", "Male", "Other", "Prefer not to say"});
        PatientPanel() {
            super(new BorderLayout(10, 10));
            JPanel p = page("Patient Management", "Register, search, update and remove patient records.");
            add(p, BorderLayout.NORTH);
            JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
            form.setBorder(BorderFactory.createTitledBorder("Patient details"));
            addField(form, "First name", first); addField(form, "Last name", last);
            addField(form, "Phone", phone); addField(form, "Email", email);
            addField(form, "Date of birth (YYYY-MM-DD)", dob);
            form.add(new JLabel("Gender")); form.add(gender);
            JButton save = button("Register patient"), update = button("Update selected"),
                    delete = button("Delete selected"), refresh = button("Refresh");
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
            actions.add(save); actions.add(update); actions.add(delete); actions.add(refresh);
            JPanel north = new JPanel(new BorderLayout()); north.add(form, BorderLayout.CENTER); north.add(actions, BorderLayout.SOUTH);
            add(north, BorderLayout.CENTER);
            add(new JScrollPane(grid), BorderLayout.SOUTH);
            grid.setPreferredScrollableViewportSize(new Dimension(850, 260));
            save.addActionListener(e -> insert());
            update.addActionListener(e -> update());
            delete.addActionListener(e -> delete());
            refresh.addActionListener(e -> load());
            grid.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int r = grid.getSelectedRow(); if (r >= 0) {
                        first.setText(data.getValueAt(r,2).toString()); last.setText(data.getValueAt(r,3).toString());
                        phone.setText(data.getValueAt(r,4).toString()); email.setText(data.getValueAt(r,5).toString());
                        gender.setSelectedItem(data.getValueAt(r,6).toString()); dob.setText(data.getValueAt(r,7).toString());
                    }
                }
            });
            load();
        }
        private void addField(JPanel p, String name, JTextField f) { JLabel l = new JLabel(name); l.setLabelFor(f); p.add(l); p.add(f); }
        private void insert() {
            if (first.getText().isBlank() || last.getText().isBlank()) { showInfo("First name and last name are required."); return; }
            String sql = "INSERT INTO patients(patient_number,first_name,last_name,phone,email,gender,date_of_birth) VALUES(?,?,?,?,?,?,?)";
            try (Connection c=connect(); PreparedStatement s=c.prepareStatement(sql)) {
                s.setString(1, "PT-" + System.currentTimeMillis()); s.setString(2,first.getText().trim());
                s.setString(3,last.getText().trim()); s.setString(4,phone.getText().trim());
                s.setString(5,email.getText().trim()); s.setString(6,gender.getSelectedItem().toString());
                s.setDate(7, dob.getText().isBlank()?null:Date.valueOf(LocalDate.parse(dob.getText().trim())));
                s.executeUpdate(); clear(); load(); showInfo("Patient registered.");
            } catch(Exception ex) { showError(ex); }
        }
        private void update() {
            int r=grid.getSelectedRow(); if(r<0){showInfo("Select a patient first.");return;}
            String sql="UPDATE patients SET first_name=?,last_name=?,phone=?,email=?,gender=?,date_of_birth=? WHERE id=?";
            try(Connection c=connect();PreparedStatement s=c.prepareStatement(sql)){
                s.setString(1,first.getText().trim());s.setString(2,last.getText().trim());s.setString(3,phone.getText().trim());
                s.setString(4,email.getText().trim());s.setString(5,gender.getSelectedItem().toString());
                s.setDate(6,dob.getText().isBlank()?null:Date.valueOf(LocalDate.parse(dob.getText().trim())));
                s.setInt(7,Integer.parseInt(data.getValueAt(r,0).toString()));s.executeUpdate();load();showInfo("Patient updated.");
            }catch(Exception ex){showError(ex);}
        }
        private void delete() {
            int r=grid.getSelectedRow();if(r<0){showInfo("Select a patient first.");return;}
            if(JOptionPane.showConfirmDialog(this,"Delete selected patient? Related records may prevent deletion.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try(Connection c=connect();PreparedStatement s=c.prepareStatement("DELETE FROM patients WHERE id=?")){
                s.setInt(1,Integer.parseInt(data.getValueAt(r,0).toString()));s.executeUpdate();load();showInfo("Patient deleted.");
            }catch(Exception ex){showError(ex);}
        }
        private void clear(){first.setText("");last.setText("");phone.setText("");email.setText("");dob.setText("");}
        private void load(){
            data.setRowCount(0);
            try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id,patient_number,first_name,last_name,COALESCE(phone,''),COALESCE(email,''),gender,COALESCE(date_of_birth,'') FROM patients ORDER BY id DESC")){
                while(r.next()){Vector<Object> v=new Vector<>();for(int i=1;i<=8;i++)v.add(r.getObject(i));data.addRow(v);}
            }catch(SQLException ex){status.setText("Patient list unavailable: "+ex.getMessage());}
        }
    }

    private class DoctorPanel extends JPanel {
        private final DefaultTableModel data=model("ID","Doctor No.","First name","Last name","Specialization","Phone","Email");
        private final JTable grid=table(data);
        private final JTextField first=new JTextField(12),last=new JTextField(12),specialty=new JTextField(12),phone=new JTextField(12),email=new JTextField(12);
        DoctorPanel(){
            super(new BorderLayout(10,10));add(page("Doctor Management","Add and review the hospital doctor directory."),BorderLayout.NORTH);
            JPanel form=new JPanel(new GridLayout(0,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Doctor details"));
            addField(form,"First name",first);addField(form,"Last name",last);addField(form,"Specialization",specialty);addField(form,"Phone",phone);addField(form,"Email",email);
            JButton save=button("Add doctor"),refresh=button("Refresh");
            JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.add(save);actions.add(refresh);
            JPanel top=new JPanel(new BorderLayout());top.add(form);top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.CENTER);
            add(new JScrollPane(grid),BorderLayout.SOUTH);grid.setPreferredScrollableViewportSize(new Dimension(850,300));
            save.addActionListener(e->save());refresh.addActionListener(e->load());load();
        }
        private void addField(JPanel p,String n,JTextField f){JLabel l=new JLabel(n);l.setLabelFor(f);p.add(l);p.add(f);}
        private void save(){if(first.getText().isBlank()||last.getText().isBlank()||specialty.getText().isBlank()){showInfo("Name and specialization are required.");return;}
            try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO doctors(doctor_number,first_name,last_name,specialization,phone,email) VALUES(?,?,?,?,?,?)")){
                s.setString(1,"DR-"+System.currentTimeMillis());s.setString(2,first.getText().trim());s.setString(3,last.getText().trim());
                s.setString(4,specialty.getText().trim());s.setString(5,phone.getText().trim());s.setString(6,email.getText().trim());
                s.executeUpdate();load();showInfo("Doctor added.");
            }catch(Exception ex){showError(ex);}
        }
        private void load(){data.setRowCount(0);try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT id,doctor_number,first_name,last_name,specialization,COALESCE(phone,''),COALESCE(email,'') FROM doctors ORDER BY id DESC")){
            while(r.next()){Vector<Object> v=new Vector<>();for(int i=1;i<=7;i++)v.add(r.getObject(i));data.addRow(v);}
        }catch(SQLException ex){status.setText("Doctor list unavailable: "+ex.getMessage());}}
    }

    private class AppointmentPanel extends JPanel {
        private final DefaultTableModel data=model("ID","Patient","Doctor","Date","Time","Status","Reason");
        private final JTable grid=table(data);
        private final JTextField patientId=new JTextField(7),doctorId=new JTextField(7),date=new JTextField(10),time=new JTextField(8),reason=new JTextField(18);
        private final JComboBox<String> state=new JComboBox<>(new String[]{"SCHEDULED","COMPLETED","CANCELLED"});
        AppointmentPanel(){
            super(new BorderLayout(10,10));add(page("Appointment Management","Schedule appointments using existing patient and doctor IDs."),BorderLayout.NORTH);
            JPanel form=new JPanel(new GridLayout(0,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Appointment details"));
            addField(form,"Patient ID",patientId);addField(form,"Doctor ID",doctorId);addField(form,"Date (YYYY-MM-DD)",date);addField(form,"Time (HH:MM)",time);
            addField(form,"Reason",reason);form.add(new JLabel("Status"));form.add(state);
            JButton save=button("Schedule appointment"),refresh=button("Refresh");
            JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.add(save);actions.add(refresh);
            JPanel top=new JPanel(new BorderLayout());top.add(form);top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.CENTER);
            add(new JScrollPane(grid),BorderLayout.SOUTH);grid.setPreferredScrollableViewportSize(new Dimension(850,300));
            save.addActionListener(e->save());refresh.addActionListener(e->load());load();
        }
        private void addField(JPanel p,String n,JTextField f){JLabel l=new JLabel(n);l.setLabelFor(f);p.add(l);p.add(f);}
        private void save(){try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO appointments(patient_id,doctor_id,appointment_date,appointment_time,status,reason) VALUES(?,?,?,?,?,?)")){
            s.setInt(1,Integer.parseInt(patientId.getText().trim()));s.setInt(2,Integer.parseInt(doctorId.getText().trim()));
            s.setDate(3,Date.valueOf(date.getText().trim()));s.setTime(4,Time.valueOf(time.getText().trim().length()==5?time.getText().trim()+":00":time.getText().trim()));
            s.setString(5,state.getSelectedItem().toString());s.setString(6,reason.getText().trim());s.executeUpdate();load();showInfo("Appointment scheduled.");
        }catch(Exception ex){showError(ex);}}
        private void load(){data.setRowCount(0);String q="SELECT a.id,CONCAT(p.first_name,' ',p.last_name),CONCAT(d.first_name,' ',d.last_name),a.appointment_date,a.appointment_time,a.status,COALESCE(a.reason,'') FROM appointments a JOIN patients p ON p.id=a.patient_id JOIN doctors d ON d.id=a.doctor_id ORDER BY a.appointment_date DESC";
            try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery(q)){while(r.next()){Vector<Object> v=new Vector<>();for(int i=1;i<=7;i++)v.add(r.getObject(i));data.addRow(v);}}
            catch(SQLException ex){status.setText("Appointment list unavailable: "+ex.getMessage());}}
    }

    private class MedicalRecordPanel extends JPanel {
        private final DefaultTableModel data=model("ID","Patient","Doctor","Visit date","Diagnosis","Treatment");
        private final JTable grid=table(data);
        private final JTextField patient=new JTextField(7),doctor=new JTextField(7),date=new JTextField(10),diagnosis=new JTextField(18),treatment=new JTextField(18);
        MedicalRecordPanel(){
            super(new BorderLayout(10,10));add(page("Medical Records","Store a diagnosis and treatment note linked to a patient and doctor."),BorderLayout.NORTH);
            JPanel form=new JPanel(new GridLayout(0,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Medical record"));
            addField(form,"Patient ID",patient);addField(form,"Doctor ID",doctor);addField(form,"Visit date (YYYY-MM-DD)",date);addField(form,"Diagnosis",diagnosis);addField(form,"Treatment",treatment);
            JButton save=button("Save medical record"),refresh=button("Refresh");JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.add(save);actions.add(refresh);
            JPanel top=new JPanel(new BorderLayout());top.add(form);top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.CENTER);
            add(new JScrollPane(grid),BorderLayout.SOUTH);grid.setPreferredScrollableViewportSize(new Dimension(850,300));
            save.addActionListener(e->save());refresh.addActionListener(e->load());load();
        }
        private void addField(JPanel p,String n,JTextField f){JLabel l=new JLabel(n);l.setLabelFor(f);p.add(l);p.add(f);}
        private void save(){try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO medical_records(patient_id,doctor_id,visit_date,diagnosis,treatment) VALUES(?,?,?,?,?)")){
            s.setInt(1,Integer.parseInt(patient.getText().trim()));s.setInt(2,Integer.parseInt(doctor.getText().trim()));s.setDate(3,Date.valueOf(date.getText().trim()));
            s.setString(4,diagnosis.getText().trim());s.setString(5,treatment.getText().trim());s.executeUpdate();load();showInfo("Medical record saved.");
        }catch(Exception ex){showError(ex);}}
        private void load(){data.setRowCount(0);String q="SELECT m.id,CONCAT(p.first_name,' ',p.last_name),CONCAT(d.first_name,' ',d.last_name),m.visit_date,m.diagnosis,m.treatment FROM medical_records m JOIN patients p ON p.id=m.patient_id JOIN doctors d ON d.id=m.doctor_id ORDER BY m.visit_date DESC";
            try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery(q)){while(r.next()){Vector<Object> v=new Vector<>();for(int i=1;i<=6;i++)v.add(r.getObject(i));data.addRow(v);}}
            catch(SQLException ex){status.setText("Medical records unavailable: "+ex.getMessage());}}
    }

    private class BillingPanel extends JPanel {
        private final DefaultTableModel data=model("ID","Patient","Bill date","Description","Amount","Payment status");
        private final JTable grid=table(data);
        private final JTextField patient=new JTextField(7),date=new JTextField(10),description=new JTextField(18),amount=new JTextField(9);
        private final JComboBox<String> state=new JComboBox<>(new String[]{"UNPAID","PARTIAL","PAID"});
        BillingPanel(){
            super(new BorderLayout(10,10));add(page("Billing and Payments","Create patient bills and update their payment status."),BorderLayout.NORTH);
            JPanel form=new JPanel(new GridLayout(0,4,8,8));form.setBorder(BorderFactory.createTitledBorder("Bill details"));
            addField(form,"Patient ID",patient);addField(form,"Bill date (YYYY-MM-DD)",date);addField(form,"Description",description);addField(form,"Amount",amount);
            form.add(new JLabel("Payment status"));form.add(state);
            JButton save=button("Create bill"),refresh=button("Refresh");JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.add(save);actions.add(refresh);
            JPanel top=new JPanel(new BorderLayout());top.add(form);top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.CENTER);
            add(new JScrollPane(grid),BorderLayout.SOUTH);grid.setPreferredScrollableViewportSize(new Dimension(850,300));
            save.addActionListener(e->save());refresh.addActionListener(e->load());load();
        }
        private void addField(JPanel p,String n,JTextField f){JLabel l=new JLabel(n);l.setLabelFor(f);p.add(l);p.add(f);}
        private void save(){try(Connection c=connect();PreparedStatement s=c.prepareStatement("INSERT INTO bills(patient_id,bill_date,description,amount,payment_status) VALUES(?,?,?,?,?)")){
            s.setInt(1,Integer.parseInt(patient.getText().trim()));s.setDate(2,Date.valueOf(date.getText().trim()));s.setString(3,description.getText().trim());
            s.setBigDecimal(4,new java.math.BigDecimal(amount.getText().trim()));s.setString(5,state.getSelectedItem().toString());s.executeUpdate();load();showInfo("Bill created.");
        }catch(Exception ex){showError(ex);}}
        private void load(){data.setRowCount(0);String q="SELECT b.id,CONCAT(p.first_name,' ',p.last_name),b.bill_date,b.description,b.amount,b.payment_status FROM bills b JOIN patients p ON p.id=b.patient_id ORDER BY b.bill_date DESC";
            try(Connection c=connect();Statement s=c.createStatement();ResultSet r=s.executeQuery(q)){while(r.next()){Vector<Object> v=new Vector<>();for(int i=1;i<=6;i++)v.add(r.getObject(i));data.addRow(v);}}
            catch(SQLException ex){status.setText("Billing list unavailable: "+ex.getMessage());}}
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new LoginFrame();
        });
    }
}
