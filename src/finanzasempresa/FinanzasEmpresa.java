package finanzasempresa;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.*;

public class FinanzasEmpresa {

    // ===== Utilidades de entrada y formato =====
    private static final Scanner SC = new Scanner(System.in, "UTF-8");
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    private static String inputLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static BigDecimal inputMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim().replace(",", "");
            if (s.equalsIgnoreCase("fin")) return null; // convención para terminar listas
            try {
                BigDecimal bd = new BigDecimal(s);
                return bd.setScale(2, RoundingMode.HALF_UP);
            } catch (Exception e) {
                System.out.println("  Valor inválido. Escribe un número (o 'fin' para terminar).");
            }
        }
    }

    private static void pressEnter() {
        System.out.println("\nPresiona ENTER para continuar...");
        SC.nextLine();
    }

    private static String money(BigDecimal v) {
        if (v == null) return CURRENCY.format(BigDecimal.ZERO);
        return CURRENCY.format(v);
    }

    // ===== Modelos =====
    static class Empresa {
        String nombre;
        String periodo; // p.ej., "Ene–Dic 2025" o "al 31-dic-2025"
        Empresa(String nombre, String periodo) {
            this.nombre = nombre;
            this.periodo = periodo;
        }
    }

    static class BalanceGeneral {
        // Activos
        LinkedHashMap<String, BigDecimal> activosCP = new LinkedHashMap<>();
        LinkedHashMap<String, BigDecimal> activosLP = new LinkedHashMap<>();
        // Pasivos
        LinkedHashMap<String, BigDecimal> pasivosCP = new LinkedHashMap<>();
        LinkedHashMap<String, BigDecimal> pasivosLP = new LinkedHashMap<>();
        // Capital
        LinkedHashMap<String, BigDecimal> capital = new LinkedHashMap<>();

        BigDecimal total(Map<String, BigDecimal> m) {
            return m.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        BigDecimal totalActivos() { return total(activosCP).add(total(activosLP)); }
        BigDecimal totalPasivos() { return total(pasivosCP).add(total(pasivosLP)); }
        BigDecimal totalCapital() { return total(capital); }
        BigDecimal pasivoMasCapital() { return totalPasivos().add(totalCapital()); }
    }

    static class EstadoResultados {
        LinkedHashMap<String, BigDecimal> ingresos = new LinkedHashMap<>();
        LinkedHashMap<String, BigDecimal> costosVenta = new LinkedHashMap<>();
        LinkedHashMap<String, BigDecimal> gastosOperacion = new LinkedHashMap<>(); // administración, ventas, etc.
        LinkedHashMap<String, BigDecimal> otrosIngresos = new LinkedHashMap<>();
        LinkedHashMap<String, BigDecimal> otrosGastos = new LinkedHashMap<>();
        BigDecimal tasaImpuestos = BigDecimal.ZERO; // 0.30 = 30%

        BigDecimal total(Map<String, BigDecimal> m) {
            return m.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal ventasNetas() { return total(ingresos); }
        BigDecimal costoVentas() { return total(costosVenta); }
        BigDecimal utilidadBruta() { return ventasNetas().subtract(costoVentas()); }
        BigDecimal gastosOp() { return total(gastosOperacion); }
        BigDecimal utilidadOperativa() { return utilidadBruta().subtract(gastosOp()); }
        BigDecimal otrosIng() { return total(otrosIngresos); }
        BigDecimal otrosGast() { return total(otrosGastos); }
        BigDecimal utilidadAntesImpuestos() { return utilidadOperativa().add(otrosIng()).subtract(otrosGast()); }
        BigDecimal impuestos() {
            BigDecimal ua = utilidadAntesImpuestos();
            if (ua.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
            return ua.multiply(tasaImpuestos).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal utilidadNeta() { return utilidadAntesImpuestos().subtract(impuestos()); }
    }

    // ===== Captura genérica de cuentas =====
    private static void capturarCuentas(String titulo, LinkedHashMap<String, BigDecimal> mapa) {
        System.out.println("\n-- " + titulo + " --");
        System.out.println("Escribe nombre de la cuenta y su importe. Escribe 'fin' en IMPORTE para terminar.");
        while (true) {
            String nombre = inputLine("  Nombre de cuenta: ");
            if (nombre.isEmpty()) {
                System.out.println("  El nombre no puede estar vacío.");
                continue;
            }
            BigDecimal importe = inputMoney("  Importe (número o 'fin'): ");
            if (importe == null) break;
            mapa.put(nombre, importe);
        }
    }

    // ===== Impresión de reportes =====
    private static void imprimirBalance(Empresa emp, BalanceGeneral bg) {
        System.out.println("\n====================================================");
        System.out.println("                 BALANCE GENERAL");
        System.out.println("----------------------------------------------------");
        System.out.println(emp.nombre.toUpperCase());
        System.out.println("Al " + emp.periodo);
        System.out.println("Expresado en MXN\n");

        // Activos
        System.out.println("ACTIVOS");
        System.out.println("  Activo Circulante:");
        imprimirTabla(bg.activosCP);
        System.out.printf("    Total Activo Circulante: %s%n", money(bg.total(bg.activosCP)));
        System.out.println("  Activo No Circulante:");
        imprimirTabla(bg.activosLP);
        System.out.printf("    Total Activo No Circulante: %s%n", money(bg.total(bg.activosLP)));
        System.out.printf("  Total Activos: %s%n%n", money(bg.totalActivos()));

        // Pasivo
        System.out.println("PASIVOS");
        System.out.println("  Pasivo a Corto Plazo:");
        imprimirTabla(bg.pasivosCP);
        System.out.printf("    Total Pasivo a Corto Plazo: %s%n", money(bg.total(bg.pasivosCP)));
        System.out.println("  Pasivo a Largo Plazo:");
        imprimirTabla(bg.pasivosLP);
        System.out.printf("    Total Pasivo a Largo Plazo: %s%n", money(bg.total(bg.pasivosLP)));
        System.out.printf("  Total Pasivos: %s%n%n", money(bg.totalPasivos()));

        // Capital
        System.out.println("CAPITAL CONTABLE");
        imprimirTabla(bg.capital);
        System.out.printf("  Total Capital: %s%n%n", money(bg.totalCapital()));

        System.out.printf("PASIVO + CAPITAL: %s%n", money(bg.pasivoMasCapital()));

        // Verificación
        BigDecimal dif = bg.totalActivos().subtract(bg.pasivoMasCapital()).setScale(2, RoundingMode.HALF_UP);
        if (dif.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("\n✔ Cuadra: Activos = Pasivos + Capital.");
        } else {
            System.out.println("\n⚠ No cuadra: Activos - (Pasivos + Capital) = " + money(dif));
            System.out.println("   Revisa las capturas o registra la utilidad neta retenida en Capital.");
        }
        System.out.println("====================================================\n");
    }

    private static void imprimirTabla(LinkedHashMap<String, BigDecimal> mapa) {
        if (mapa.isEmpty()) {
            System.out.println("    (sin cuentas registradas)");
            return;
        }
        for (Map.Entry<String, BigDecimal> e : mapa.entrySet()) {
            System.out.printf("    %-30s %15s%n", e.getKey(), money(e.getValue()));
        }
    }

    private static void imprimirEstadoResultados(Empresa emp, EstadoResultados er) {
        System.out.println("\n====================================================");
        System.out.println("               ESTADO DE RESULTADOS");
        System.out.println("----------------------------------------------------");
        System.out.println(emp.nombre.toUpperCase());
        System.out.println("Por el periodo: " + emp.periodo);
        System.out.println("Expresado en MXN\n");

        System.out.println("INGRESOS:");
        imprimirTabla(er.ingresos);
        System.out.printf("  Ventas netas: %s%n%n", money(er.ventasNetas()));

        System.out.println("COSTO DE VENTAS:");
        imprimirTabla(er.costosVenta);
        System.out.printf("  Costo de ventas: %s%n%n", money(er.costoVentas()));

        System.out.printf("UTILIDAD BRUTA: %s%n%n", money(er.utilidadBruta()));

        System.out.println("GASTOS DE OPERACIÓN:");
        imprimirTabla(er.gastosOperacion);
        System.out.printf("  Total gastos de operación: %s%n%n", money(er.gastosOp()));

        System.out.printf("UTILIDAD OPERATIVA: %s%n%n", money(er.utilidadOperativa()));

        System.out.println("OTROS INGRESOS:");
        imprimirTabla(er.otrosIngresos);
        System.out.printf("  Total otros ingresos: %s%n%n", money(er.otrosIng()));

        System.out.println("OTROS GASTOS:");
        imprimirTabla(er.otrosGastos);
        System.out.printf("  Total otros gastos: %s%n%n", money(er.otrosGast()));

        System.out.printf("UTILIDAD ANTES DE IMPUESTOS: %s%n", money(er.utilidadAntesImpuestos()));
        System.out.printf("  Tasa de impuestos: %s%n", er.tasaImpuestos.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%%");
        System.out.printf("  Impuestos: %s%n", money(er.impuestos()));
        System.out.printf("UTILIDAD NETA: %s%n", money(er.utilidadNeta()));
        System.out.println("====================================================\n");
    }

    // ===== Captura específica =====
    private static BalanceGeneral capturarBalance() {
        BalanceGeneral bg = new BalanceGeneral();
        capturarCuentas("Activo Circulante (ej. Caja, Bancos, Clientes, Inventarios)", bg.activosCP);
        capturarCuentas("Activo No Circulante (ej. Propiedad, Planta y Equipo, Depósitos en garantía)", bg.activosLP);
        capturarCuentas("Pasivo a Corto Plazo (ej. Proveedores, Impuestos por pagar)", bg.pasivosCP);
        capturarCuentas("Pasivo a Largo Plazo (ej. Créditos bancarios LP, Arrendamientos)", bg.pasivosLP);
        capturarCuentas("Capital Contable (ej. Capital social, Utilidades retenidas)", bg.capital);
        return bg;
    }

    private static EstadoResultados capturarEstadoResultados() {
        EstadoResultados er = new EstadoResultados();
        capturarCuentas("Ingresos (ej. Ventas, Servicios)", er.ingresos);
        capturarCuentas("Costo de ventas (ej. Materia prima, Mano de obra directa)", er.costosVenta);
        capturarCuentas("Gastos de operación (ej. Nómina adm., Publicidad, Renta, Luz)", er.gastosOperacion);
        capturarCuentas("Otros ingresos (ej. Intereses a favor)", er.otrosIngresos);
        capturarCuentas("Otros gastos (ej. Intereses a cargo, Pérdidas cambiarias)", er.otrosGastos);

        while (true) {
            String t = inputLine("Tasa de impuestos (porcentaje, p.ej. 30 para 30%): ").replace("%", "").trim();
            try {
                BigDecimal p = new BigDecimal(t);
                er.tasaImpuestos = p.divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
                break;
            } catch (Exception e) {
                System.out.println("  Valor inválido. Intenta de nuevo.");
            }
        }
        return er;
    }

    // ===== Menú =====
    private static void mostrarMenu() {
        System.out.println("==============================================");
        System.out.println("  Sistema Financiero – Balance/Resultados");
        System.out.println("==============================================");
        System.out.println("1) Capturar y generar BALANCE GENERAL");
        System.out.println("2) Capturar y generar ESTADO DE RESULTADOS");
        System.out.println("3) Capturar y generar AMBOS");
        System.out.println("0) Salir");
    }

    public static void main(String[] args) {
        System.out.println("Bienvenido. Este programa genera Balance General y/o Estado de Resultados.\n");

        String nombre = inputLine("Nombre de la empresa: ");
        while (nombre.isEmpty()) nombre = inputLine("Nombre de la empresa (no vacío): ");
        String periodo = inputLine("Periodo (ej. 'al 31-dic-2025' o 'Ene–Dic 2025'): ");
        while (periodo.isEmpty()) periodo = inputLine("Periodo (no vacío): ");

        Empresa emp = new Empresa(nombre, periodo);

        while (true) {
            mostrarMenu();
            String op = inputLine("Elige una opción: ");
            switch (op) {
                case "1": {
                    BalanceGeneral bg = capturarBalance();
                    imprimirBalance(emp, bg);
                    pressEnter();
                    break;
                }
                case "2": {
                    EstadoResultados er = capturarEstadoResultados();
                    imprimirEstadoResultados(emp, er);
                    pressEnter();
                    break;
                }
                case "3": {
                    System.out.println("\nPrimero capturaremos el ESTADO DE RESULTADOS.");
                    EstadoResultados er = capturarEstadoResultados();
                    imprimirEstadoResultados(emp, er);

                    System.out.println("\nAhora capturaremos el BALANCE GENERAL.");
                    BalanceGeneral bg = capturarBalance();

                    // Sugerencia automática: si hay utilidad neta, ofrecer registrarla en capital
                    BigDecimal utilNeta = er.utilidadNeta();
                    if (utilNeta.compareTo(BigDecimal.ZERO) != 0) {
                        System.out.printf("¿Deseas trasladar la UTILIDAD NETA (%s) al Capital (utilidades retenidas)? [s/n]: ",
                                money(utilNeta));
                        String s = SC.nextLine().trim().toLowerCase(Locale.ROOT);
                        if (s.startsWith("s")) {
                            bg.capital.merge("Utilidades retenidas del periodo", utilNeta, BigDecimal::add);
                            System.out.println("  → Utilidad neta registrada en Capital.");
                        }
                    }
                    imprimirBalance(emp, bg);
                    pressEnter();
                    break;
                }
                case "0":
                    System.out.println("¡Gracias por usar el sistema!"); return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }
}
