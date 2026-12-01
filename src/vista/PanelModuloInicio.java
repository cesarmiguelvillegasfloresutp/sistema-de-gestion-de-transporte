/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;
import modelo.UnidadTransporte;
import modelo.Usuario;
import modelo.Viaje;
import servicio.CocheraServicio;
import servicio.GestorEquipos;
import servicio.GestorLogistica;
import servicio.GestorViajes;
import servicio.Sesion;

/**
 * Panel de inicio tipo dashboard: indicadores clave, estado de la operación,
 * próximos viajes pendientes y actividad reciente. Se actualiza con refrescar().
 *
 * @author cesar
 */
public class PanelModuloInicio extends javax.swing.JPanel {

    private static final int MAX_PROXIMOS = 6;
    private static final int MAX_ACTIVIDAD = 3;

    private FrmPrincipal framePadre;

    public PanelModuloInicio() {
        initComponents();
        tblProximos.setRowHeight(24);
        int[] anchos = {40, 120, 80, 240};
        for (int i = 0; i < anchos.length; i++) {
            tblProximos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        EstiloUI.mano(btnAccesoViajes, btnAccesoCochera, btnAccesoData);
        refrescar();
    }

    public PanelModuloInicio(FrmPrincipal padre) {
        this();
        this.framePadre = padre;
    }

    // Recalcula todos los indicadores a partir de los gestores y servicios
    public void refrescar() {
        Usuario u = Sesion.getUsuario();
        lblBienvenida.setText(u == null ? "Bienvenido" : "Bienvenido, " + u.getNombre());
        String fecha = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-PE")));
        lblFecha.setText(Character.toUpperCase(fecha.charAt(0)) + fecha.substring(1));

        int viajes = GestorViajes.getViajes().size();
        int pendientes = GestorViajes.getCantidadPendientes();
        List<UnidadTransporte> unidades = GestorEquipos.getUnidades();
        lblValViajes.setText(String.valueOf(viajes));
        lblValPendientes.setText(String.valueOf(pendientes));
        lblValEliminados.setText(String.valueOf(GestorViajes.getCantidadEliminados()));
        lblValUnidades.setText(unidades.size() + "/" + GestorEquipos.LIMITE_UNIDADES);
        lblValTractores.setText(String.valueOf(GestorEquipos.getTractores().size()));
        lblValCarretas.setText(String.valueOf(GestorEquipos.getCarretas().size()));
        lblValContenedores.setText(String.valueOf(GestorEquipos.getContenedores().size()));
        lblValClientes.setText(String.valueOf(GestorLogistica.getClientes().size()));

        int enCochera = 0;
        int enViaje = 0;
        int disponibles = 0;
        for (UnidadTransporte un : unidades) {
            if (un.getEstado() == UnidadTransporte.EstadoUnidad.EN_COCHERA) {
                enCochera++;
            } else if (un.getEstado() == UnidadTransporte.EstadoUnidad.EN_VIAJE) {
                enViaje++;
            } else {
                disponibles++;
            }
        }
        progUnidades.setValue(porcentaje(unidades.size(), GestorEquipos.LIMITE_UNIDADES));
        progUnidades.setString(unidades.size() + " de " + GestorEquipos.LIMITE_UNIDADES);
        progPendientes.setValue(porcentaje(pendientes, viajes));
        progPendientes.setString(pendientes + " de " + viajes);
        lblEstadoFlota.setText("<html>En cochera: <b>" + enCochera + "</b> &nbsp;·&nbsp; En viaje: <b>" + enViaje
                + "</b> &nbsp;·&nbsp; Disponibles: <b>" + disponibles + "</b><br>Capacidad de cochera: "
                + CocheraServicio.CAPACIDAD_TOTAL + " espacios</html>");
        lblRed.setText("<html>Red logística: <b>" + GestorLogistica.getPlantas().size() + "</b> plantas &nbsp;·&nbsp; <b>"
                + GestorLogistica.getTerminales().size() + "</b> terminales &nbsp;·&nbsp; <b>"
                + GestorLogistica.getRutas().size() + "</b> rutas</html>");

        DefaultTableModel modelo = (DefaultTableModel) tblProximos.getModel();
        modelo.setRowCount(0);
        int n = 0;
        for (Viaje v : GestorViajes.getColaPendientes()) {
            if (n++ >= MAX_PROXIMOS) {
                break;
            }
            modelo.addRow(new Object[]{
                v.getId(),
                v.getContenedor() == null ? "-" : v.getContenedor().getCodigo(),
                v.getUnidad() == null ? "-" : v.getUnidad().getPlaca(),
                v.getCliente() == null ? "-" : v.getCliente().getNombre()
            });
        }

        List<String> bitacora = Sesion.getUsuarioServicio().getBitacora();
        StringBuilder sb = new StringBuilder("<html>");
        for (int i = bitacora.size() - 1, c = 0; i >= 0 && c < MAX_ACTIVIDAD; i--, c++) {
            sb.append("&bull; ").append(bitacora.get(i)).append("<br>");
        }
        if (bitacora.isEmpty()) {
            sb.append("Sin actividad registrada.");
        }
        lblActividad.setText(sb.append("</html>").toString());
    }

    private static int porcentaje(int parte, int total) {
        return total <= 0 ? 0 : Math.min(100, parte * 100 / total);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblBienvenida = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        btnAccesoViajes = new javax.swing.JButton();
        btnAccesoCochera = new javax.swing.JButton();
        btnAccesoData = new javax.swing.JButton();
        panelKpiViajes = new javax.swing.JPanel();
        lblValViajes = new javax.swing.JLabel();
        lblTitViajes = new javax.swing.JLabel();
        panelKpiPendientes = new javax.swing.JPanel();
        lblValPendientes = new javax.swing.JLabel();
        lblTitPendientes = new javax.swing.JLabel();
        panelKpiEliminados = new javax.swing.JPanel();
        lblValEliminados = new javax.swing.JLabel();
        lblTitEliminados = new javax.swing.JLabel();
        panelKpiUnidades = new javax.swing.JPanel();
        lblValUnidades = new javax.swing.JLabel();
        lblTitUnidades = new javax.swing.JLabel();
        panelKpiTractores = new javax.swing.JPanel();
        lblValTractores = new javax.swing.JLabel();
        lblTitTractores = new javax.swing.JLabel();
        panelKpiCarretas = new javax.swing.JPanel();
        lblValCarretas = new javax.swing.JLabel();
        lblTitCarretas = new javax.swing.JLabel();
        panelKpiContenedores = new javax.swing.JPanel();
        lblValContenedores = new javax.swing.JLabel();
        lblTitContenedores = new javax.swing.JLabel();
        panelKpiClientes = new javax.swing.JPanel();
        lblValClientes = new javax.swing.JLabel();
        lblTitClientes = new javax.swing.JLabel();
        panelProximos = new javax.swing.JPanel();
        lblTituloProximos = new javax.swing.JLabel();
        scrollProximos = new javax.swing.JScrollPane();
        tblProximos = new javax.swing.JTable();
        panelEstado = new javax.swing.JPanel();
        lblTituloEstado = new javax.swing.JLabel();
        lblUnidadesUso = new javax.swing.JLabel();
        progUnidades = new javax.swing.JProgressBar();
        lblPendientesTotal = new javax.swing.JLabel();
        progPendientes = new javax.swing.JProgressBar();
        lblEstadoFlota = new javax.swing.JLabel();
        lblRed = new javax.swing.JLabel();
        panelActividad = new javax.swing.JPanel();
        lblTituloActividad = new javax.swing.JLabel();
        lblActividad = new javax.swing.JLabel();

        setBackground(new java.awt.Color(240, 243, 247));
        setPreferredSize(new java.awt.Dimension(880, 700));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblBienvenida.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblBienvenida.setForeground(new java.awt.Color(11, 42, 74));
        lblBienvenida.setText("Bienvenido");
        add(lblBienvenida, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 18, 480, 34));

        lblFecha.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblFecha.setForeground(new java.awt.Color(85, 95, 107));
        lblFecha.setText("Fecha");
        add(lblFecha, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 54, 480, 22));

