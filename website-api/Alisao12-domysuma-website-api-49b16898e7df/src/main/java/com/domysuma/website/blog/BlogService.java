package com.domysuma.website.blog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService {

    @Autowired
    private BlogRepository blogRepository;

    public List<Blog> getAllBlogs() {
        return blogRepository.findByPublishedTrueOrderByDateDesc();
    }

    public Blog getBlogById(Long id) {
        return blogRepository.findById(id).orElse(null);
    }

    public Blog getBlogBySlug(String slug) {
        return blogRepository.findBySlug(slug);
    }

    public Blog createBlog(Blog blog) {
        blog.setPublished(true);
        return blogRepository.save(blog);
    }

    public Blog updateBlog(Long id, Blog blogDetails) {
        Blog blog = blogRepository.findById(id).orElse(null);
        if (blog != null) {
            blog.setTitle(blogDetails.getTitle());
            blog.setAuthor(blogDetails.getAuthor());
            blog.setCategory(blogDetails.getCategory());
            blog.setDate(blogDetails.getDate());
            blog.setImage(blogDetails.getImage());
            blog.setExcerpt(blogDetails.getExcerpt());
            blog.setContent(blogDetails.getContent());
            blog.setSlug(blogDetails.getSlug());
            blog.setLink(blogDetails.getLink());
            blog.setPublished(blogDetails.getPublished());
            blog.setFeatured(blogDetails.getFeatured());
            return blogRepository.save(blog);
        }
        return null;
    }

    public void deleteBlog(Long id) {
        blogRepository.deleteById(id);
    }

    public List<Blog> getBlogsByCategory(String category) {
        return blogRepository.findByCategoryOrderByDateDesc(category);
    }
}
