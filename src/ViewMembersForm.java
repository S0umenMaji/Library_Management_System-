import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ViewMembersForm extends JFrame {
    private JTable membersTable;
    private DefaultTableModel tableModel;
    private MemberDAO memberDAO;

    public ViewMembersForm() {
        memberDAO = new MemberDAO();
        initializeComponents();
        loadMembers();
        setIconImage(new ImageIcon("images/app_icon.png").getImage());
        setTitle("View Members");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {
        String[] columnNames = {"ID", "Name", "Email", "Phone", "Address"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        membersTable = new JTable(tableModel);
        add(new JScrollPane(membersTable), BorderLayout.CENTER);
    }

    private void loadMembers() {
        try {
            List<Member> members = memberDAO.getAllMembers();
            tableModel.setRowCount(0);

            for (Member member : members) {
                Object[] rowData = {
                        member.getMemberId(),
                        member.getName(),
                        member.getEmail(),
                        member.getPhone(),
                        member.getAddress()
                };
                tableModel.addRow(rowData);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load members: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
