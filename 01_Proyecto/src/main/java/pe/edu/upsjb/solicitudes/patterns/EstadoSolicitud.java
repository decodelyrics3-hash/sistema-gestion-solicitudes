package pe.edu.upsjb.solicitudes.patterns;import pe.edu.upsjb.solicitudes.domain.*;public interface EstadoSolicitud {Estado nombre();void validar(Estado destino,String detalle,Solicitud solicitud);}
