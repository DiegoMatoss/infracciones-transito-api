package edu.pe.cibertec.infracciones.service;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Vehiculo;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertFalse;

@ExtendWith(MockitoExtension.class)
class InfractorServiceTest {

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private InfractorServiceImpl infractorService;

    @Test
    void calcularDeuda_debeSumarPendientesYVencidasConRecargo() {

        Long infractorId = 1L;
        Multa m1 = new Multa();
        m1.setMonto(200.0);
        m1.setEstado(EstadoMulta.PENDIENTE);

        Multa m2 = new Multa();
        m2.setMonto(300.0);
        m2.setEstado(EstadoMulta.VENCIDA);
        when(multaRepository.findByInfractorId(infractorId))
                .thenReturn(List.of(m1, m2));
        Double resultado = infractorService.calcularDeuda(infractorId);
        assertEquals(545.0, resultado);
    }




    @Mock
    private InfractorRepository infractorRepository;

    @Test
    void desasignarVehiculo_sinMultasPendientes_debeEliminarVehiculo() {

        Long infractorId = 1L;
        Long vehiculoId = 1L;

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(vehiculoId);
        Infractor infractor = new Infractor();
        infractor.setId(infractorId);
        infractor.setVehiculos(new ArrayList<>(List.of(vehiculo)));
        when(infractorRepository.findById(infractorId))
                .thenReturn(Optional.of(infractor));
        when(multaRepository.existsByVehiculoIdAndEstado(vehiculoId, EstadoMulta.PENDIENTE))
                .thenReturn(false);
        infractorService.desasignarVehiculo(infractorId, vehiculoId);
        assertFalse(infractor.getVehiculos().contains(vehiculo));
    }
}