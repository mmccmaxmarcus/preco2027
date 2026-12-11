package br.com.reformapreco.api;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByAsaasCheckoutId(String asaasCheckoutId);

    Optional<Pedido> findByDownloadToken(String downloadToken);
}
