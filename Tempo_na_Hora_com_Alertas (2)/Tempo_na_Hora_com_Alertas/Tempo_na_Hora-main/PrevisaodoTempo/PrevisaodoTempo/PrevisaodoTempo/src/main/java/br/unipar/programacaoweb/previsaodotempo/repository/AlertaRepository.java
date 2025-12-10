package br.unipar.programacaoweb.previsaodotempo.repository;

import br.unipar.programacaoweb.previsaodotempo.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    
    List<Alerta> findByAtivoTrue();
    
    List<Alerta> findByCidadeAndAtivoTrue(String cidade);
}
