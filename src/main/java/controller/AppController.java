package controller;

import java.math.BigDecimal;
import model.*;
import util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.FaenaPorMes;

/**
 * Controlador principal de la aplicación COPACI.
 * Versión corregida con sistema de cooperaciones por BIMESTRES.
 */
public class AppController {

    // --- MÉTODOS DE AUTENTICACIÓN ---
    
    public boolean validarUsuario(String username, char[] password) {
        String sql = "SELECT contrasena_hash FROM usuarios WHERE nombre_usuario = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("contrasena_hash");
                    return PasswordUtil.verificarPassword(new String(password), storedHash);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // --- MÉTODOS DE GESTIÓN DE HABITANTES Y EXPEDIENTES ---
    
    public boolean registrarHabitante(Habitante habitante) {
        String sql = "INSERT INTO habitantes (nombre, apellido_paterno, apellido_materno, fecha_nacimiento, curp, "
                + "direccion, sexo, estado_civil, grado_estudios, tipo_beneficiario, originario, telefono, manzana, "
                + "division, certificado_no, lugar_nac) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, habitante.getNombre());
            pstmt.setString(2, habitante.getApellidoPaterno());
            pstmt.setString(3, habitante.getApellidoMaterno());
            pstmt.setDate(4, new java.sql.Date(habitante.getFechaNacimiento().getTime()));
            pstmt.setString(5, habitante.getCurp());
            pstmt.setString(6, habitante.getDireccion());
            pstmt.setString(7, habitante.getSexo());
            pstmt.setString(8, habitante.getEstadoCivil());
            pstmt.setString(9, habitante.getGradoEstudios());
            pstmt.setString(10, habitante.getBeneficiario());
            pstmt.setBoolean(11, habitante.getOriginario());
            pstmt.setString(12, habitante.getTelefono());
            pstmt.setString(13, habitante.getManzana());
            pstmt.setString(14, habitante.getDivision());
            pstmt.setString(15, habitante.getCeritificadoComuneroNo());
            pstmt.setString(16, habitante.getLugarNacimiento());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int habitanteId = generatedKeys.getInt(1);
                    habitante.setId(habitanteId);
                    generarExpediente(habitanteId);
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Error registering habitante: " + e.getMessage());
            return false;
        }
    }
    
