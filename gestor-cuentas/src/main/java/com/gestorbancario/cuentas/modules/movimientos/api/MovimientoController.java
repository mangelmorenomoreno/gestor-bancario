package com.gestorbancario.cuentas.modules.movimientos.api;

import com.gestorbancario.cuentas.crosscutting.domain.common.ApiResponse;
import com.gestorbancario.cuentas.crosscutting.domain.request.movimiento.MovimientoRequest;
import com.gestorbancario.cuentas.crosscutting.domain.request.movimiento.MovimientoUpdateRequest;
import com.gestorbancario.cuentas.crosscutting.domain.response.movimiento.MovimientoResponse;
import com.gestorbancario.cuentas.crosscutting.messages.ResponseMessage;
import com.gestorbancario.cuentas.modules.movimientos.mapper.MovimientoApiMapper;
import com.gestorbancario.cuentas.modules.movimientos.usecase.IMovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final IMovimientoService movimientoService;
    private final MovimientoApiMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<MovimientoResponse>> create(
            @Valid @RequestBody MovimientoRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String operacionId) {

        MovimientoResponse response = mapper.toResponse(
                movimientoService.create(mapper.toCommand(request, operacionId)));

        URI location = URI.create("/api/movimientos/" + response.id());

        return ResponseEntity.created(location)
                .body(ApiResponse.success(ResponseMessage.CREATED, response));

    }

    @GetMapping
    public ApiResponse<List<MovimientoResponse>> findAll(
            @RequestParam(required = false) String numeroCuenta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<MovimientoResponse> response = movimientoService.findAll(numeroCuenta, page, size)
                .stream().map(mapper::toResponse).toList();

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

    @GetMapping("/{id}")
    public ApiResponse<MovimientoResponse> findById(@PathVariable Long id) {

        MovimientoResponse response = mapper.toResponse(movimientoService.findById(id));

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

    @PutMapping("/{id}")
    public ApiResponse<MovimientoResponse> update(
            @PathVariable Long id, @Valid @RequestBody MovimientoUpdateRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String operacionId) {

        MovimientoResponse response = mapper.toResponse(
                movimientoService.update(id, mapper.toCommand(request, operacionId)));

        return ApiResponse.success(ResponseMessage.UPDATED, response);

    }

    @PatchMapping("/{id}")
    public ApiResponse<MovimientoResponse> patch(
            @PathVariable Long id, @Valid @RequestBody MovimientoUpdateRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String operacionId) {

        return update(id, request, operacionId);

    }

}
