package me.ming.springdeveloper.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.ming.springdeveloper.dao.Article;

@Getter
@NoArgsConstructor //이거 되려면
@AllArgsConstructor //이거 해야댐
public class AddArticleRequest {
    private String title;
    private String content;
    public Article toEntity(){
        //return new Article(title, content);
        return Article.builder().title(title).content(content).build();
    }
//  new AddArticleRequest("제목", "내용"); 생성자 없어서 이렇게 못 만든다
//  new AddArticleRequest();
}
