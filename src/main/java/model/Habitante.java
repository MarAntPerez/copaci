package model;

import java.util.Date;
import java.util.Objects;

/**
 * Clase que representa a un habitante del poblado.
 * Encapsula los datos personales básicos de un individuo.
 */
public class Habitante {

    private int id;    // Identificador único del habitante (generalmente generado por BD)
    private String nombre;    // Nombre(s) del habitante
    private String apellidoPaterno;    // Apellido paterno
    private String apellidoMaterno;    // Apellido materno (puede ser null)
    private Date fechaNacimiento;    // Fecha de nacimiento del habitante
    private String curp;    // CURP (Clave Única de Registro de Población) que identifica al habitante
    private String direccion;   // Dirección actual del habitante
    private String sexo;    // Sexo del habitante ("M", "F")
    private String division;
    private String manzana;
    private String telefono;
    private String lugarNacimiento;
    private boolean originario;
    private String estadoCivil;
    private String gradoEstudios;
    private String beneficiario;    // Grupo beneficiario ("Estudiante", "Madre soltera", "No aplica")
    private String ceritificadoComuneroNo; 

    
    // Constructor vacío necesario para ciertos frameworks y serialización
    public Habitante() {}

    public Habitante(String nombre, String apellidoPaterno, String apellidoMaterno, Date fechaNacimiento, String curp, String direccion, String sexo, String division, String manzana, String telefono, String lugarNacimiento, boolean originario, String estadoCivil, String gradoEstudios, String beneficiario, String ceritificadoComuneroNo)
    {
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.fechaNacimiento = fechaNacimiento;
        this.curp = curp;
        this.direccion = direccion;
        this.sexo = sexo;
        this.division = division;
        this.manzana = manzana;
        this.telefono = telefono;
        this.lugarNacimiento = lugarNacimiento;
        this.originario = originario;
        this.estadoCivil = estadoCivil;
        this.gradoEstudios = gradoEstudios;
        this.beneficiario = beneficiario;
        this.ceritificadoComuneroNo = ceritificadoComuneroNo;
    }

    public int getId() {    
    return id;
    }

    public String getNombre()
    {
        return nombre;
    }

    public String getApellidoPaterno()    
    {
        return apellidoPaterno;
    }

    public String getApellidoMaterno()
    {
        return apellidoMaterno;
    }

    public Date getFechaNacimiento()
    {
        return fechaNacimiento;
    }

    public String getCurp()
    {
        return curp;
    }

    public String getDireccion()
    {
        return direccion;
    }

    public String getSexo()
    {
        return sexo;
    }

    public String getDivision()
    {
        return division;
    }

    public String getManzana()
    {
        return manzana;
    }

    public String getTelefono()
    {
        return telefono;
    }

    public String getLugarNacimiento()
    {
        return lugarNacimiento;
    }

    public boolean getOriginario()
    {
        return originario;
    }

    public String getEstadoCivil()
    {
        return estadoCivil;
    }

    public String getGradoEstudios()
    {
        return gradoEstudios;
    }

    public String getBeneficiario()
    {
        return beneficiario;
    }

    // --- Métodos getter para acceder a los atributos ---
    public String getCeritificadoComuneroNo()
    {
        return ceritificadoComuneroNo;
    }

    /**
     * Obtiene el nombre completo concatenando nombre y apellidos,
     * contemplando que el apellido materno puede ser nulo.
     *
     * @return Nombre completo legible
     */
    public String getNombreCompleto()
    {
        return nombre + " " + apellidoPaterno + (apellidoMaterno != null ? " " + apellidoMaterno : "");
    }


    // --- Métodos setter para modificar los atributos ---

    public void setId(int id)
    {
        this.id = id;
    }

    public void setNombre(String nombre)
    {
        this.nombre = nombre;
    }

    public void setApellidoPaterno(String apellidoPaterno)
    {
        this.apellidoPaterno = apellidoPaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno)
    {
        this.apellidoMaterno = apellidoMaterno;
    }

    public void setFechaNacimiento(Date fechaNacimiento)
    {
        this.fechaNacimiento = fechaNacimiento;
    }

    public void setCurp(String curp)
    {
        this.curp = curp;
    }

    public void setDireccion(String direccion)
    {
        this.direccion = direccion;
    }

    public void setSexo(String sexo)
    {
        this.sexo = sexo;
    }

    public void setDivision(String division)
    {
        this.division = division;
    }

    public void setManzana(String manzana)
    {
        this.manzana = manzana;
    }

    public void setTelefono(String telefono)
    {
        this.telefono = telefono;
    }

    public void setLugarNacimiento(String lugarNacimiento)
    {
        this.lugarNacimiento = lugarNacimiento;
    }

    public void setOriginario(boolean originario)
    {
        this.originario = originario;
    }

    public void setEstadoCivil(String estadoCivil)
    {
        this.estadoCivil = estadoCivil;
    }

    public void setGradoEstudios(String gradoEstudios)
    {
        this.gradoEstudios = gradoEstudios;
    }

    public void setBeneficiario(String beneficiario)
    {
        this.beneficiario = beneficiario;
    }

    public void setCeritificadoComuneroNo(String ceritificadoComuneroNo)
    {
        this.ceritificadoComuneroNo = ceritificadoComuneroNo;
    }

    

    /**
     * Representación en String del objeto, devuelve el nombre completo.
     */
    @Override
    public String toString() {
        return getNombreCompleto();
    }

    /**
     * Comparación entre habitantes basada en ID y CURP para determinar igualdad.
     *
     * @param o Objeto a comparar
     * @return true si son iguales (mismo ID y CURP), false en caso contrario.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Habitante habitante = (Habitante) o;
        return id == habitante.id && curp.equals(habitante.curp);
    }

    /**
     * Código hash basado en ID y CURP, requerido para colecciones hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, curp);
    }
}