    /**
 * Obtiene el ID del expediente asociado a un habitante.
 * @param habitanteId ID del habitante
 * @return ID del expediente, o -1 si no se encuentra
 */
public int obtenerExpedienteIdPorHabitante(int habitanteId) {
    String sql = "SELECT id FROM expedientes WHERE habitante_id = ?";
    
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, habitanteId);
        
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        
    } catch (SQLException e) {
        System.err.println("❌ Error obtaining expediente ID: " + e.getMessage());
        e.printStackTrace();
    }
    
    return -1; // No se encontró el expediente
}

    private void generarExpediente(int habitanteId) {
        String sql = "INSERT INTO expedientes (habitante_id, numero_expediente, fecha_alta, estado) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String numeroExpediente = "EXP-" + habitanteId + "-" + System.currentTimeMillis() % 10000;

            pstmt.setInt(1, habitanteId);
            pstmt.setString(2, numeroExpediente);
            pstmt.setDate(3, new java.sql.Date(System.currentTimeMillis()));
            pstmt.setString(4, "Activo");

            pstmt.executeUpdate();

            System.out.println("Expediente " + numeroExpediente + " generado para el habitante con ID: " + habitanteId);
        } catch (SQLException e) {
            System.err.println("Error generating expediente for habitante ID " + habitanteId + ": " + e.getMessage());
        }
    }

    public List<Habitante> buscarHabitantes(String searchTerm) {
        List<Habitante> habitantes = new ArrayList<>();
        String sql = "SELECT * FROM habitantes WHERE CONCAT(nombre, ' ', apellido_paterno, ' ', apellido_materno) LIKE ? OR curp LIKE ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String queryParam = "%" + searchTerm + "%";
            pstmt.setString(1, queryParam);
            pstmt.setString(2, queryParam);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    habitantes.add(mapRowToHabitante(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching for habitantes: " + e.getMessage());
        }
        return habitantes;
    }

    // --- MÉTODOS DE REGISTRO DE COOPERACIONES Y FAENAS ---
    
    public boolean registrarCooperacion(Cooperacion cooperacion) {
        String sql = "INSERT INTO cooperaciones (expediente_id, monto, tipo_cooperacion, fecha_pago, periodo_correspondiente) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cooperacion.getExpedienteId());
            pstmt.setBigDecimal(2, cooperacion.getMonto());
            pstmt.setString(3, cooperacion.getTipo());
            pstmt.setDate(4, new java.sql.Date(cooperacion.getFechaPago().getTime()));
            pstmt.setString(5, cooperacion.getPeriodo());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registering cooperacion: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarFaena(Faena faena) {
        String sql = "INSERT INTO faenas (expediente_id, nombre_faena, descripcion, fecha_participacion, horas_trabajadas, cuota) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, faena.getExpedienteId());
            pstmt.setString(2, faena.getNombre());
            pstmt.setString(3, faena.getDescripcion());
            pstmt.setDate(4, new java.sql.Date(faena.getFecha().getTime()));
            pstmt.setInt(5, faena.getHoras());
            pstmt.setInt(6, faena.getCuota());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registering faena: " + e.getMessage());
            return false;
        }
    }

    // --- CONSULTA DE EXPEDIENTE COMPLETO ---
    
    public Expediente buscarExpedientePorHabitanteId(int habitanteId, Connection conn) {
        String sql = "SELECT * FROM expedientes WHERE habitante_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, habitanteId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToExpediente(rs, null);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding expediente by habitante ID: " + e.getMessage());
        }
        return null;
    }

    public ExpedienteCompleto consultarExpedienteCompleto(int habitanteId) {
        String habitanteSql = "SELECT * FROM habitantes WHERE id = ?";
        ExpedienteCompleto expedienteCompleto = null;

        System.out.println("ENTRAR A LA BD");

        try (Connection conn = DatabaseManager.getConnection()) {

            System.out.println("CONSULTAR A LA BD");
            PreparedStatement habitantePstmt = conn.prepareStatement(habitanteSql);
            habitantePstmt.setInt(1, habitanteId);
            try (ResultSet rsHabitante = habitantePstmt.executeQuery()) {
                if (rsHabitante.next()) {
                    Habitante habitante = mapRowToHabitante(rsHabitante);
                    Expediente expediente = buscarExpedientePorHabitanteId(habitante.getId(), conn);

                    if (expediente != null) {
                        expediente.setHabitante(habitante);
                        expedienteCompleto = new ExpedienteCompleto(habitante, expediente);

                        String coopSql = "SELECT * FROM cooperaciones WHERE expediente_id = ?";
                        try (PreparedStatement coopPstmt = conn.prepareStatement(coopSql)) {
                            coopPstmt.setInt(1, expediente.getId());
                            try (ResultSet rsCoop = coopPstmt.executeQuery()) {
                                while (rsCoop.next()) {
                                    expedienteCompleto.addCooperacion(mapRowToCooperacion(rsCoop));
                                }
                            }
                        }

                        String faenaSql = "SELECT * FROM faenas WHERE expediente_id = ?";
                        try (PreparedStatement faenaPstmt = conn.prepareStatement(faenaSql)) {
                            faenaPstmt.setInt(1, expediente.getId());
                            try (ResultSet rsFaena = faenaPstmt.executeQuery()) {
                                while (rsFaena.next()) {
                                    expedienteCompleto.addFaena(mapRowToFaena(rsFaena));
                                }
                            }
                        }
                        String donacionSql = "SELECT * FROM donaciones WHERE expediente_id = ?";
try (PreparedStatement donacionPstmt = conn.prepareStatement(donacionSql)) {
    donacionPstmt.setInt(1, expediente.getId());
    try (ResultSet rsDonacion = donacionPstmt.executeQuery()) {
        while (rsDonacion.next()) {
            expedienteCompleto.addDonacion(mapRowToDonacion(rsDonacion));
        }
    }
}
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error consulting complete expediente: " + e.getMessage() + e.getSQLState());
        }
        return expedienteCompleto;
    }

    // --- MÉTODO AUXILIAR PARA CALCULAR EDAD ---
    
    private int calcularEdad(Date fechaNacimiento) {
        if (fechaNacimiento == null) return 0;
        
        Calendar nacimiento = Calendar.getInstance();
        nacimiento.setTime(fechaNacimiento);
        
        Calendar hoy = Calendar.getInstance();
        
        int edad = hoy.get(Calendar.YEAR) - nacimiento.get(Calendar.YEAR);
        
        if (hoy.get(Calendar.MONTH) < nacimiento.get(Calendar.MONTH) ||
            (hoy.get(Calendar.MONTH) == nacimiento.get(Calendar.MONTH) && 
             hoy.get(Calendar.DAY_OF_MONTH) < nacimiento.get(Calendar.DAY_OF_MONTH))) {
            edad--;
        }
        
        return edad;
    }
    
// ==================== MÉTODOS CORREGIDOS POR BIMESTRES ====================

    /**
     * Obtiene el estado ACUMULADO de obligaciones de un habitante desde que cumplió 18 años.
     * Calcula todas las cooperaciones y faenas esperadas hasta la fecha actual POR BIMESTRES.
     * 
     * REGLA: Cada año tiene 2 bimestres:
     * - Primer bimestre: enero-junio (meses 1-6)
     * - Segundo bimestre: julio-diciembre (meses 7-12)
     * 
     * Si cumple 18 en primer bimestre: debe ambos bimestres ese año
     * Si cumple 18 en segundo bimestre: solo debe ese bimestre
     */
    public EstadoObligaciones obtenerEstadoObligaciones(int habitanteId) {
        EstadoObligaciones estado = null;
        
        String habitanteSql = "SELECT fecha_nacimiento FROM habitantes WHERE id = ?";
        String cooperacionesSql = "SELECT tipo_cooperacion, COUNT(*) as cantidad " +
                                 "FROM cooperaciones c " +
                                 "JOIN expedientes e ON c.expediente_id = e.id " +
                                 "WHERE e.habitante_id = ? " +
                                 "AND tipo_cooperacion IN ('Castillo', 'Música', 'Paseo') " +
                                 "GROUP BY tipo_cooperacion";
        String faenasSql = "SELECT COUNT(*) as cantidad " +
                          "FROM faenas f " +
                          "JOIN expedientes e ON f.expediente_id = e.id " +
                          "WHERE e.habitante_id = ?";
        String faenasPorMesSql = "SELECT YEAR(f.fecha_participacion) as anio, " +
                                "MONTH(f.fecha_participacion) as mes " +
                                "FROM faenas f " +
                                "JOIN expedientes e ON f.expediente_id = e.id " +
                                "WHERE e.habitante_id = ?";
        
        try (Connection conn = DatabaseManager.getConnection()) {
            Date fechaNacimiento = null;
            try (PreparedStatement pstmt = conn.prepareStatement(habitanteSql)) {
                pstmt.setInt(1, habitanteId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        fechaNacimiento = rs.getDate("fecha_nacimiento");
                    }
                }
            }
            
            if (fechaNacimiento == null) {
                return null;
            }
            
            int edad = calcularEdad(fechaNacimiento);
            boolean esMayorDeEdad = edad >= 18;
            
            Calendar nacimiento = Calendar.getInstance();
            nacimiento.setTime(fechaNacimiento);
            int anioNacimiento = nacimiento.get(Calendar.YEAR);
            int mesNacimiento = nacimiento.get(Calendar.MONTH) + 1; // Calendar.MONTH es 0-based
            
            int anioInicioObligaciones = anioNacimiento + 18;
            int mesInicioObligaciones = mesNacimiento;
            
            // Verificar si el habitante es beneficiario (madre soltera o estudiante)
            boolean tieneDescuento = false;
            String beneficiarioSql = "SELECT tipo_beneficiario FROM habitantes WHERE id = ?";
            try (PreparedStatement pstmt2 = conn.prepareStatement(beneficiarioSql)) {
                pstmt2.setInt(1, habitanteId);
                try (ResultSet rs2 = pstmt2.executeQuery()) {
                    if (rs2.next()) {
                        String tipoBeneficiario = rs2.getString("tipo_beneficiario");
                        tieneDescuento = "Madre soltera".equalsIgnoreCase(tipoBeneficiario) || 
                                        "Estudiante".equalsIgnoreCase(tipoBeneficiario);
                    }
                }
            }
            
            estado = new EstadoObligaciones(habitanteId, esMayorDeEdad, 
                                           anioInicioObligaciones, mesInicioObligaciones, tieneDescuento);
            
            if (!esMayorDeEdad) {
                return estado;
            }
            
            // ==================== CÁLCULO POR BIMESTRES ====================
            
            Calendar hoy = Calendar.getInstance();
            int anioActual = hoy.get(Calendar.YEAR);
            int mesActual = hoy.get(Calendar.MONTH) + 1; // 1-12
            
            // Determinar el bimestre actual
            int bimestreActual = (mesActual <= 6) ? 1 : 2;
            
            // Determinar el bimestre de inicio de obligaciones
            int bimestreInicio = (mesInicioObligaciones <= 6) ? 1 : 2;
            
            int cooperacionesPorTipoEsperadas = 0;
            
            // Contar bimestres transcurridos
            if (anioInicioObligaciones == anioActual) {
                // Caso 1: Todo ocurre en el mismo año
                if (bimestreInicio == 1) {
                    // Cumplió 18 en el primer bimestre
                    if (bimestreActual == 1) {
                        // Estamos en el primer bimestre actual
                        cooperacionesPorTipoEsperadas = 1; // Solo el primer bimestre
                    } else {
                        // Ya pasó el primer bimestre, estamos en el segundo
                        cooperacionesPorTipoEsperadas = 2; // Ambos bimestres
                    }
                } else {
                    // Cumplió 18 en el segundo bimestre
                    // Solo debe el segundo bimestre de ese año
                    cooperacionesPorTipoEsperadas = 1;
                }
            } else {
                // Caso 2: Han transcurrido años completos
                
                // Contar bimestres del año de inicio
                if (bimestreInicio == 1) {
                    // Cumplió en primer bimestre, debe ambos bimestres ese año
                    cooperacionesPorTipoEsperadas += 2;
                } else {
                    // Cumplió en segundo bimestre, solo debe ese bimestre
                    cooperacionesPorTipoEsperadas += 1;
                }
                
                // Sumar años completos intermedios (cada año completo = 2 bimestres)
                int anosCompletos = anioActual - anioInicioObligaciones - 1;
                cooperacionesPorTipoEsperadas += (anosCompletos * 2);
                
                // Sumar bimestres del año actual
                cooperacionesPorTipoEsperadas += bimestreActual;
            }
            
            estado.setBimestresEsperados(cooperacionesPorTipoEsperadas);
            estado.setCooperacionesCastilloEsperadas(cooperacionesPorTipoEsperadas);
            estado.setCooperacionesMusicaEsperadas(cooperacionesPorTipoEsperadas);
            estado.setCooperacionesPaseoEsperadas(cooperacionesPorTipoEsperadas);
            
            // Obtener cooperaciones REALIZADAS
            try (PreparedStatement pstmt = conn.prepareStatement(cooperacionesSql)) {
                pstmt.setInt(1, habitanteId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        String tipo = rs.getString("tipo_cooperacion");
                        int cantidad = rs.getInt("cantidad");
                        
                        switch (tipo) {
                            case "Castillo":
                                estado.setCooperacionesCastilloRealizadas(cantidad);
                                break;
                            case "Música":
                                estado.setCooperacionesMusicaRealizadas(cantidad);
                                break;
                            case "Paseo":
                                estado.setCooperacionesPaseoRealizadas(cantidad);
                                break;
                        }
                    }
                }
            }
            
            // Calcular faenas ESPERADAS (1 por mes desde que cumplió 18)
            Calendar inicioObligaciones = Calendar.getInstance();
            inicioObligaciones.set(anioInicioObligaciones, mesInicioObligaciones - 1, 1);
            
            Calendar mesFaena = (Calendar) inicioObligaciones.clone();
            int mesesTranscurridos = 0;
            
            while (mesFaena.before(hoy) || mesFaena.equals(hoy)) {
                mesesTranscurridos++;
                mesFaena.add(Calendar.MONTH, 1);
            }
            
            estado.setFaenasEsperadas(mesesTranscurridos);
            
            // Obtener faenas REALIZADAS
            try (PreparedStatement pstmt = conn.prepareStatement(faenasSql)) {
                pstmt.setInt(1, habitanteId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        int cantidad = rs.getInt("cantidad");
                        estado.setFaenasRealizadas(cantidad);
                    }
                }
            }
            
            // Obtener meses con faenas registradas y calcular pendientes
            List<String> mesesConFaena = new ArrayList<>();
            try (PreparedStatement pstmt = conn.prepareStatement(faenasPorMesSql)) {
                pstmt.setInt(1, habitanteId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int anio = rs.getInt("anio");
                        int mes = rs.getInt("mes");
                        mesesConFaena.add(anio + "-" + mes);
                    }
                }
            }
            
            // Calcular meses pendientes
            List<String> mesesPendientes = new ArrayList<>();
            String[] nombresMeses = {"", "enero", "febrero", "marzo", "abril", "mayo", "junio",
                                    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
            
            Calendar mesActualCalc = (Calendar) inicioObligaciones.clone();
            while (mesActualCalc.before(hoy) || mesActualCalc.equals(hoy)) {
                int anio = mesActualCalc.get(Calendar.YEAR);
                int mes = mesActualCalc.get(Calendar.MONTH) + 1;
                String claveMes = anio + "-" + mes;
                
                if (!mesesConFaena.contains(claveMes)) {
                    mesesPendientes.add(nombresMeses[mes] + " " + anio);
                }
                
                mesActualCalc.add(Calendar.MONTH, 1);
            }
            
            estado.setMesesPendientesFaenas(mesesPendientes);
            
        } catch (SQLException e) {
            System.err.println("Error obtaining estado obligaciones: " + e.getMessage());
            e.printStackTrace();
        }
        
        return estado;
    }

 /**
 * Obtiene un mapa con las cooperaciones realizadas por BIMESTRE y año.
 * Útil para mostrar tablas detalladas de progreso.
 */
