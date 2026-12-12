package pe.edu.upsjb.solicitudes;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import pe.edu.upsjb.solicitudes.domain.*;import pe.edu.upsjb.solicitudes.patterns.*;
class EstadosTest {Solicitud s=new Solicitud();void move(Estado a,Estado b,String x){Estados.para(a).validar(b,x,s);}
@Test void flujoCompleto(){s.tecnico=new Tecnico();move(Estado.REGISTRADA,Estado.ASIGNADA,"");move(Estado.ASIGNADA,Estado.EN_ATENCION,"");move(Estado.EN_ATENCION,Estado.RESUELTA,"Diagnostico");}
@Test void esperaReanudar(){move(Estado.EN_ATENCION,Estado.EN_ESPERA,"Espera repuesto");move(Estado.EN_ESPERA,Estado.EN_ATENCION,"Reanudado");}
@Test void cancelar(){move(Estado.REGISTRADA,Estado.CANCELADA,"Solicitado por cliente");}
@Test void sinDiagnostico(){assertThrows(IllegalStateException.class,()->move(Estado.EN_ATENCION,Estado.RESUELTA,""));}
@Test void sinTecnico(){assertThrows(IllegalStateException.class,()->move(Estado.REGISTRADA,Estado.ASIGNADA,""));}
@Test void salto(){assertThrows(IllegalStateException.class,()->move(Estado.REGISTRADA,Estado.RESUELTA,"x"));}
@Test void repeticion(){assertThrows(IllegalStateException.class,()->move(Estado.REGISTRADA,Estado.REGISTRADA,"x"));}
@Test void terminal(){assertThrows(IllegalStateException.class,()->move(Estado.RESUELTA,Estado.CANCELADA,"x"));}
}
