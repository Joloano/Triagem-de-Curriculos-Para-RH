package br.ufsm.triagem.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Formato fixo de paginação, para a API não depender do JSON interno do Spring Data. */
public record PaginaResponse<T>(List<T> itens, int pagina, int tamanho, long totalItens, int totalPaginas) {

    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