public Map<String, CooperacionesPorBimestre> obtenerCooperacionesPorBimestre(int habitanteId) {
    Map<String, CooperacionesPorBimestre> mapa = new HashMap<>();
    
    // ⭐ CORRECCIÓN: Usar periodo_correspondiente en lugar de fecha_pago
    String sql = "SELECT c.periodo_correspondiente, c.tipo_cooperacion, COUNT(*) as cantidad " +
                "FROM cooperaciones c " +
                "JOIN expedientes e ON c.expediente_id = e.id " +
                "WHERE e.habitante_id = ? " +
                "AND c.tipo_cooperacion IN ('Castillo', 'Música', 'Paseo') " +
                "AND c.periodo_correspondiente LIKE '%-B%' " + // Solo bimestres válidos
                "GROUP BY c.periodo_correspondiente, c.tipo_cooperacion " +
                "ORDER BY c.periodo_correspondiente";
    
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, habitanteId);
        
        System.out.println("\n🔍 CONSULTANDO COOPERACIONES POR BIMESTRE - Habitante ID: " + habitanteId);
        
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String periodo = rs.getString("periodo_correspondiente"); // Ej: "2018-B2"
                String tipo = rs.getString("tipo_cooperacion");
                int cantidad = Math.min(rs.getInt("cantidad"), 1);
                
                // Parsear el periodo "2018-B2" -> año=2018, bimestre=2
                if (periodo != null && periodo.contains("-B")) {
                    String[] partes = periodo.split("-B");
                    try {
                        int anio = Integer.parseInt(partes[0]);
                        int bimestre = Integer.parseInt(partes[1]);
                        
                        String clave = anio + "-B" + bimestre;
                        CooperacionesPorBimestre coopBim = mapa.computeIfAbsent(
                            clave, k -> new CooperacionesPorBimestre(anio, bimestre)
                        );
                        
                        switch (tipo) {
                            case "Castillo":
                                coopBim.setCastillo(cantidad);
                                break;
                            case "Música":
                                coopBim.setMusica(cantidad);
                                break;
                            case "Paseo":
                                coopBim.setPaseo(cantidad);
                                break;
                        }
                        
                        System.out.println("   ✓ " + clave + " - " + tipo + ": " + cantidad);
                    } catch (NumberFormatException e) {
                        System.err.println("   ⚠ Periodo inválido: " + periodo);
                    }
                }
            }
        }
        
        System.out.println("📊 Total de bimestres con datos: " + mapa.size());
        
    } catch (SQLException e) {
        System.err.println("❌ Error obtaining cooperaciones por bimestre: " + e.getMessage());
        e.printStackTrace();
    }
    
    return mapa;
}

    
    /**
     * Obtiene un mapa con las cooperaciones realizadas por año (MANTENER PARA COMPATIBILIDAD).
     * NOTA: Este método mantiene compatibilidad con código existente.
     */
    public Map<Integer, CooperacionesPorAnio> obtenerCooperacionesPorAnio(int habitanteId) {
        Map<Integer, CooperacionesPorAnio> mapa = new HashMap<>();
        
        String sql = "SELECT YEAR(c.fecha_pago) as anio, c.tipo_cooperacion, COUNT(*) as cantidad " +
                    "FROM cooperaciones c " +
                    "JOIN expedientes e ON c.expediente_id = e.id " +
                    "WHERE e.habitante_id = ? " +
                    "AND c.tipo_cooperacion IN ('Castillo', 'Música', 'Paseo') " +
                    "GROUP BY anio, c.tipo_cooperacion " +
                    "ORDER BY anio";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, habitanteId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int anio = rs.getInt("anio");
                    String tipo = rs.getString("tipo_cooperacion");
                    int cantidad = Math.min(rs.getInt("cantidad"), 2); // Máximo 2 por tipo por año
                    
                    CooperacionesPorAnio coopAnio = mapa.computeIfAbsent(anio, CooperacionesPorAnio::new);
                    
                    switch (tipo) {
                        case "Castillo":
                            coopAnio.setCastillo(cantidad);
                            break;
                        case "Música":
                            coopAnio.setMusica(cantidad);
                            break;
                        case "Paseo":
                            coopAnio.setPaseo(cantidad);
                            break;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtaining cooperaciones por anio: " + e.getMessage());
        }
        
        return mapa;
    }
    /**
     * Método para registrar cooperaciones de forma PROGRESIVA.
     * Respeta el orden cronológico: paga primero las más antiguas.
     * 
     * @param habitanteId ID del habitante
     * @param tipo Tipo de cooperación ("Castillo", "Música", "Paseo", "Otros")
     * @param cantidad Cantidad de cooperaciones a pagar
     * @param conDescuento Si aplica descuento del 50%
     * @param fechaPago Fecha del pago
     * @return true si se registraron exitosamente
     */
    public boolean registrarCooperacionesProgresivas(int habitanteId, String tipo, int cantidad, 
                                                     boolean conDescuento, Date fechaPago) {
        
        if ("Otros".equals(tipo)) {
            // "Otros" no sigue las reglas de bimestres, registro directo
            return registrarCooperacionDirecta(habitanteId, tipo, cantidad, conDescuento, fechaPago, "N/A");
        }
        
        EstadoObligaciones estado = obtenerEstadoObligaciones(habitanteId);
        if (estado == null || !estado.aplicanObligaciones()) {
            return false;
        }
        
        // Obtener cooperaciones ya realizadas por bimestre
        Map<String, CooperacionesPorBimestre> realizadas = obtenerCooperacionesPorBimestre(habitanteId);
        
        // Generar lista de bimestres pendientes en orden cronológico
        List<BimestrePendiente> pendientes = new ArrayList<>();
        
        Calendar hoy = Calendar.getInstance();
        int mesInicio = estado.getMesInicioObligaciones();
        int bimestreInicio = (mesInicio <= 6) ? 1 : 2;
        
        // Iterar por cada bimestre desde el inicio hasta hoy
        int anioActual = estado.getAnioInicioObligaciones();
        int bimestreActual = bimestreInicio;
        
        Calendar limite = Calendar.getInstance();
        int mesActual = limite.get(Calendar.MONTH) + 1;
        int bimestreLimite = (mesActual <= 6) ? 1 : 2;
        int anioLimite = limite.get(Calendar.YEAR);
        
        while (anioActual < anioLimite || 
               (anioActual == anioLimite && bimestreActual <= bimestreLimite)) {
            
            String clave = anioActual + "-B" + bimestreActual;
            CooperacionesPorBimestre coopBim = realizadas.getOrDefault(
                clave, new CooperacionesPorBimestre(anioActual, bimestreActual)
            );
            
            // Verificar si falta este tipo en este bimestre
            int realizado = 0;
            switch (tipo) {
                case "Castillo": realizado = coopBim.getCastillo(); break;
                case "Música": realizado = coopBim.getMusica(); break;
                case "Paseo": realizado = coopBim.getPaseo(); break;
            }
            
            if (realizado == 0) {
                pendientes.add(new BimestrePendiente(anioActual, bimestreActual));
            }
            
            // Avanzar al siguiente bimestre
            if (bimestreActual == 1) {
                bimestreActual = 2;
            } else {
                bimestreActual = 1;
                anioActual++;
            }
        }
        
        // Registrar las cooperaciones en orden
        int pagadas = 0;
        for (BimestrePendiente pendiente : pendientes) {
            if (pagadas >= cantidad) break;
            
            String periodo = pendiente.getAnio() + "-B" + pendiente.getBimestre();
            boolean exito = registrarCooperacionDirecta(habitanteId, tipo, 1, conDescuento, 
                                                        fechaPago, periodo);
            if (exito) {
                pagadas++;
            }
        }
        
        return pagadas > 0;
    }

    /**
     * Registra una cooperación directamente en la base de datos.
     * Método privado usado por registrarCooperacionesProgresivas.
     */
    private boolean registrarCooperacionDirecta(int habitanteId, String tipo, int cantidad,
                                           boolean conDescuento, Date fechaPago, String periodo) {
    
    // Obtener el expediente del habitante
    String expedienteSql = "SELECT id FROM expedientes WHERE habitante_id = ?";
    int expedienteId = -1;
    
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(expedienteSql)) {
        
        pstmt.setInt(1, habitanteId);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                expedienteId = rs.getInt("id");
            }
        }
        
        if (expedienteId == -1) {
            System.err.println("❌ No se encontró expediente para habitante ID: " + habitanteId);
            return false;
        }
        
        // Calcular monto
        double montoUnitario = 0;
        if ("Castillo".equals(tipo) || "Música".equals(tipo)) {
            montoUnitario = conDescuento ? 200.0 : 400.0;
        } else if ("Paseo".equals(tipo)) {
            montoUnitario = conDescuento ? 125.0 : 250.0;
        }
        
        double montoTotal = montoUnitario * cantidad;
        
        // Insertar cooperación
        String insertSql = "INSERT INTO cooperaciones (expediente_id, monto, tipo_cooperacion, " +
                          "fecha_pago, periodo_correspondiente) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            insertStmt.setInt(1, expedienteId);
            insertStmt.setBigDecimal(2, new java.math.BigDecimal(montoTotal));
            insertStmt.setString(3, tipo);
            insertStmt.setDate(4, new java.sql.Date(fechaPago.getTime()));
            insertStmt.setString(5, periodo);
            
            int rows = insertStmt.executeUpdate();
            
            // ⭐ DEBUGGING ⭐
            System.out.println("✅ COOPERACIÓN REGISTRADA:");
            System.out.println("   - Habitante ID: " + habitanteId);
            System.out.println("   - Expediente ID: " + expedienteId);
            System.out.println("   - Tipo: " + tipo);
            System.out.println("   - Periodo: " + periodo);
            System.out.println("   - Monto: $" + montoTotal);
            System.out.println("   - Filas afectadas: " + rows);
            
            return rows > 0;
        }
        
    } catch (SQLException e) {
        System.err.println("❌ Error registering cooperacion directa: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

    /**
     * Valida si un habitante puede registrar una cooperación de un tipo específico en un año.
     * NOTA: Este método mantiene compatibilidad pero ahora valida por BIMESTRES internamente.
     */
    public boolean validarRegistroCooperacion(int habitanteId, String tipoCooperacion, int anio) {
        if ("Otros".equals(tipoCooperacion)) {
            return true; // "Otros" no tiene límite
        }
        
        EstadoObligaciones estado = obtenerEstadoObligaciones(habitanteId);
        
        if (estado == null || !estado.aplicanObligaciones()) {
            return false;
        }
        
        // Verificar cuántas cooperaciones de este tipo tiene en el año especificado
        String sql = "SELECT COUNT(*) as cantidad " +
                    "FROM cooperaciones c " +
                    "JOIN expedientes e ON c.expediente_id = e.id " +
                    "WHERE e.habitante_id = ? AND YEAR(c.fecha_pago) = ? AND c.tipo_cooperacion = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, habitanteId);
            pstmt.setInt(2, anio);
            pstmt.setString(3, tipoCooperacion);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int cantidad = rs.getInt("cantidad");
                    return cantidad < 2; // Máximo 2 por tipo por año (2 bimestres)
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating cooperacion: " + e.getMessage());
        }
        
        return false;
    }

    /**
     * Valida si un habitante puede registrar una faena en un mes/año específico.
     * Verifica que no haya registrado ya una faena en ese mes.
     */
    public boolean validarRegistroFaena(int habitanteId, int anio, int mes) {
        EstadoObligaciones estado = obtenerEstadoObligaciones(habitanteId);
        
        if (estado == null || !estado.aplicanObligaciones()) {
            return false;
        }
        
        // Verificar si ya tiene una faena registrada en este mes/año
        String sql = "SELECT COUNT(*) as cantidad " +
                    "FROM faenas f " +
                    "JOIN expedientes e ON f.expediente_id = e.id " +
                    "WHERE e.habitante_id = ? AND YEAR(f.fecha_participacion) = ? " +
                    "AND MONTH(f.fecha_participacion) = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, habitanteId);
            pstmt.setInt(2, anio);
            pstmt.setInt(3, mes);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int cantidad = rs.getInt("cantidad");
                    return cantidad == 0; // Solo 1 faena por mes
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating faena: " + e.getMessage());
        }
        
        return false;
    }
    // --- MÉTODOS AUXILIARES DE MAPEO ---
    
    private Habitante mapRowToHabitante(ResultSet rs) throws SQLException {
    Habitante h = new Habitante();
    h.setId(rs.getInt("id"));
    h.setNombre(rs.getString("nombre"));
    h.setApellidoPaterno(rs.getString("apellido_paterno"));
    h.setApellidoMaterno(rs.getString("apellido_materno"));
    h.setFechaNacimiento(rs.getDate("fecha_nacimiento"));
    h.setCurp(rs.getString("curp"));
    h.setDireccion(rs.getString("direccion"));
    h.setSexo(rs.getString("sexo"));
    h.setEstadoCivil(rs.getString("estado_civil"));
    h.setGradoEstudios(rs.getString("grado_estudios"));
    h.setOriginario(rs.getBoolean("originario"));
    h.setTelefono(rs.getString("telefono"));
    h.setManzana(rs.getString("manzana"));
    h.setDivision(rs.getString("division"));
    h.setCeritificadoComuneroNo(rs.getString("certificado_no"));
    h.setLugarNacimiento(rs.getString("lugar_nac"));
    h.setBeneficiario(rs.getString("tipo_beneficiario"));
    
    return h;
}

    private Expediente mapRowToExpediente(ResultSet rs, Habitante habitante) throws SQLException {
        Expediente e = new Expediente(habitante, rs.getString("numero_expediente"), rs.getDate("fecha_alta"));
        e.setId(rs.getInt("id"));
        e.setEstado(rs.getString("estado"));
        return e;
    }

    private Cooperacion mapRowToCooperacion(ResultSet rs) throws SQLException {
        Cooperacion c = new Cooperacion(
                rs.getInt("expediente_id"),
                rs.getBigDecimal("monto"),
                rs.getString("tipo_cooperacion"),
                rs.getDate("fecha_pago"),
                rs.getString("periodo_correspondiente")
        );
        c.setId(rs.getInt("id"));
        return c;
    }

    private Faena mapRowToFaena(ResultSet rs) throws SQLException {
        Faena f = new Faena(
                rs.getInt("expediente_id"),
                rs.getString("nombre_faena"),
                rs.getString("descripcion"),
                rs.getDate("fecha_participacion"),
                rs.getInt("horas_trabajadas"),
                rs.getInt("cuota")
        );
        f.setId(rs.getInt("id"));
        return f;
    }
    // ==================== MÉTODOS ADICIONALES PARA FAENAS ====================

    /**
     * Obtiene un mapa con las faenas realizadas por mes.
     */
    public Map<String, FaenaPorMes> obtenerFaenasPorMes(int habitanteId) {
        Map<String, FaenaPorMes> mapa = new HashMap<>();
        
        String sql = "SELECT YEAR(f.fecha_participacion) as anio, " +
                    "MONTH(f.fecha_participacion) as mes, " +
                    "f.nombre_faena, " +
                    "f.horas_trabajadas, " +
                    "f.cuota " +
                    "FROM faenas f " +
                    "JOIN expedientes e ON f.expediente_id = e.id " +
                    "WHERE e.habitante_id = ? " +
                    "ORDER BY anio, mes";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, habitanteId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int anio = rs.getInt("anio");
                    int mes = rs.getInt("mes");
                    String nombreFaena = rs.getString("nombre_faena");
                    int horas = rs.getInt("horas_trabajadas");
                    int cuota = rs.getInt("cuota");
                    
                    String clave = anio + "-" + mes;
                    FaenaPorMes faenaMes = new FaenaPorMes(anio, mes);
                    faenaMes.setNombreFaena(nombreFaena);
                    
                    if (horas > 0) {
                        faenaMes.setHorasTrabajadas(horas);
                    } else if (cuota > 0) {
                        faenaMes.setMontoPagado(cuota);
                    }
                    
                    mapa.put(clave, faenaMes);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtaining faenas por mes: " + e.getMessage());
        }
        
        return mapa;
    }

    /**
     * Registra múltiples faenas de forma PROGRESIVA.
     */
    public boolean registrarFaenasProgresivas(int habitanteId, String nombreFaena, 
                                             String descripcion, int cantidad, 
                                             int horasPorMes, int cuotaPorMes, 
                                             Date fechaRegistro) {
        
        EstadoObligaciones estado = obtenerEstadoObligaciones(habitanteId);
        if (estado == null || !estado.aplicanObligaciones()) {
            return false;
        }
        
        if (cuotaPorMes > 0 && cuotaPorMes < 100) {
            return false;
        }
        
        if ((horasPorMes > 0 && cuotaPorMes > 0) || (horasPorMes == 0 && cuotaPorMes == 0)) {
            return false;
        }
        
        Map<String, FaenaPorMes> realizadas = obtenerFaenasPorMes(habitanteId);
        
        List<MesPendiente> pendientes = new ArrayList<>();
        
        Calendar hoy = Calendar.getInstance();
        int mesInicio = estado.getMesInicioObligaciones();
        int anioInicio = estado.getAnioInicioObligaciones();
        
        Calendar mesIterador = Calendar.getInstance();
        mesIterador.set(anioInicio, mesInicio - 1, 1);
        
        int mesActual = hoy.get(Calendar.MONTH) + 1;
        int anioActual = hoy.get(Calendar.YEAR);
        
        while (mesIterador.get(Calendar.YEAR) < anioActual || 
               (mesIterador.get(Calendar.YEAR) == anioActual && 
                mesIterador.get(Calendar.MONTH) + 1 <= mesActual)) {
            
            int anio = mesIterador.get(Calendar.YEAR);
            int mes = mesIterador.get(Calendar.MONTH) + 1;
            String clave = anio + "-" + mes;
            
            if (!realizadas.containsKey(clave)) {
                pendientes.add(new MesPendiente(anio, mes));
            }
            
            mesIterador.add(Calendar.MONTH, 1);
        }
        
        int registradas = 0;
        for (MesPendiente pendiente : pendientes) {
            if (registradas >= cantidad) break;
            
            Calendar fechaParticipacion = Calendar.getInstance();
            fechaParticipacion.set(pendiente.getAnio(), pendiente.getMes() - 1, 15);
            
            boolean exito = registrarFaenaDirecta(
                habitanteId, 
                nombreFaena, 
                descripcion, 
                fechaParticipacion.getTime(),
                horasPorMes, 
                cuotaPorMes
            );
            
            if (exito) {
                registradas++;
            }
        }
        
        return registradas > 0;
    }

    /**
     * Registra una faena directamente en la base de datos.
     */
    private boolean registrarFaenaDirecta(int habitanteId, String nombreFaena, 
                                         String descripcion, Date fechaParticipacion,
                                         int horas, int cuota) {
        
        String expedienteSql = "SELECT id FROM expedientes WHERE habitante_id = ?";
        int expedienteId = -1;
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(expedienteSql)) {
            
            pstmt.setInt(1, habitanteId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    expedienteId = rs.getInt("id");
                }
            }
            
            if (expedienteId == -1) {
                return false;
            }
            
            String insertSql = "INSERT INTO faenas (expediente_id, nombre_faena, descripcion, " +
                              "fecha_participacion, horas_trabajadas, cuota) VALUES (?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, expedienteId);
                insertStmt.setString(2, nombreFaena);
                insertStmt.setString(3, descripcion != null ? descripcion : "");
                insertStmt.setDate(4, new java.sql.Date(fechaParticipacion.getTime()));
                insertStmt.setInt(5, horas);
                insertStmt.setInt(6, cuota);
                
                int rows = insertStmt.executeUpdate();
                return rows > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error registering faena directa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Clase auxiliar interna para representar un mes pendiente.
     */
    private static class MesPendiente {
        private int anio;
        private int mes;
        
        public MesPendiente(int anio, int mes) {
            this.anio = anio;
            this.mes = mes;
        }
        
        public int getAnio() { return anio; }
        public int getMes() { return mes; }
    }
    
    // ==================== MÉTODOS DE DONACIONES ====================
