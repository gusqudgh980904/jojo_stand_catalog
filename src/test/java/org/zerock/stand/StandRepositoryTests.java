package org.zerock.stand;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.datasource.url=jdbc:h2:mem:stand_repository_test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class StandRepositoryTests {
    @Autowired
    private StandRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createsReadsUpdatesAndDeletesStand() {
        Stand saved = repository.saveAndFlush(new Stand("Test Stand", "Test User", 3, "Original ability"));
        Long id = saved.getId();
        assertThat(id).isNotNull();
        entityManager.clear();

        Stand loaded = repository.findById(id).orElseThrow();
        assertThat(loaded.getName()).isEqualTo("Test Stand");
        loaded.revise("Updated Stand", "Test User", 3, "Updated ability");
        entityManager.flush();
        entityManager.clear();
        assertThat(repository.findById(id).orElseThrow().getAbility()).isEqualTo("Updated ability");

        repository.deleteById(id);
        repository.flush();
        entityManager.clear();
        assertThat(repository.findById(id)).isEmpty();
    }

    @Test
    void listsStandsByStoryPartThenByName() {
        repository.save(new Stand("Alpha", "User C", 4, "Ability C"));
        repository.save(new Stand("Beta", "User B", 3, "Ability B"));
        repository.saveAndFlush(new Stand("Alpha", "User A", 3, "Ability A"));
        entityManager.clear();

        assertThat(repository.findAllByOrderByStoryPartAscNameAscIdAsc())
                .extracting(Stand::getUserName)
                .containsExactly("User A", "User B", "User C");
    }
}
