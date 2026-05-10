package com.Cuz.controller;

import com.Cuz.pojo.Article;
import com.Cuz.pojo.PageBean;
import com.Cuz.pojo.Result;
import com.Cuz.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    @PostMapping
    public Result add(@RequestBody @Validated Article article) {
        articleService.add(article);
        return Result.success();
    }
    @GetMapping
    // 分页查询文章
    public Result<PageBean<Article>> list(
            Integer pageNum,
            Integer pageSize,
    //分类和状态是可选的
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String state
    ) {
        PageBean<Article> pb = articleService.list( pageNum, pageSize, categoryId, state);
        return Result.success(pb);
    }
    // 获取文章详细信息
    @GetMapping("/detail")
    public Result<Article> detail(Integer id) {
        Article article = articleService.findById(id);
        return Result.success(article);
    }
    // 更新文章
    @PutMapping
    public Result update(@RequestBody @Validated Article article) {
        articleService.update(article);
        return Result.success();
    }
    // 删除文章
    @DeleteMapping
    public Result delete(Integer id) {
        articleService.delete(id);
        return Result.success();
    }


}
