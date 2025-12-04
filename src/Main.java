/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author azey2
 */
//import ui.LoginFrame;
    import javax.swing.SwingUtilities;
    
    public class Main {
    public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
    LoginFrame login = new LoginFrame();
    login.setVisible(true);
         });
    }
}
