package lucca_dev.rest_api.repository;

import lucca_dev.rest_api.model.CategoriaTarifaria;
import lucca_dev.rest_api.model.enums.CategoriaConsumidor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaTarifariaRepository extends JpaRepository<CategoriaTarifaria, Long> {

    Optional<CategoriaTarifaria> findByTabelaTarifariaIdAndCategoria(Long tabelaTarifariaId, CategoriaConsumidor categoria);
}
