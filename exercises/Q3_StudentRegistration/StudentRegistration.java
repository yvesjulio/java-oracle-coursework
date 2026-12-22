package Q3_StudentRegistration;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StudentRegistration {
    public static void main(String[] args) {
        JFrame studentJ = new JFrame("Student Registration System");
        studentJ.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel FirstNlabel = new JLabel("First Name");
        JTextField FirstNfield = new JTextField();

        JLabel LastNlabel = new JLabel("Last Name");
        JTextField LastNfield = new JTextField();

        JLabel dobLabel = new JLabel("Date of Birth");
        JTextField dobfield = new JTextField();

        JLabel geLabel = new JLabel("Gender");
        JRadioButton malecheck = new JRadioButton("Male", true);
        JRadioButton femalecheck = new JRadioButton("Female");
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(malecheck);
        genderGroup.add(femalecheck);

        JPanel grouPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        grouPanel.add(malecheck);
        grouPanel.add(femalecheck);

        JLabel coursLabel = new JLabel("Select Course");
        String[] course = {"Java", "Python", "C++"};
        JComboBox<String> courSelection = new JComboBox<>(course);

        JLabel feeslabel = new JLabel("Fees");
        JTextField feesfield = new JTextField();
        feesfield.setEditable(false);
        feesfield.setText("5000 RWF"); // default for Java

        JCheckBox TCcheckbox = new JCheckBox("Terms and conditions are applied");
        JButton savebutton = new JButton("Save");

        JPanel Spanel = new JPanel(new GridLayout(0, 2, 10, 10));
        Spanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        Spanel.add(FirstNlabel);
        Spanel.add(FirstNfield);
        Spanel.add(LastNlabel);
        Spanel.add(LastNfield);
        Spanel.add(dobLabel);
        Spanel.add(dobfield);
        Spanel.add(geLabel);
        Spanel.add(grouPanel);
        Spanel.add(coursLabel);
        Spanel.add(courSelection);
        Spanel.add(feeslabel);
        Spanel.add(feesfield);
        Spanel.add(TCcheckbox);
        Spanel.add(new JLabel(""));
        Spanel.add(new JLabel(""));
        Spanel.add(savebutton);

        studentJ.add(Spanel);
        studentJ.pack();
        studentJ.setLocationRelativeTo(null);
        studentJ.setVisible(true);

        // Focus Listener for DOB
        dobfield.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                dobfield.setBackground(Color.YELLOW);
            }

            @Override
            public void focusLost(FocusEvent e) {
                dobfield.setBackground(Color.WHITE);
                if (dobfield.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(studentJ, "Please fill out your Date of Birth.");
                }
            }
        });

        // Item Listener for Course selection
        courSelection.addItemListener(ev -> {
            if (ev.getStateChange() == ItemEvent.SELECTED) {
                String selectedcourse = (String) courSelection.getSelectedItem();
                if ("Java".equals(selectedcourse)) {
                    feesfield.setText("5000 RWF");
                } else if ("Python".equals(selectedcourse)) {
                    feesfield.setText("450 RWF");
                } else {
                    feesfield.setText("400 RWF");
                }
            }
        });

        // Action Listener for Save button
        savebutton.addActionListener(e -> {
            String firstName = FirstNfield.getText().trim();
            String lastName = LastNfield.getText().trim();
            String dob = dobfield.getText().trim();
            String gender = malecheck.isSelected() ? "Male" : "Female";
            String selectedcourse = (String) courSelection.getSelectedItem();
            String fees = feesfield.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty()) {
                JOptionPane.showMessageDialog(studentJ, "Please fill in First and Last Name.");
                return;
            }

            if (dob.isEmpty()) {
                JOptionPane.showMessageDialog(studentJ, "Please fill out your Date of Birth.");
                dobfield.requestFocusInWindow();
                return;
            }

            if (!TCcheckbox.isSelected()) {
                JOptionPane.showMessageDialog(studentJ, "You must accept the Terms and Conditions to proceed.");
                return;
            }

            // Save to database
            try {
                Connection conn = DatabaseConnection.getConnection();
                if (conn == null) {
                    JOptionPane.showMessageDialog(studentJ, "Failed to connect to Database!");
                    return;
                }

                String sql = "INSERT INTO student_registration (first_name, last_name, dob, gender, course, fees) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, firstName);
                pstmt.setString(2, lastName);
                pstmt.setString(3, dob);
                pstmt.setString(4, gender);
                pstmt.setString(5, selectedcourse);
                pstmt.setString(6, fees);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(studentJ, "Registration Saved Successfully!");
                    FirstNfield.setText("");
                    LastNfield.setText("");
                    dobfield.setText("");
                    TCcheckbox.setSelected(false);
                }

                pstmt.close();
                conn.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(studentJ, "Error saving: " + ex.getMessage());
            }
        });
    }
}
