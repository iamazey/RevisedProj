/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author azey2
 */
import java.awt.Color;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;


public class LoginFrame extends JFrame {


private JTextField usernameField;
private JPasswordField passwordField;


public LoginFrame() {
super("Login Page");
setSize(350, 200);
setLocationRelativeTo(null);
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
initComponents();
}


private void initComponents() {
JPanel panel = new JPanel(new GridLayout(4, 4, 5, 5));
panel.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));


JLabel lblUser = new JLabel("Username:");
lblUser.setFont(new Font("Arial", Font.BOLD, 20));

JLabel lblPass = new JLabel("Password:");
lblPass.setFont(new Font("Arial", Font.BOLD, 20));



usernameField = new JTextField();
passwordField = new JPasswordField();


JButton btnLogin = new JButton("Login");
btnLogin.setBackground(Color.BLACK);
btnLogin.setForeground(Color.WHITE);  
btnLogin.addActionListener(this::onLogin);


    panel.add(lblUser);
    panel.add(usernameField);
    panel.add(lblPass);
    panel.add(passwordField);
    panel.add(new JLabel());
    panel.add(btnLogin);


    add(panel);
}


    private void onLogin(ActionEvent e) {
    String user = usernameField.getText().trim();
    String pass = new String(passwordField.getPassword()).trim();


    if (user.equals("admin") && pass.equals("1234")) {
    dispose();


    MainDashboard main = new MainDashboard();
    main.setVisible(true);
    
    } else {
    JOptionPane.showMessageDialog(this, "Invalid username or password please try again. ");
        }
    }
}
