package br.com.kenzokishi.briques.venda;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    @EntityGraph(attributePaths = {"item", "pagamentos"})
    List<Venda> findByDataBetweenOrderByDataAscIdAsc(LocalDate inicio, LocalDate fim);

    @EntityGraph(attributePaths = {"item", "pagamentos"})
    List<Venda> findAllByOrderByDataDescIdDesc();
}
