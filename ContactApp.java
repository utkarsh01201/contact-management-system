import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ContactApp extends JFrame {

    // ---------- DB CONFIG ----------
    static final String URL  = "jdbc:mysql://localhost:3306/contact_db";
    static final String USER = "root";
    static final String PASS = "Utkarsh620";

    // ---------- UI FIELDS ----------
    JTextField tfSearch;
    JTable table;
    DefaultTableModel model;
    JLabel statusLabel;

    // Colors
    static final Color BG      = new Color(15, 20, 40);
    static final Color SIDEBAR = new Color(20, 28, 58);
    static final Color CARD    = new Color(25, 35, 70);
    static final Color ACCENT  = new Color(99, 102, 241);
    static final Color TXT     = new Color(226, 232, 240);
    static final Color MUTED   = new Color(100, 116, 139);
    static final Color SUCCESS = new Color(34, 197, 94);
    static final Color DANGER  = new Color(239, 68, 68);
    static final Color WARNING = new Color(234, 179, 8);

    public ContactApp() {
        setTitle("Contact Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildCenter(), BorderLayout.CENTER);
        loadContacts("");
        setVisible(true);
    }

    // ===== SIDEBAR =====
    JPanel buildSidebar() {
        JPanel p = new JPanel();
        p.setBackground(SIDEBAR);
        p.setPreferredSize(new Dimension(220, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(30, 15, 20, 15));

        JLabel logo = new JLabel("📒 Contacts");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(ACCENT);
        logo.setAlignmentX(CENTER_ALIGNMENT);
        p.add(logo);

        p.add(Box.createVerticalStrut(6));
        JLabel sub = new JLabel("Management System");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        p.add(sub);

        p.add(Box.createVerticalStrut(28));
        JSeparator sep = new JSeparator();
        sep.setForeground(CARD);
        sep.setMaximumSize(new Dimension(200, 1));
        p.add(sep);
        p.add(Box.createVerticalStrut(20));

        p.add(sideBtn("➕  Add Contact",    ACCENT,  e -> showForm(false)));
        p.add(Box.createVerticalStrut(10));
        p.add(sideBtn("✏️  Edit Contact",   WARNING, e -> editSelected()));
        p.add(Box.createVerticalStrut(10));
        p.add(sideBtn("🗑️  Delete Contact", DANGER,  e -> deleteSelected()));
        p.add(Box.createVerticalStrut(10));
        p.add(sideBtn("🔄  Refresh",        SUCCESS, e -> { tfSearch.setText(""); loadContacts(""); }));

        p.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("© 2024 ContactApp");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setForeground(MUTED);
        footer.setAlignmentX(CENTER_ALIGNMENT);
        p.add(footer);
        return p;
    }

    JButton sideBtn(String text, Color clr, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(clr);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(190, 38));
        b.setAlignmentX(CENTER_ALIGNMENT);
        b.addActionListener(al);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(clr.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(clr); }
        });
        return b;
    }

    // ===== CENTER =====
    JPanel buildCenter() {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(BG);
        c.add(buildTopBar(), BorderLayout.NORTH);
        c.add(buildTable(), BorderLayout.CENTER);
        c.add(buildStatus(), BorderLayout.SOUTH);
        return c;
    }

    JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(BG);
        top.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel("All Contacts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TXT);
        top.add(title, BorderLayout.WEST);

        JPanel sp = new JPanel(new BorderLayout(6, 0));
        sp.setBackground(BG);
        tfSearch = styledField();
        sp.add(tfSearch, BorderLayout.CENTER);
        JButton btnS = new JButton("🔍 Search");
        btnS.setBackground(ACCENT); btnS.setForeground(Color.WHITE);
        btnS.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnS.setBorderPainted(false); btnS.setFocusPainted(false);
        btnS.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnS.addActionListener(e -> loadContacts(tfSearch.getText().trim()));
        sp.add(btnS, BorderLayout.EAST);
        top.add(sp, BorderLayout.EAST);
        return top;
    }

    JScrollPane buildTable() {
        String[] cols = {"S.No", "Name", "Phone", "Email"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setBackground(CARD);
        table.setForeground(TXT);
        table.setGridColor(new Color(40, 50, 80));
        table.setSelectionBackground(new Color(99, 102, 241, 120));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(30, 40, 80));
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(0).setMinWidth(50);
        DefaultTableCellRenderer cr = new DefaultTableCellRenderer();
        cr.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(cr);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(CARD);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        return scroll;
    }

    JPanel buildStatus() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(SIDEBAR);
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(MUTED);
        p.add(statusLabel);
        return p;
    }

    // ===== DB =====
    Connection getConn() throws SQLException { return DriverManager.getConnection(URL, USER, PASS); }

    void loadContacts(String search) {
        model.setRowCount(0);
        try (Connection c = getConn()) {
            String sql = search.isEmpty()
                ? "SELECT id,name,phone,email FROM contacts ORDER BY id"
                : "SELECT id,name,phone,email FROM contacts WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY id";
            PreparedStatement ps = c.prepareStatement(sql);
            if (!search.isEmpty()) {
                String q = "%" + search + "%";
                ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            }
            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)});
                count++;
            }
            status("Showing " + count + " contact(s)", MUTED);
        } catch (SQLException ex) { status("DB Error: " + ex.getMessage(), DANGER); }
    }

    void addContact(String name, String phone, String email) {
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement("INSERT INTO contacts(name,phone,email) VALUES(?,?,?)")) {
            ps.setString(1, name); ps.setString(2, phone); ps.setString(3, email);
            ps.executeUpdate();
            loadContacts(""); status("Contact added!", SUCCESS);
        } catch (SQLException ex) { status("Error: " + ex.getMessage(), DANGER); }
    }

    void updateContact(int id, String name, String phone, String email) {
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement("UPDATE contacts SET name=?,phone=?,email=? WHERE id=?")) {
            ps.setString(1, name); ps.setString(2, phone); ps.setString(3, email); ps.setInt(4, id);
            ps.executeUpdate();
            loadContacts(""); status("Contact updated!", WARNING);
        } catch (SQLException ex) { status("Error: " + ex.getMessage(), DANGER); }
    }

    void deleteContact(int id) {
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement("DELETE FROM contacts WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadContacts(""); status("Contact deleted.", DANGER);
        } catch (SQLException ex) { status("Error: " + ex.getMessage(), DANGER); }
    }

    // ===== ACTIONS =====
    void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a contact to edit.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        int id       = (int)    model.getValueAt(row, 0);
        String name  = (String) model.getValueAt(row, 1);
        String phone = (String) model.getValueAt(row, 2);
        String email = (String) model.getValueAt(row, 3);
        showForm(true, id, name, phone, email);
    }

    void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a contact to delete.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        int id    = (int)    model.getValueAt(row, 0);
        String nm = (String) model.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete contact: " + nm + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) deleteContact(id);
    }

    void showForm(boolean isEdit) { showForm(isEdit, -1, "", "", ""); }

    void showForm(boolean isEdit, int id, String name, String phone, String email) {
        JDialog dlg = new JDialog(this, isEdit ? "Edit Contact" : "Add New Contact", true);
        dlg.setSize(400, 300);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(7, 4, 7, 4); g.weightx = 1;

        JLabel heading = new JLabel(isEdit ? "✏️  Edit Contact" : "➕  New Contact");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        heading.setForeground(ACCENT);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; p.add(heading, g);

        g.gridwidth = 1;
        JTextField fName  = formField(name);
        JTextField fPhone = formField(phone);
        JTextField fEmail = formField(email);

        g.gridy = 1; g.gridx = 0; p.add(formLabel("Name"),  g); g.gridx = 1; p.add(fName,  g);
        g.gridy = 2; g.gridx = 0; p.add(formLabel("Phone"), g); g.gridx = 1; p.add(fPhone, g);
        g.gridy = 3; g.gridx = 0; p.add(formLabel("Email"), g); g.gridx = 1; p.add(fEmail, g);

        JButton save = new JButton(isEdit ? "Update" : "Save");
        save.setBackground(ACCENT); save.setForeground(Color.WHITE);
        save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        save.setBorderPainted(false); save.setFocusPainted(false);
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        save.addActionListener(e -> {
            String n = fName.getText().trim(), ph = fPhone.getText().trim(), em = fEmail.getText().trim();
            if (n.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Name is required."); return; }
            if (isEdit) updateContact(id, n, ph, em); else addContact(n, ph, em);
            dlg.dispose();
        });

        JButton cancel = new JButton("Cancel");
        cancel.setBackground(new Color(50, 60, 90)); cancel.setForeground(TXT);
        cancel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancel.setBorderPainted(false); cancel.setFocusPainted(false);
        cancel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancel.addActionListener(e -> dlg.dispose());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setBackground(CARD); btns.add(cancel); btns.add(save);

        g.gridy = 4; g.gridx = 0; g.gridwidth = 2; g.insets = new Insets(14, 4, 0, 4);
        p.add(btns, g);
        dlg.setContentPane(p);
        dlg.setVisible(true);
    }

    JTextField styledField() {
        JTextField f = new JTextField(18);
        f.setBackground(CARD); f.setForeground(TXT); f.setCaretColor(TXT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 70, 110), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    JTextField formField(String val) {
        JTextField f = new JTextField(val, 18);
        f.setBackground(new Color(20, 28, 58)); f.setForeground(TXT); f.setCaretColor(TXT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(MUTED);
        return l;
    }

    void status(String msg, Color clr) {
        statusLabel.setText("  " + msg);
        statusLabel.setForeground(clr);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(ContactApp::new);
    }
}
