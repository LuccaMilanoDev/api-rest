package lucca_dev.rest_api.repository;

import lucca_dev.rest_api.model.FaixaConsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FaixaConsumoRepository extends JpaRepository<FaixaConsumo, Long> {
}
