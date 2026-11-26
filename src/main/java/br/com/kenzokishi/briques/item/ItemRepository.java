package br.com.kenzokishi.briques.item;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findByStatusOrderByDataEntradaAsc(StatusItem status);

    List<Item> findByStatusAndCategoriaIgnoreCaseOrderByDataEntradaAsc(StatusItem status, String categoria);

    List<Item> findByVendaOrigemId(Long vendaId);

    List<Item> findByStatusAndDataEntradaBeforeOrderByDataEntradaAsc(StatusItem status, LocalDate data);
}