// AGREGAR ESTOS MÉTODOS A LA CLASE AppController

/**
 * Registra una nueva donación.
 */
public boolean registrarDonacion(Donacion donacion) {
    String sql = "INSERT INTO donaciones (expediente_id, descripcion, monto, fecha_donacion) VALUES (?, ?, ?, ?)";
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        pstmt.setInt(1, donacion.getExpedienteId());
        pstmt.setString(2, donacion.getDescripcion());
        pstmt.setBigDecimal(3, donacion.getMonto());
        pstmt.setDate(4, new java.sql.Date(donacion.getFechaDonacion().getTime()));

        int affectedRows = pstmt.executeUpdate();
        
        if (affectedRows > 0) {
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    donacion.setId(generatedKeys.getInt(1));
                    System.out.println("✅ Donación registrada con ID: " + donacion.getId());
                }
            }
            return true;
        }
        return false;
        
    } catch (SQLException e) {
        System.err.println("❌ Error registering donacion: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

/**
 * Obtiene todas las donaciones de un habitante.
 */
public List<Donacion> obtenerDonacionesPorHabitante(int habitanteId) {
    List<Donacion> donaciones = new ArrayList<>();
    
    String sql = "SELECT d.* FROM donaciones d " +
                "JOIN expedientes e ON d.expediente_id = e.id " +
                "WHERE e.habitante_id = ? " +
                "ORDER BY d.fecha_donacion DESC";
    
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, habitanteId);
        
        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                donaciones.add(mapRowToDonacion(rs));
            }
        }
        
    } catch (SQLException e) {
        System.err.println("❌ Error obtaining donaciones: " + e.getMessage());
        e.printStackTrace();
    }
    
    return donaciones;
}

