package basedatos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;



public class BaseDatosHelper {

        private static final String URL = "jdbc:mysql://localhost:3306/juegocomesolo";
        private static final String USUARIO = "root";
        private static final String CONTRASENA = "";

        private Connection conexion;

public BaseDatosHelper() {
    try{
        Class.forName("com.mysql.cj.jdbc.Driver"); // Cargar el driver de MySQL
        conexion = DriverManager.getConnection(URL,USUARIO,CONTRASENA);
        crearTablaSiNoExiste();  

    }catch (ClassNotFoundException | SQLException e){
        System.err.println("ERROR de Conexion 01 DriverManager linea 19 : "+ e.getMessage());
    }
}

  private void crearTablaSiNoExiste() {
        String sql = "CREATE TABLE IF NOT EXISTS puntuaciones ("
                + "id INT PRIMARY KEY AUTO_INCREMENT,"
                + "nombre VARCHAR(50) NOT NULL,"
                + "puntuacion INT NOT NULL,"
                + "fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ")";
        try (Statement stmt = conexion.createStatement())
        {
            stmt.execute(sql);
        }catch (SQLException e ){
            System.err.println("Error al crear tabla"+ e.getMessage());
        }
        
            
        
    }

     // RNF 02 -- Guardr punuacion
public boolean guardarPuntuacion(String nombre, int puntuacion){
    String sql = "INSERT INTO puntuaciones (nombre, puntuacion) VALUES (?, ?)";
    try (PreparedStatement pstmt = conexion.prepareStatement(sql)){
        pstmt.setString(1, nombre);
        pstmt.setInt(2, puntuacion);
        pstmt.executeUpdate();
        return true;


    } catch (SQLException e){
        System.err.println("Error al guardar "+ e.getMessage());
        return false;
    }
}

// Obtener mejores puntuaciones
   public List<String[]> obtenerMejoresPuntuaciones(int limite) {
        List<String[]> resultados = new ArrayList<>();
        String sql = "SELECT nombre, puntuacion, fecha FROM puntuaciones ORDER BY puntuacion DESC LIMIT ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setInt(1, limite);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                resultados.add(new String[]{
                    rs.getString("nombre"),
                    String.valueOf(rs.getInt("puntuacion")),
                    rs.getString("fecha")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener: " + e.getMessage());
        }
        return resultados;
    }


public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }    

}
