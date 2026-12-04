package org.zerock.stand;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StandRepository extends JpaRepository<Stand, Long> {
    List<Stand> findAllByOrderByStoryPartAscNameAscIdAsc();
}
