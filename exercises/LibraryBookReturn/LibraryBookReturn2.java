import javax.swing.*;
import java.awt.*;
import java.lang.ProcessHandle.Info;
import  java.time.*;
import java.lang.*;

public class LibraryBookReturn2 {

    public static void main(String[] args) {

        JFrame rFrame = new JFrame("Library Book Return");

        JLabel Borrowingid = new JLabel("Borrowing ID:");
        JTextField Borrowingidfld = new JTextField();

        JLabel Returndate = new JLabel("Actual Return Date (YYYY-MM-DD):");
        JTextField Returndatefld = new JTextField();

        JButton Process = new JButton("Process Return");
        JButton Clear = new JButton("Clear");

        JPanel rPanel = new JPanel(new GridLayout(3, 2, 10, 20));

        rPanel.add(Borrowingid);
        rPanel.add(Borrowingidfld);

        rPanel.add(Returndate);
        rPanel.add(Returndatefld);

        rPanel.add(Process);
        rPanel.add(Clear);

        // Clear button
        Clear.addActionListener(e -> {
          
            Borrowingidfld.setText("");
            Returndatefld.setText("");
           // System.out.println(""+borrowingid );
            //System.out.println(""+retuDate);

        });
        
        Process.addActionListener(e -> {
            try {
                int borrowId = Integer.parseInt(Borrowingidfld.getText().trim());
                // Process the return using borrowId
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(rFrame, "Enter a valid Borrowing ID.");
            }
        });

        rFrame.add(rPanel);

        rFrame.setSize(500, 250);
        rFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        rFrame.setLocationRelativeTo(null);
        rFrame.setVisible(true);

    }

    private static LocalDate parseDate(String trim) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'parseDate'");
    }
}