        btnAccesoViajes.setBackground(new java.awt.Color(0, 120, 215));
        btnAccesoViajes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAccesoViajes.setForeground(new java.awt.Color(255, 255, 255));
        btnAccesoViajes.setText("VIAJES");
        btnAccesoViajes.setFocusPainted(false);
        btnAccesoViajes.addActionListener(this::btnAccesoViajesActionPerformed);
        add(btnAccesoViajes, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 26, 100, 36));

        btnAccesoCochera.setBackground(new java.awt.Color(0, 120, 215));
        btnAccesoCochera.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAccesoCochera.setForeground(new java.awt.Color(255, 255, 255));
        btnAccesoCochera.setText("COCHERA");
        btnAccesoCochera.setFocusPainted(false);
        btnAccesoCochera.addActionListener(this::btnAccesoCocheraActionPerformed);
        add(btnAccesoCochera, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 26, 100, 36));

        btnAccesoData.setBackground(new java.awt.Color(0, 120, 215));
        btnAccesoData.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAccesoData.setForeground(new java.awt.Color(255, 255, 255));
        btnAccesoData.setText("DATA");
        btnAccesoData.setFocusPainted(false);
        btnAccesoData.addActionListener(this::btnAccesoDataActionPerformed);
        add(btnAccesoData, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 26, 100, 36));

        panelKpiViajes.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiViajes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiViajes.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValViajes.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValViajes.setForeground(new java.awt.Color(0, 120, 215));
        lblValViajes.setText("0");
        panelKpiViajes.add(lblValViajes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitViajes.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitViajes.setForeground(new java.awt.Color(85, 95, 107));
        lblTitViajes.setText("Viajes registrados");
        panelKpiViajes.add(lblTitViajes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiViajes, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 96, 190, 92));

        panelKpiPendientes.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiPendientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiPendientes.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValPendientes.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValPendientes.setForeground(new java.awt.Color(230, 126, 34));
        lblValPendientes.setText("0");
        panelKpiPendientes.add(lblValPendientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitPendientes.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitPendientes.setForeground(new java.awt.Color(85, 95, 107));
        lblTitPendientes.setText("Pendientes en cola");
        panelKpiPendientes.add(lblTitPendientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiPendientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 96, 190, 92));

        panelKpiEliminados.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiEliminados.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiEliminados.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValEliminados.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValEliminados.setForeground(new java.awt.Color(200, 35, 45));
        lblValEliminados.setText("0");
        panelKpiEliminados.add(lblValEliminados, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitEliminados.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitEliminados.setForeground(new java.awt.Color(85, 95, 107));
        lblTitEliminados.setText("Eliminados recuperables");
        panelKpiEliminados.add(lblTitEliminados, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiEliminados, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 96, 190, 92));

        panelKpiUnidades.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiUnidades.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiUnidades.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValUnidades.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValUnidades.setForeground(new java.awt.Color(25, 135, 84));
        lblValUnidades.setText("0");
        panelKpiUnidades.add(lblValUnidades, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitUnidades.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitUnidades.setForeground(new java.awt.Color(85, 95, 107));
        lblTitUnidades.setText("Unidades operativas");
        panelKpiUnidades.add(lblTitUnidades, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiUnidades, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 96, 190, 92));

        panelKpiTractores.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiTractores.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiTractores.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValTractores.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValTractores.setForeground(new java.awt.Color(11, 42, 74));
        lblValTractores.setText("0");
        panelKpiTractores.add(lblValTractores, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitTractores.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitTractores.setForeground(new java.awt.Color(85, 95, 107));
        lblTitTractores.setText("Tractores");
        panelKpiTractores.add(lblTitTractores, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiTractores, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 204, 190, 92));

        panelKpiCarretas.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiCarretas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiCarretas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValCarretas.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValCarretas.setForeground(new java.awt.Color(111, 66, 193));
        lblValCarretas.setText("0");
        panelKpiCarretas.add(lblValCarretas, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitCarretas.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitCarretas.setForeground(new java.awt.Color(85, 95, 107));
        lblTitCarretas.setText("Carretas");
        panelKpiCarretas.add(lblTitCarretas, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiCarretas, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 204, 190, 92));

        panelKpiContenedores.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiContenedores.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiContenedores.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValContenedores.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValContenedores.setForeground(new java.awt.Color(13, 148, 136));
        lblValContenedores.setText("0");
        panelKpiContenedores.add(lblValContenedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitContenedores.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitContenedores.setForeground(new java.awt.Color(85, 95, 107));
        lblTitContenedores.setText("Contenedores");
        panelKpiContenedores.add(lblTitContenedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiContenedores, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 204, 190, 92));

        panelKpiClientes.setBackground(new java.awt.Color(255, 255, 255));
        panelKpiClientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelKpiClientes.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblValClientes.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValClientes.setForeground(new java.awt.Color(0, 120, 215));
        lblValClientes.setText("0");
        panelKpiClientes.add(lblValClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 158, 42));
        lblTitClientes.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTitClientes.setForeground(new java.awt.Color(85, 95, 107));
        lblTitClientes.setText("Clientes");
        panelKpiClientes.add(lblTitClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 58, 158, 20));
        add(panelKpiClientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 204, 190, 92));

        panelProximos.setBackground(new java.awt.Color(255, 255, 255));
        panelProximos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelProximos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblTituloProximos.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTituloProximos.setForeground(new java.awt.Color(11, 42, 74));
        lblTituloProximos.setText("Próximos viajes pendientes");
        panelProximos.add(lblTituloProximos, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 12, 400, 26));
        scrollProximos.setBackground(new java.awt.Color(255, 255, 255));
        tblProximos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Contenedor", "Unidad", "Cliente"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollProximos.setViewportView(tblProximos);
        panelProximos.add(scrollProximos, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 46, 488, 190));
        add(panelProximos, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 312, 520, 250));

        panelEstado.setBackground(new java.awt.Color(255, 255, 255));
        panelEstado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelEstado.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblTituloEstado.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTituloEstado.setForeground(new java.awt.Color(11, 42, 74));
        lblTituloEstado.setText("Estado de operación");
        panelEstado.add(lblTituloEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 12, 248, 26));
        lblUnidadesUso.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblUnidadesUso.setForeground(new java.awt.Color(85, 95, 107));
        lblUnidadesUso.setText("Unidades en uso");
        panelEstado.add(lblUnidadesUso, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 46, 248, 18));
        progUnidades.setValue(0);
        progUnidades.setStringPainted(true);
        panelEstado.add(progUnidades, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 66, 248, 20));
        lblPendientesTotal.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblPendientesTotal.setForeground(new java.awt.Color(85, 95, 107));
        lblPendientesTotal.setText("Viajes pendientes sobre el total");
        panelEstado.add(lblPendientesTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 100, 248, 18));
        progPendientes.setValue(0);
        progPendientes.setStringPainted(true);
        panelEstado.add(progPendientes, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 120, 248, 20));
        lblEstadoFlota.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEstadoFlota.setForeground(new java.awt.Color(85, 95, 107));
        lblEstadoFlota.setText("Flota");
        panelEstado.add(lblEstadoFlota, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 156, 248, 36));
        lblRed.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblRed.setForeground(new java.awt.Color(85, 95, 107));
        lblRed.setText("Red");
        panelEstado.add(lblRed, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 200, 248, 36));
        add(panelEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 312, 280, 250));

        panelActividad.setBackground(new java.awt.Color(255, 255, 255));
        panelActividad.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(208, 215, 222)));
        panelActividad.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        lblTituloActividad.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblTituloActividad.setForeground(new java.awt.Color(11, 42, 74));
        lblTituloActividad.setText("Actividad reciente");
        panelActividad.add(lblTituloActividad, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 10, 400, 26));
        lblActividad.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblActividad.setForeground(new java.awt.Color(85, 95, 107));
        lblActividad.setText("-");
        panelActividad.add(lblActividad, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 40, 788, 52));
        add(panelActividad, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 578, 820, 100));
    }// </editor-fold>//GEN-END:initComponents

    private void btnAccesoViajesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccesoViajesActionPerformed
        if (framePadre != null) {
            framePadre.navegar("MODULO_VIAJES");
        }
    }//GEN-LAST:event_btnAccesoViajesActionPerformed

    private void btnAccesoCocheraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccesoCocheraActionPerformed
        if (framePadre != null) {
            framePadre.navegar("MODULO_COCHERA");
        }
    }//GEN-LAST:event_btnAccesoCocheraActionPerformed

    private void btnAccesoDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAccesoDataActionPerformed
        if (framePadre != null) {
            framePadre.navegar("MODULO_DATA");
        }
    }//GEN-LAST:event_btnAccesoDataActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAccesoCochera;
    private javax.swing.JButton btnAccesoData;
    private javax.swing.JButton btnAccesoViajes;
    private javax.swing.JLabel lblActividad;
    private javax.swing.JLabel lblBienvenida;
    private javax.swing.JLabel lblEstadoFlota;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblPendientesTotal;
    private javax.swing.JLabel lblRed;
    private javax.swing.JLabel lblTitCarretas;
    private javax.swing.JLabel lblTitClientes;
    private javax.swing.JLabel lblTitContenedores;
    private javax.swing.JLabel lblTitEliminados;
    private javax.swing.JLabel lblTitPendientes;
    private javax.swing.JLabel lblTitTractores;
    private javax.swing.JLabel lblTitUnidades;
    private javax.swing.JLabel lblTitViajes;
    private javax.swing.JLabel lblTituloActividad;
    private javax.swing.JLabel lblTituloEstado;
    private javax.swing.JLabel lblTituloProximos;
    private javax.swing.JLabel lblUnidadesUso;
    private javax.swing.JLabel lblValCarretas;
    private javax.swing.JLabel lblValClientes;
    private javax.swing.JLabel lblValContenedores;
    private javax.swing.JLabel lblValEliminados;
    private javax.swing.JLabel lblValPendientes;
    private javax.swing.JLabel lblValTractores;
    private javax.swing.JLabel lblValUnidades;
    private javax.swing.JLabel lblValViajes;
    private javax.swing.JPanel panelActividad;
    private javax.swing.JPanel panelEstado;
    private javax.swing.JPanel panelKpiCarretas;
    private javax.swing.JPanel panelKpiClientes;
    private javax.swing.JPanel panelKpiContenedores;
    private javax.swing.JPanel panelKpiEliminados;
    private javax.swing.JPanel panelKpiPendientes;
    private javax.swing.JPanel panelKpiTractores;
    private javax.swing.JPanel panelKpiUnidades;
    private javax.swing.JPanel panelKpiViajes;
    private javax.swing.JPanel panelProximos;
    private javax.swing.JProgressBar progPendientes;
    private javax.swing.JProgressBar progUnidades;
    private javax.swing.JScrollPane scrollProximos;
    private javax.swing.JTable tblProximos;
    // End of variables declaration//GEN-END:variables
}
