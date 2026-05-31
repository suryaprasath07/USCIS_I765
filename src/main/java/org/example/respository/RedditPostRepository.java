package org.example.respository;

import org.example.model.RedditPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface RedditPostRepository extends JpaRepository<RedditPost, Long> {
    boolean existsByUsernameAndPostDate(String username, LocalDate postDate);
}
