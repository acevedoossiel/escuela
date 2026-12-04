CREATE ALIAS IF NOT EXISTS GENERAR_MATRICULA AS '
String generarMatricula(String nombre, String paterno, String materno) {
    String p = paterno.trim().toUpperCase();
    String m = materno.trim().toUpperCase();
    String n = nombre.trim().toUpperCase();
    String base = (p.length() >= 2 ? p.substring(0, 2) : p)
                + (m.length() >= 2 ? m.substring(0, 2) : m)
                + (n.length() >= 2 ? n.substring(0, 2) : n);
    String sufijo = String.format("%04d", Math.abs((nombre + paterno + materno).hashCode()) % 10000);
    return (base + sufijo).substring(0, 10);
}
';

CREATE ALIAS IF NOT EXISTS GENERAR_EMAIL AS '
String generarEmail(String nombre, String paterno, String materno) {
    return (nombre.trim() + "." + paterno.trim() + "." + materno.trim()
            + "." + Math.abs((nombre + paterno + materno).hashCode()) % 10000
            + "@escuela.com.mx").toLowerCase().replace(" ", "");
}
';