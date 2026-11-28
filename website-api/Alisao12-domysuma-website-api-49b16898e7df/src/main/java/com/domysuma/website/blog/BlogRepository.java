package com.domysuma.website.blog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
    List<Blog> findByPublishedTrueOrderByDateDesc();
    List<Blog> findByCategoryOrderByDateDesc(String category);
    Blog findBySlug(String slug);
}