/**
 * Obtiene el monto total de donaciones de un habitante.
 */
public BigDecimal obtenerMontoTotalDonaciones(int habitanteId) {
    String sql = "SELECT COALESCE(SUM(d.monto), 0) as total " +
                "FROM donaciones d " +
                "JOIN expedientes e ON d.expediente_id = e.id " +
                "WHERE e.habitante_id = ?";
    
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, habitanteId);
        
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal("total");
            }
        }
        
    } catch (SQLException e) {
        System.err.println("❌ Error obtaining total donaciones: " + e.getMessage());
    }
    
    return BigDecimal.ZERO;
}

/**
 * Obtiene el conteo de donaciones de un habitante.
 */
public int obtenerContadorDonaciones(int habitanteId) {
    String sql = "SELECT COUNT(*) as total " +
                "FROM donaciones d " +
                "JOIN expedientes e ON d.expediente_id = e.id " +
                "WHERE e.habitante_id = ?";
    
    try (Connection conn = DatabaseManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setInt(1, habitanteId);
        
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        
    } catch (SQLException e) {
        System.err.println("❌ Error obtaining donaciones count: " + e.getMessage());
    }
    
    return 0;
}

/**
 * Mapea una fila de ResultSet a un objeto Donacion.
 */
private Donacion mapRowToDonacion(ResultSet rs) throws SQLException {
    Donacion d = new Donacion(
            rs.getInt("expediente_id"),
            rs.getString("descripcion"),
            rs.getBigDecimal("monto"),
            rs.getDate("fecha_donacion")
    );
    d.setId(rs.getInt("id"));
    d.setFechaRegistro(rs.getTimestamp("fecha_registro"));
    return d;
}

// ==================== ACTUALIZAR consultarExpedienteCompleto ====================
// AGREGAR ESTE BLOQUE DESPUÉS DE CARGAR FAENAS, ANTES DEL RETURN:


}