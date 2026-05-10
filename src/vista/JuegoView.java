package vista;

import javax.swing.*;
import java.awt.*;
import java.sql.Time;

import controlador.JuegoController;
import basedatos.BaseDatosHelper;

public class JuegoView extends JFrame {

    private JuegoController controller;
    private TableroPanel tableroPanel;
    private String nombreJugador;
    private BaseDatosHelper dbHelper;


    public JuegoView() {
         // Mostrar dialogo de inicia (RnF02)

        InicioDialog dialogo = new InicioDialog(this);
        dialogo.setVisible(true);
        
        if (!dialogo.isAceptado()){
            System.exit(0);
        }

        nombreJugador = dialogo.getNombreJugador();

        //=====================  OjO ===

        controller = new JuegoController();
        dbHelper = new BaseDatosHelper();

        setTitle("Come Solo -- Jugador "+ nombreJugador);
        setSize(550, 650);
        setLayout(new BorderLayout());
        
        // Panel superior con informacion

        JPanel panelInfo = new JPanel(new FlowLayout());
        JLabel lblPuntuacion = new JLabel("Puntuacion "+ controller.getPuntuacion());
        JLabel lblNombre = new JLabel("Jugador : "+ nombreJugador);
        panelInfo.add(lblNombre);
        panelInfo.add(lblPuntuacion);
        add(panelInfo, BorderLayout.NORTH);

        // ============================= 

        // Panel del tablero Actualicion

        tableroPanel = new TableroPanel(controller);
        add(tableroPanel, BorderLayout.CENTER);

        // Boton guardar puntuacion (RNF02
        JPanel panelInferior = new JPanel();
        JButton btnGuardar = new JButton("Guardar Puntuacion");
        btnGuardar.addActionListener(e -> guardarPuntuacion());
        panelInferior.add(btnGuardar);
        add(panelInferior, BorderLayout.SOUTH);


       //=====================================

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        // Timer para actualizar puntuacion 

        new Timer(500, e -> actualizarPuntuacion()).start();
    }

    private void actualizarPuntuacion(){
        // actualizacion de titulo 
        setTitle("Come Aolo -- Jugador : "+ nombreJugador + " | Piezas "+ 
        controller.getPuntuacion());
       
    }
    
    // RNF02 Guardar en base de datos 

    private void guardarPuntuacion(){
        int puntuacion = controller.getPuntuacion();
        if (dbHelper.guardarPuntuacion(nombreJugador, puntuacion)){
            JOptionPane.showMessageDialog(this, "Puntuacion Guardada : \n "+ nombreJugador + " - "
                +puntuacion+ "piezas restantes"
            );

            // mostrar mejores puntuaciones();
             mostrarMejoresPuntuaciones();

        }else {
            JOptionPane.showMessageDialog(this, "Error al guardar la puntuacion");
        }
    }
    
    private void mostrarMejoresPuntuaciones(){
        var mejores = dbHelper.obtenerMejoresPuntuaciones(5);
        StringBuilder sb = new StringBuilder("===  MEJORES PUNTUACIONES ==== \n \n");
        for (String[] registro : mejores){
            sb.append(registro[0]).append(" : ").append(registro[1]).append
            ("piezas (").append(registro[2]).append(")\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString());
    }
}