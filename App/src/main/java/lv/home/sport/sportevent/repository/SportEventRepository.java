package lv.home.sport.sportevent.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import lv.home.sport.sportevent.model.entity.SportEvent;

public interface SportEventRepository extends JpaRepository<SportEvent, Long>, JpaSpecificationExecutor<SportEvent> {

    public Optional<SportEvent> findById(Long id);

    public List<SportEvent> findAll();
}
