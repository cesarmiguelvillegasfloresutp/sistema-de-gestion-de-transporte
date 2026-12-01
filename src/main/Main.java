package main;

import vista.FrmLoginRegistro;

/**
 * Único punto de entrada de la aplicación: abre el login.
 * Solo después de autenticarse se abre FrmPrincipal.
 */
public class Main {

    public static void main(String[] args) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            System.err.println("No se pudo aplicar Nimbus: " + ex.getMessage());
        }

        java.awt.EventQueue.invokeLater(() -> new FrmLoginRegistro().setVisible(true));
    }
}
