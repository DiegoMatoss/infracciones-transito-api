package edu.pe.cibertec.infracciones.service;
import edu.pe.cibertec.infracciones.model.*;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.service.impl.MultaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MultaServiceTest {

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private InfractorRepository infractorRepository;

    @InjectMocks
    private MultaServiceImpl multaService;

    @Test
    void transferirMulta_correctamente() {

        Long multaId = 1L;

        Infractor infractorA = new Infractor();
        infractorA.setId(1L);
        infractorA.setBloqueado(false);
        Infractor infractorB = new Infractor();
        infractorB.setId(2L);
        infractorB.setBloqueado(false);
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        infractorB.setVehiculos(List.of(vehiculo));
        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setVehiculo(vehiculo);
        multa.setInfractor(infractorA);
        when(multaRepository.findById(multaId))
                .thenReturn(Optional.of(multa));
        when(infractorRepository.findById(2L))
                .thenReturn(Optional.of(infractorB));
        multaService.transferirMulta(multaId, 2L);
        assertEquals(infractorB, multa.getInfractor());
    }


    @Test
    void transferirMulta_infractorBloqueado_noDebeGuardar() {

        Long multaId = 1L;
        Infractor infractorA = new Infractor();
        infractorA.setId(1L);
        Infractor infractorB = new Infractor();
        infractorB.setId(2L);
        infractorB.setBloqueado(true);
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setVehiculo(vehiculo);
        multa.setInfractor(infractorA);
        when(multaRepository.findById(multaId))
                .thenReturn(Optional.of(multa));
        when(infractorRepository.findById(2L))
                .thenReturn(Optional.of(infractorB));
        assertThrows(RuntimeException.class, () ->
                multaService.transferirMulta(multaId, 2L)
        );
        verify(multaRepository, never()).save(any());
    }

    @Captor
    private ArgumentCaptor<Multa> multaCaptor;

    @Test
    void transferirMulta_debeGuardarMultaConNuevoInfractor() {

        Long multaId = 1L;

        Infractor infractorA = new Infractor();
        infractorA.setId(1L);
        infractorA.setBloqueado(false);
        Infractor infractorB = new Infractor();
        infractorB.setId(2L);
        infractorB.setBloqueado(false);
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        infractorB.setVehiculos(List.of(vehiculo));
        Multa multa = new Multa();
        multa.setId(multaId);
        multa.setEstado(EstadoMulta.PENDIENTE);
        multa.setVehiculo(vehiculo);
        multa.setInfractor(infractorA);
        when(multaRepository.findById(multaId))
                .thenReturn(Optional.of(multa));
        when(infractorRepository.findById(2L))
                .thenReturn(Optional.of(infractorB));
        multaService.transferirMulta(multaId, 2L);
        verify(multaRepository, times(1)).save(multaCaptor.capture());
        Multa guardada = multaCaptor.getValue();
        assertEquals(2L, guardada.getInfractor().getId());
    }
}