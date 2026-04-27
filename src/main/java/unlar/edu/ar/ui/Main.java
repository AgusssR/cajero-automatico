package unlar.edu.ar.ui;

import unlar.edu.ar.model.CuentaBancaria;
import unlar.edu.ar.service.CajeroService;
import unlar.edu.ar.util.FormateadorUtil;
import unlar.edu.ar.exception.*;

import java.math.BigDecimal;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    private static CajeroService cajero = new CajeroService();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        inicializarCuentas();
        
        boolean salir = false;
        
        while (!salir) {
            System.out.println("\n=== CAJERO AUTOMÁTICO UNLaR ===");
            System.out.println("1. Consultar Saldo");
            System.out.println("2. Depositar");
            System.out.println("3. Extraer");
            System.out.println("4. Transferir");
            System.out.println("5. Ver Historial");
            System.out.println("6. Salir");
            System.out.print("Elija una opción: ");

            try {
                int opcion = scanner.nextInt();
                scanner.nextLine(); 

                salir = switch (opcion) {
                    case 1 -> { consultarSaldo(); yield false; }
                    case 2 -> { realizarDeposito(); yield false; }
                    case 3 -> { realizarExtraccion(); yield false; }
                    case 4 -> { realizarTransferencia(); yield false; }
                    case 5 -> { verHistorial(); yield false; }
                    case 6 -> { System.out.println("Gracias por usar el Cajero UNLaR. ¡Hasta luego!"); yield true; }
                    default -> { System.out.println("Opción incorrecta. Intente de nuevo."); yield false; }
                };

            } catch (InputMismatchException e) {
                System.out.println("Error: Por favor ingrese un número válido.");
                scanner.nextLine(); 
            } catch (Exception e) {
                System.out.println("Ocurrió un error inesperado: " + e.getMessage());
            }
        }
    }

    private static void inicializarCuentas() {
        cajero.agregarCuenta(new CuentaBancaria("111", "Agustina Rios", new BigDecimal("50000.00")));
        cajero.agregarCuenta(new CuentaBancaria("222", "Ana Mercado", new BigDecimal("25000.00")));
        cajero.agregarCuenta(new CuentaBancaria("333", "Shaiel Casimiro", new BigDecimal("10000.00")));
        System.out.println("Cuentas de prueba cargadas con éxito. (Nros: 111, 222, 333)");
    }

    private static void consultarSaldo() {
        System.out.print("Ingrese su número de cuenta: ");
        String nro = scanner.nextLine();
        CuentaBancaria cuenta = cajero.buscarCuenta(nro);
        
        if (cuenta != null) {
            System.out.println("Titular: " + cuenta.getTitular());
            System.out.println("Saldo actual: " + FormateadorUtil.formatoMoneda(cuenta.getSaldo()));
        } else {
            System.out.println("Cuenta no encontrada.");
        }
    }

    private static void realizarDeposito() {
        try {
            System.out.print("Ingrese su número de cuenta: ");
            String nro = scanner.nextLine();
            System.out.print("Ingrese monto a depositar: $");
            BigDecimal monto = scanner.nextBigDecimal();

            cajero.depositar(nro, monto);
            System.out.println("Depósito exitoso.");
        } catch (CuentaInactivaException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Error: Ingrese un monto numérico válido.");
        }
    }

    private static void realizarExtraccion() {
        try {
            System.out.print("Ingrese su número de cuenta: ");
            String nro = scanner.nextLine();
            System.out.print("Ingrese monto a extraer: $");
            BigDecimal monto = scanner.nextBigDecimal();

            cajero.extraer(nro, monto);
            System.out.println("Extracción exitosa. Retire su dinero.");
        } catch (CuentaInactivaException | SaldoInsuficienteException | LimiteExtraccionExcedidoException e) {
            System.out.println("Atención: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Error: Ingrese un monto numérico válido.");
        }
    }

    private static void realizarTransferencia() {
        try {
            System.out.print("Ingrese SU número de cuenta (Origen): ");
            String origen = scanner.nextLine();
            System.out.print("Ingrese el número de cuenta DESTINO: ");
            String destino = scanner.nextLine();
            System.out.print("Ingrese monto a transferir: $");
            BigDecimal monto = scanner.nextBigDecimal();

            cajero.transferir(origen, destino, monto);
            System.out.println("Transferencia realizada con éxito.");
        } catch (CuentaInactivaException | SaldoInsuficienteException e) {
            System.out.println("Atención: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Error: Ingrese un monto numérico válido.");
        }
    }

    private static void verHistorial() {
     System.out.print("Ingrese su número de cuenta: ");
     String nro = scanner.nextLine();
     CuentaBancaria cuenta = cajero.buscarCuenta(nro);

     if (cuenta != null) {
         System.out.println("\n--- HISTORIAL DE TRANSACCIONES ---");
         if (cuenta.getHistorialTransacciones().isEmpty()) {
             System.out.println("No hay movimientos registrados.");
         } else {
             int totalLogs = cuenta.getHistorialTransacciones().size();
             int inicio = Math.max(0, totalLogs - 10); 
             for (int i = inicio; i < totalLogs; i++) {
                 System.out.println(cuenta.getHistorialTransacciones().get(i));
             }
         }
         System.out.println("----------------------------------");
     } else {
         System.out.println("Cuenta no encontrada.");
     }
 }
}