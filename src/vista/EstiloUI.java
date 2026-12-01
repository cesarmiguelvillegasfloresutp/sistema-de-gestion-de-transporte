package vista;

import java.awt.Color;
import java.awt.Cursor;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

/**
 * Retoques visuales en tiempo de ejecución para campos y botones
 * (relleno interno, borde resaltado al enfocar, cursor de mano).
 * Se aplican fuera del código generado por el diseñador de NetBeans.
 */
final class EstiloUI {

    static final Color BORDE = new Color(200, 207, 216);
    static final Color FOCO = new Color(0, 120, 215);

    private EstiloUI() {
    }

    static Border borde(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(2, 10, 2, 10));
    }

    static void campo(JTextComponent campo) {
        campo.setBorder(borde(BORDE));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (campo.isEditable()) {
                    campo.setBorder(borde(FOCO));
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.setBorder(borde(BORDE));
            }
        });
    }

    static void mano(AbstractButton... botones) {
        Cursor c = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        for (AbstractButton b : botones) {
            b.setCursor(c);
        }
    }
}
