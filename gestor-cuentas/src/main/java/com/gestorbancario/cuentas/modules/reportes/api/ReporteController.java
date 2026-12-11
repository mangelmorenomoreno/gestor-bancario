package com.gestorbancario.cuentas.modules.reportes.api;

import com.gestorbancario.cuentas.crosscutting.domain.common.ApiResponse;
import com.gestorbancario.cuentas.crosscutting.domain.response.reporte.EstadoCuentaResponse;
import com.gestorbancario.cuentas.crosscutting.messages.ResponseMessage;
import com.gestorbancario.cuentas.modules.reportes.mapper.ReporteApiMapper;
import com.gestorbancario.cuentas.modules.reportes.usecase.IReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final IReporteService reporteService;
    private final ReporteApiMapper mapper;

    @GetMapping
    @Operation(summary = "Consultar estado de cuenta por cliente y rango de fechas")
    public ApiResponse<EstadoCuentaResponse> consultar(
            @Parameter(description = "Rango inclusivo yyyy-MM-dd,yyyy-MM-dd", example = "2022-02-08,2022-02-10")
            @RequestParam String fecha,
            @Parameter(description = "Código del cliente", example = "CLI-002")
            @RequestParam String cliente) {

        EstadoCuentaResponse response = mapper.toResponse(
                reporteService.consultar(mapper.toQuery(cliente, fecha)));

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

}
