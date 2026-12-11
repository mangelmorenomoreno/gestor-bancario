package com.gestorbancario.cuentas.modules.cuentas.api;

import com.gestorbancario.cuentas.crosscutting.domain.common.ApiResponse;
import com.gestorbancario.cuentas.crosscutting.domain.request.cuenta.CuentaRequest;
import com.gestorbancario.cuentas.crosscutting.domain.request.cuenta.CuentaUpdateRequest;
import com.gestorbancario.cuentas.crosscutting.domain.response.cuenta.CuentaResponse;
import com.gestorbancario.cuentas.crosscutting.messages.ResponseMessage;
import com.gestorbancario.cuentas.modules.cuentas.mapper.CuentaApiMapper;
import com.gestorbancario.cuentas.modules.cuentas.usecase.ICuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final ICuentaService cuentaService;
    private final CuentaApiMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<CuentaResponse>> create(@Valid @RequestBody CuentaRequest request) {

        CuentaResponse response = mapper.toResponse(cuentaService.create(mapper.toCommand(request)));
        URI location = URI.create("/api/cuentas/" + response.numeroCuenta());

        return ResponseEntity.created(location)
                .body(ApiResponse.success(ResponseMessage.CREATED, response));

    }

    @GetMapping
    public ApiResponse<List<CuentaResponse>> findAll(
            @RequestParam(required = false) String clienteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<CuentaResponse> response = cuentaService.findAll(clienteId, page, size).stream()
                .map(mapper::toResponse)
                .toList();

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

    @GetMapping("/{numeroCuenta}")
    public ApiResponse<CuentaResponse> findByNumeroCuenta(@PathVariable String numeroCuenta) {

        CuentaResponse response = mapper.toResponse(cuentaService.findByNumeroCuenta(numeroCuenta));

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

    @PutMapping("/{numeroCuenta}")
    public ApiResponse<CuentaResponse> update(@PathVariable String numeroCuenta,
                                              @Valid @RequestBody CuentaUpdateRequest request) {

        CuentaResponse response = mapper.toResponse(cuentaService.update(numeroCuenta, mapper.toCommand(request)));

        return ApiResponse.success(ResponseMessage.UPDATED, response);

    }

    @PatchMapping("/{numeroCuenta}")
    public ApiResponse<CuentaResponse> patch(@PathVariable String numeroCuenta,
                                             @Valid @RequestBody CuentaUpdateRequest request) {

        CuentaResponse response = mapper.toResponse(cuentaService.patch(numeroCuenta, mapper.toCommand(request)));

        return ApiResponse.success(ResponseMessage.UPDATED, response);

    }

}
