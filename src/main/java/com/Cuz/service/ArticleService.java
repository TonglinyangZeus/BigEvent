package com.Cuz.service;

import com.Cuz.pojo.Article;
import com.Cuz.pojo.PageBean;
import org.springframework.stereotype.Service;

@Service
public interface ArticleService {
    void add(Article article);

    PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state);

    Article findById(Integer id);

    void update(Article article);

    void delete(Integer id);
}
