package com.gestorbancario.clientes.modules.clientes.api;

import com.gestorbancario.clientes.crosscutting.domain.common.ApiResponse;
import com.gestorbancario.clientes.crosscutting.domain.request.cliente.ClientePatchRequest;
import com.gestorbancario.clientes.crosscutting.domain.request.cliente.ClienteRequest;
import com.gestorbancario.clientes.crosscutting.domain.response.cliente.ClienteResponse;
import com.gestorbancario.clientes.crosscutting.messages.ResponseMessage;
import com.gestorbancario.clientes.modules.clientes.mapper.ClienteApiMapper;
import com.gestorbancario.clientes.modules.clientes.usecase.IClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final IClienteService clienteService;
    private final ClienteApiMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<ClienteResponse>> create(@Valid @RequestBody ClienteRequest request) {

        ClienteResponse response = mapper.toResponse(clienteService.create(mapper.toCommand(request)));

        URI location = URI.create("/api/clientes/" + response.clienteId());

        return ResponseEntity.created(location)
                .body(ApiResponse.success(ResponseMessage.CREATED, response));

    }

    @GetMapping
    public ApiResponse<List<ClienteResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<ClienteResponse> response = clienteService.findAll(page, size).stream()
                .map(mapper::toResponse)
                .toList();

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

    @GetMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> findById(@PathVariable String clienteId) {

        ClienteResponse response = mapper.toResponse(clienteService.findByClienteId(clienteId));

        return ApiResponse.success(ResponseMessage.FOUND, response);

    }

    @PutMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> update(@PathVariable String clienteId,
                                               @Valid @RequestBody ClienteRequest request) {

        ClienteResponse response = mapper.toResponse(clienteService.update(clienteId, mapper.toCommand(request)));

        return ApiResponse.success(ResponseMessage.UPDATED, response);

    }

    @PatchMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> patch(@PathVariable String clienteId,
                                              @Valid @RequestBody ClientePatchRequest request) {

        ClienteResponse response = mapper.toResponse(clienteService.patch(clienteId, mapper.toCommand(request)));

        return ApiResponse.success(ResponseMessage.UPDATED, response);

    }

    @DeleteMapping("/{clienteId}")
    public ApiResponse<ClienteResponse> delete(@PathVariable String clienteId) {

        ClienteResponse response = mapper.toResponse(clienteService.delete(clienteId));

        return ApiResponse.success(ResponseMessage.DELETED, response);

    }

}
