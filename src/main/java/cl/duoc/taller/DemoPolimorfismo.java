package cl.duoc.taller;

import cl.duoc.taller.model.Cotizable;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.model.ServicioTecnico;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Demostración por consola de polimorfismo (EA1):
 * una colección tipada List<ServicioTecnico> con objetos de ambos subtipos.
 * Al recorrerla, cada objeto responde obtenerResultado() según su clase real.
 *
 * Ejecutar: mvn compile exec:java -Dexec.mainClass=cl.duoc.taller.DemoPolimorfismo
 */
public class DemoPolimorfismo {

    public static void main(String[] args) {
        List<ServicioTecnico> servicios = new ArrayList<>();
        servicios.add(new Diagnostico("A-01", "Diagnóstico general de bicicleta", new BigDecimal("12000")));
        servicios.add(new Reparacion("B-02", "Cambio de cadena y piñones", new BigDecimal("8000")));
        servicios.add(new Diagnostico("A-02", "Revisión de frenos", new BigDecimal("15000")));
        servicios.add(new Reparacion("B-03", "Centrado de ruedas", new BigDecimal("10500")));

        int diagnosticos = 0;
        int reparaciones = 0;

        for (ServicioTecnico s : servicios) {
            // Llamada polimórfica: el mismo mensaje, distinta respuesta.
            Cotizable c = s;
            System.out.printf("%-6s %-34s %-12s %s%n", s.getCodigo(), s.getNombre(), s.getTipo(), c.obtenerResultado());

            if (s instanceof Diagnostico) {
                diagnosticos++;
            } else {
                reparaciones++;
            }
        }
        System.out.println("Diagnósticos: " + diagnosticos + " | Reparaciones: " + reparaciones);
    }
}
