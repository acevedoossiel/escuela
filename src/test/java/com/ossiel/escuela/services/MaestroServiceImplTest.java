package com.ossiel.escuela.services;

import com.ossiel.escuela.dto.maestros.MaestroRequest;
import com.ossiel.escuela.dto.maestros.MaestroResponse;
import com.ossiel.escuela.entities.Maestro;
import com.ossiel.escuela.exceptions.ConflictoException;
import com.ossiel.escuela.exceptions.EntidadRelacionadaException;
import com.ossiel.escuela.exceptions.RecursoNoEncontradoException;
import com.ossiel.escuela.mappers.MaestroMapper;
import com.ossiel.escuela.repositories.GrupoRepository;
import com.ossiel.escuela.repositories.MaestroRepository;
import com.ossiel.escuela.services.maestros.MaestroServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaestroServiceImplTest {

    @Mock
    private MaestroRepository maestroRepository;

    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private MaestroMapper maestroMapper;

    @InjectMocks
    private MaestroServiceImpl maestroService;

    @Test
    void registrar_datosValidos_registraMaestro() {
        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );
        Maestro maestroEntidad = Maestro.crear(
                "Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );
        MaestroResponse responseEsperado = new MaestroResponse(
                1L, "Máximo Décimo Meridio", "maximo@escuela.edu.mx", "1234567890", List.of()
        );

        when(maestroRepository.existsByEmailIgnoreCase("maximo@escuela.edu.mx")).thenReturn(false);
        when(maestroRepository.existsByTelefono("1234567890")).thenReturn(false);
        when(maestroMapper.requestAEntidad(request)).thenReturn(maestroEntidad);
        when(maestroRepository.saveAndFlush(maestroEntidad)).thenReturn(maestroEntidad);
        when(maestroMapper.entidadAResponse(maestroEntidad)).thenReturn(responseEsperado);

        // Act
        MaestroResponse resultado = maestroService.registrar(request);

        // Assert
        assertNotNull(resultado);
        assertEquals("Máximo Décimo Meridio", resultado.nombre());
        assertEquals("maximo@escuela.edu.mx", resultado.email());
        verify(maestroRepository).saveAndFlush(maestroEntidad);
    }

    @Test
    void registrar_emailDuplicado_lanzaConflictoException() {
        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );
        when(maestroRepository.existsByEmailIgnoreCase("maximo@escuela.edu.mx")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> maestroService.registrar(request));
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void registrar_telefonoDuplicado_lanzaConflictoException() {
        // Arrange
        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );
        when(maestroRepository.existsByEmailIgnoreCase("maximo@escuela.edu.mx")).thenReturn(false);
        when(maestroRepository.existsByTelefono("1234567890")).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> maestroService.registrar(request));
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void obtenerPorId_maestroExistente_retornaMaestro() {
        // Arrange
        Long id = 1L;
        Maestro maestro = Maestro.builder()
                .id(id)
                .nombre("Máximo")
                .apellidoPaterno("Décimo")
                .apellidoMaterno("Meridio")
                .email("maximo@escuela.edu.mx")
                .telefono("1234567890")
                .build();
        MaestroResponse responseEsperado = new MaestroResponse(
                id, "Máximo Décimo Meridio", "maximo@escuela.edu.mx", "1234567890", List.of()
        );

        when(maestroRepository.findById(id)).thenReturn(Optional.of(maestro));
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(responseEsperado);

        // Act
        MaestroResponse resultado = maestroService.obtenerPorId(id);

        // Assert
        assertEquals(id, resultado.id());
        assertEquals("Máximo Décimo Meridio", resultado.nombre());
    }

    @Test
    void obtenerPorId_idInexistente_lanzaRecursoNoEncontradoException() {
        // Arrange
        Long idInexistente = 999L;
        when(maestroRepository.findById(idInexistente)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> maestroService.obtenerPorId(idInexistente));
    }

    @Test
    void listar_conMaestros_retornaLista() {
        // Arrange
        Maestro maestro1 = Maestro.crear("Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890");
        Maestro maestro2 = Maestro.crear("Héctor", "Ramírez", "Soto", "hector@escuela.edu.mx", "9531234567");

        MaestroResponse resp1 = new MaestroResponse(1L, "Máximo Décimo Meridio", "maximo@escuela.edu.mx", "1234567890", List.of());
        MaestroResponse resp2 = new MaestroResponse(2L, "Héctor Ramírez Soto", "hector@escuela.edu.mx", "9531234567", List.of());

        when(maestroRepository.findAll()).thenReturn(List.of(maestro1, maestro2));
        when(maestroMapper.entidadAResponse(maestro1)).thenReturn(resp1);
        when(maestroMapper.entidadAResponse(maestro2)).thenReturn(resp2);

        // Act
        List<MaestroResponse> resultado = maestroService.listar();

        // Assert
        assertEquals(2, resultado.size());
        assertEquals("Máximo Décimo Meridio", resultado.get(0).nombre());
        assertEquals("Héctor Ramírez Soto", resultado.get(1).nombre());
    }

    @Test
    void listar_errorDeRepositorio_propagaExcepcion() {
        // Arrange
        when(maestroRepository.findAll()).thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> maestroService.listar());
    }

    @Test
    void actualizar_mismoEmailYTelefonoPropios_actualizaMaestro() {
        // Arrange
        Long id = 1L;
        Maestro maestro = Maestro.builder()
                .id(id)
                .nombre("Máximo")
                .apellidoPaterno("Décimo")
                .apellidoMaterno("Meridio")
                .email("maximo@escuela.edu.mx")
                .telefono("1234567890")
                .build();

        MaestroRequest request = new MaestroRequest(
                "Máximo Aurelio", "Décimo", "Meridio", "maximo@escuela.edu.mx", "1234567890"
        );
        MaestroResponse responseEsperado = new MaestroResponse(
                id, "Máximo Aurelio Décimo Meridio", "maximo@escuela.edu.mx", "1234567890", List.of()
        );

        when(maestroRepository.findById(id)).thenReturn(Optional.of(maestro));
        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot("maximo@escuela.edu.mx", id)).thenReturn(false);
        when(maestroRepository.existsByTelefonoAndIdNot("1234567890", id)).thenReturn(false);
        when(maestroRepository.saveAndFlush(maestro)).thenReturn(maestro);
        when(maestroMapper.entidadAResponse(maestro)).thenReturn(responseEsperado);

        // Act
        MaestroResponse resultado = maestroService.actualizar(request, id);

        // Assert
        assertEquals("Máximo Aurelio Décimo Meridio", resultado.nombre());
        verify(maestroRepository).saveAndFlush(maestro);
    }

    @Test
    void actualizar_emailDeOtroMaestro_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Maestro maestro = Maestro.builder()
                .id(id)
                .nombre("Máximo")
                .apellidoPaterno("Décimo")
                .apellidoMaterno("Meridio")
                .email("maximo@escuela.edu.mx")
                .telefono("1234567890")
                .build();

        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "otro@escuela.edu.mx", "1234567890"
        );

        when(maestroRepository.findById(id)).thenReturn(Optional.of(maestro));
        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot("otro@escuela.edu.mx", id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> maestroService.actualizar(request, id));
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void actualizar_telefonoDeOtroMaestro_lanzaConflictoException() {
        // Arrange
        Long id = 1L;
        Maestro maestro = Maestro.builder()
                .id(id)
                .nombre("Máximo")
                .apellidoPaterno("Décimo")
                .apellidoMaterno("Meridio")
                .email("maximo@escuela.edu.mx")
                .telefono("1234567890")
                .build();

        MaestroRequest request = new MaestroRequest(
                "Máximo", "Décimo", "Meridio", "maximo@escuela.edu.mx", "9999999999"
        );

        when(maestroRepository.findById(id)).thenReturn(Optional.of(maestro));
        when(maestroRepository.existsByEmailIgnoreCaseAndIdNot("maximo@escuela.edu.mx", id)).thenReturn(false);
        when(maestroRepository.existsByTelefonoAndIdNot("9999999999", id)).thenReturn(true);

        // Act & Assert
        assertThrows(ConflictoException.class, () -> maestroService.actualizar(request, id));
        verify(maestroRepository, never()).saveAndFlush(any());
    }

    @Test
    void eliminar_sinGrupos_eliminaMaestro() {
        // Arrange
        Long id = 1L;
        Maestro maestro = Maestro.builder()
                .id(id)
                .nombre("Máximo")
                .apellidoPaterno("Décimo")
                .apellidoMaterno("Meridio")
                .build();

        when(maestroRepository.findById(id)).thenReturn(Optional.of(maestro));
        when(grupoRepository.existsByMaestroId(id)).thenReturn(false);

        // Act
        maestroService.eliminar(id);

        // Assert
        verify(maestroRepository).delete(maestro);
        verify(maestroRepository).flush();
    }

    @Test
    void eliminar_conGrupos_lanzaEntidadRelacionadaException() {
        // Arrange
        Long id = 1L;
        Maestro maestro = Maestro.builder()
                .id(id)
                .nombre("Máximo")
                .apellidoPaterno("Décimo")
                .apellidoMaterno("Meridio")
                .build();

        when(maestroRepository.findById(id)).thenReturn(Optional.of(maestro));
        when(grupoRepository.existsByMaestroId(id)).thenReturn(true);

        // Act & Assert
        assertThrows(EntidadRelacionadaException.class, () -> maestroService.eliminar(id));
        verify(maestroRepository, never()).delete(any());
        verify(maestroRepository, never()).flush();
    }
}