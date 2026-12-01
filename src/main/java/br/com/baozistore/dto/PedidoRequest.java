package br.com.baozistore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Corpo JSON recebido para criar/atualizar um pedido. */
public record PedidoRequest(
        @NotNull Long clienteId,
        @NotNull Long produtoId,
        @NotNull @Positive Integer quantidade) {
}
