package pe.edu.upsjb.solicitudes.service;
import pe.edu.upsjb.solicitudes.domain.*;import java.math.*;
public class Calculadora {
 public record Desglose(BigDecimal tarifaEquipos,BigDecimal descuentoVolumen,BigDecimal descuentoCorporativo,BigDecimal urgencia,BigDecimal total){}
 public Desglose calcular(Tipo tipo,int equipos,Prioridad prioridad,boolean corporativo){
  if(tipo==null||prioridad==null||equipos<1||equipos>10)throw new IllegalArgumentException("Tipo, prioridad y cantidad de 1 a 10 obligatorios");
  BigDecimal base=BigDecimal.valueOf(tipo==Tipo.SOFTWARE?60:100).multiply(BigDecimal.valueOf(equipos));
  BigDecimal tasa=equipos>=6?new BigDecimal("0.15"):equipos>=3?new BigDecimal("0.10"):BigDecimal.ZERO;
  BigDecimal dv=base.multiply(tasa);BigDecimal dc=corporativo?base.subtract(dv).multiply(new BigDecimal("0.05")):BigDecimal.ZERO;
  BigDecimal urg=BigDecimal.valueOf(prioridad==Prioridad.CRITICA?70:prioridad==Prioridad.URGENTE?30:0);
  BigDecimal total=base.subtract(dv).subtract(dc).add(urg).setScale(2,RoundingMode.HALF_UP);
  return new Desglose(base,dv,dc,urg,total);
 }
}
