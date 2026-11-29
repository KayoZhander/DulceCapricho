package com.dulcecapricho.pedidos.repository;

import com.dulcecapricho.pedidos.model.EstadoPedido;
import com.dulcecapricho.pedidos.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Override
    @EntityGraph(attributePaths = "detalles")
    List<Pedido> findAll();

    @Override
    @EntityGraph(attributePaths = "detalles")
    Optional<Pedido> findById(Long id);

    @EntityGraph(attributePaths = "detalles")
    List<Pedido> findByUsuarioIdOrderByFechaPedidoDesc(Long usuarioId);

    @EntityGraph(attributePaths = "detalles")
    List<Pedido> findByEstadoOrderByFechaPedidoDesc(EstadoPedido estado);
}