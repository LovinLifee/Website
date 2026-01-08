package net.avuna.blog;

import net.avuna.test.Person;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogRepository extends JpaRepository<@NotNull BlogPost, @NotNull Integer> {

    Optional<BlogPost> getById(int id);
    List<BlogPost> getByTag(String tag);
}
