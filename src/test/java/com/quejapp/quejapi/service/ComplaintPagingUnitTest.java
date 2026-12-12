package com.quejapp.quejapi.service;

import com.quejapp.quejapi.dto.ComplaintSearch;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ComplaintPaging - Pruebas Unitarias")
class ComplaintPagingUnitTest {

    @Test
    @DisplayName("Sin datos del cliente usa valores por defecto en lugar de fallar")
    void valoresPorDefecto() {
        Pageable p = ComplaintPaging.of(new ComplaintSearch());

        assertEquals(0, p.getPageNumber());
        assertEquals(10, p.getPageSize());
        assertEquals(Sort.Direction.ASC, p.getSort().getOrderFor("recievedDate").getDirection());
    }

    @Test
    @DisplayName("El tamaño de página tiene tope")
    void tamanoConTope() {
        ComplaintSearch request = new ComplaintSearch();
        request.setSize(100000);

        assertEquals(100, ComplaintPaging.of(request).getPageSize());
    }

    @Test
    @DisplayName("Página negativa y tamaño inválido se corrigen")
    void valoresInvalidos() {
        ComplaintSearch request = new ComplaintSearch();
        request.setPage(-5);
        request.setSize(0);

        Pageable p = ComplaintPaging.of(request);

        assertEquals(0, p.getPageNumber());
        assertEquals(10, p.getPageSize());
    }

    @Test
    @DisplayName("Un campo de orden que no está permitido se reemplaza por la fecha de recepción")
    void ordenNoPermitido() {
        ComplaintSearch request = new ComplaintSearch();
        request.setSortBy("userProfile.email");
        request.setSortDirection("desc");

        Pageable p = ComplaintPaging.of(request);

        assertNull(p.getSort().getOrderFor("userProfile.email"));
        assertEquals(Sort.Direction.DESC, p.getSort().getOrderFor("recievedDate").getDirection());
    }

    @Test
    @DisplayName("Un campo permitido se respeta")
    void ordenPermitido() {
        ComplaintSearch request = new ComplaintSearch();
        request.setSortBy("status");

        assertNotNull(ComplaintPaging.of(request).getSort().getOrderFor("status"));
    }
}
