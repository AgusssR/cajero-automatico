package unlar.edu.ar.service;

import unlar.edu.ar.model.CuentaBancaria;
import unlar.edu.ar.model.Transaccion;
import unlar.edu.ar.model.TipoTransaccion;
import unlar.edu.ar.exception.*;
import unlar.edu.ar.util.FormateadorUtil;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class CajeroService {
    
    private Map<String, CuentaBancaria> cuentas;
    
    private static final BigDecimal LIMITE_EXTRACCION = new BigDecimal("10000.00");

    public CajeroService() {
        this.cuentas = new HashMap<>();
    }

    public void agregarCuenta(CuentaBancaria cuenta) {
        cuentas.put(cuenta.getNumeroCuenta(), cuenta);
    }

    public CuentaBancaria buscarCuenta(String numeroCuenta) {
        return cuentas.get(numeroCuenta);
    }

    private void registrarLog(CuentaBancaria cuenta, Transaccion tx) {
        StringBuilder log = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        log.append("[")
           .append(tx.getFechaHora().format(formatter))
           .append("] ")
           .append(tx.getTipo())
           .append(": ")
           .append(FormateadorUtil.formatoMoneda(tx.getMonto()))
           .append(" | Saldo: ")
           .append(FormateadorUtil.formatoMoneda(cuenta.getSaldo()));
           
        cuenta.registrarTransaccion(log.toString());
    }

    public void depositar(String numeroCuenta, BigDecimal monto) throws CuentaInactivaException {
        CuentaBancaria cuenta = buscarCuenta(numeroCuenta);
        if (cuenta == null) return;

        if (!cuenta.isActiva()) {
            throw new CuentaInactivaException("Operación rechazada: La cuenta está inactiva.");
        }
        
        cuenta.setSaldo(cuenta.getSaldo().add(monto));
        
        Transaccion tx = new Transaccion(TipoTransaccion.DEPOSITO, monto, "Depósito en cajero");
        registrarLog(cuenta, tx);
    }

    public void extraer(String numeroCuenta, BigDecimal monto) throws CuentaInactivaException, SaldoInsuficienteException, LimiteExtraccionExcedidoException {
        CuentaBancaria cuenta = buscarCuenta(numeroCuenta);
        if (cuenta == null) return;

        if (!cuenta.isActiva()) {
            throw new CuentaInactivaException("Operación rechazada: La cuenta está inactiva.");
        }
        if (monto.compareTo(LIMITE_EXTRACCION) > 0) {
            throw new LimiteExtraccionExcedidoException("Límite excedido. Máximo por operación: $" + LIMITE_EXTRACCION);
        }
        if (cuenta.getSaldo().compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente. Su saldo actual es: $" + cuenta.getSaldo());
        }

        cuenta.setSaldo(cuenta.getSaldo().subtract(monto)); 
        
        Transaccion tx = new Transaccion(TipoTransaccion.EXTRACCION, monto, "Extracción en cajero");
        registrarLog(cuenta, tx);
    }

    public void transferir(String cuentaOrigen, String cuentaDestino, BigDecimal monto) throws CuentaInactivaException, SaldoInsuficienteException {
        CuentaBancaria origen = buscarCuenta(cuentaOrigen);
        CuentaBancaria destino = buscarCuenta(cuentaDestino);

        if (origen == null || destino == null) {
            System.out.println("Error: Una de las cuentas no existe.");
            return;
        }

        if (!origen.isActiva() || !destino.isActiva()) {
            throw new CuentaInactivaException("Operación rechazada: Una de las cuentas involucradas está inactiva.");
        }
        if (origen.getSaldo().compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para realizar la transferencia.");
        }

        origen.setSaldo(origen.getSaldo().subtract(monto));
        destino.setSaldo(destino.getSaldo().add(monto));

        Transaccion txOrigen = new Transaccion(TipoTransaccion.TRANSFERENCIA, monto, "Transferencia enviada");
        registrarLog(origen, txOrigen);

        Transaccion txDestino = new Transaccion(TipoTransaccion.TRANSFERENCIA, monto, "Transferencia recibida");
        registrarLog(destino, txDestino);
    }
}