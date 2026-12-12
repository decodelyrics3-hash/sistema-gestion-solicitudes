package pe.edu.upsjb.solicitudes.patterns;
import pe.edu.upsjb.solicitudes.domain.*;
public final class Estados {
 private Estados(){}
 private static void requerido(String x,String campo){if(x==null||x.isBlank())throw new IllegalStateException(campo+" obligatorio");}
 private static void permitido(boolean ok){if(!ok)throw new IllegalStateException("Transicion no permitida");}
 public static EstadoSolicitud para(Estado e){return switch(e){case REGISTRADA->new Registrada();case ASIGNADA->new Asignada();case EN_ATENCION->new EnAtencion();case EN_ESPERA->new EnEspera();case RESUELTA->new Resuelta();case CANCELADA->new Cancelada();};}
 public static final class Registrada implements EstadoSolicitud {public Estado nombre(){return Estado.REGISTRADA;}public void validar(Estado d,String x,Solicitud s){permitido(d==Estado.ASIGNADA||d==Estado.CANCELADA);if(d==Estado.ASIGNADA&&s.tecnico==null)throw new IllegalStateException("Tecnico obligatorio");if(d==Estado.CANCELADA)requerido(x,"Motivo");}}
 public static final class Asignada implements EstadoSolicitud {public Estado nombre(){return Estado.ASIGNADA;}public void validar(Estado d,String x,Solicitud s){permitido(d==Estado.EN_ATENCION||d==Estado.CANCELADA);if(d==Estado.EN_ATENCION&&s.tecnico==null)throw new IllegalStateException("Tecnico obligatorio");if(d==Estado.CANCELADA)requerido(x,"Motivo");}}
 public static final class EnAtencion implements EstadoSolicitud {public Estado nombre(){return Estado.EN_ATENCION;}public void validar(Estado d,String x,Solicitud s){permitido(d==Estado.RESUELTA||d==Estado.EN_ESPERA);requerido(x,d==Estado.RESUELTA?"Diagnostico":"Motivo");}}
 public static final class EnEspera implements EstadoSolicitud {public Estado nombre(){return Estado.EN_ESPERA;}public void validar(Estado d,String x,Solicitud s){permitido(d==Estado.EN_ATENCION);requerido(x,"Observacion de reanudacion");}}
 public static final class Resuelta implements EstadoSolicitud {public Estado nombre(){return Estado.RESUELTA;}public void validar(Estado d,String x,Solicitud s){permitido(false);}}
 public static final class Cancelada implements EstadoSolicitud {public Estado nombre(){return Estado.CANCELADA;}public void validar(Estado d,String x,Solicitud s){permitido(false);}}
}
