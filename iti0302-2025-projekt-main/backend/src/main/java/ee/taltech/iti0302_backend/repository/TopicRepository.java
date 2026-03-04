package ee.taltech.iti0302_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ee.taltech.iti0302_backend.model.Topic;

import java.util.List;
import java.util.UUID;

public interface TopicRepository extends JpaRepository<Topic, UUID>, JpaSpecificationExecutor<Topic> {

    @Query("""
                SELECT DISTINCT t FROM Topic t
                LEFT JOIN FETCH t.bets b
                LEFT JOIN FETCH b.user
                WHERE t.id IN :ids
            """)
    List<Topic> findAllByIdInWithBetsAndUsers(@Param("ids") List<UUID> ids);

}
