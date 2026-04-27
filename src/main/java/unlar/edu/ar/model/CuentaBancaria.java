package unlar.edu.ar.model;

import java.math.BigDecimal;
import java.util.ArrayList;

public class CuentaBancaria {

    private final String numeroCuenta; 
    private BigDecimal saldo; 
    private String titular;
    private boolean activa;
    private ArrayList<String> historialTransacciones;

    public CuentaBancaria(String numeroCuenta, String titular, BigDecimal saldoInicial) {
        this.numeroCuenta = numeroCuenta;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.activa = true;
        this.historialTransacciones = new ArrayList<>();
    }

    public String getNumeroCuenta() { 
        return numeroCuenta; 
    }

    public BigDecimal getSaldo() { 
        return saldo; 
    }
    
    public void setSaldo(BigDecimal saldo) { 
        this.saldo = saldo; 
    }

    public String getTitular() { 
        return titular; 
    }
    
    public void setTitular(String titular) { 
        this.titular = titular; 
    }

    public boolean isActiva() { 
        return activa; 
    }
    
    public void setActiva(boolean activa) { 
        this.activa = activa; 
    }

    public ArrayList<String> getHistorialTransacciones() { 
        return historialTransacciones; 
    }

    public void registrarTransaccion(String detalle) {
        this.historialTransacciones.add(detalle);
    }
}