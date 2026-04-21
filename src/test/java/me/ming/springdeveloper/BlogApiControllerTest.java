package me.ming.springdeveloper;

import com.fasterxml.jackson.databind.ObjectMapper;
import me.ming.springdeveloper.dao.Article;
import me.ming.springdeveloper.dto.AddArticleRequest;
import me.ming.springdeveloper.dto.UpdateArticleRequest;
import me.ming.springdeveloper.repository.BlogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
public class BlogApiControllerTest {
    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper; // 객체를 -> json 문자열로 변환

    @Autowired
    protected BlogRepository blogRepository;

    @BeforeEach
    public void deleteAll() {
        blogRepository.deleteAll();
    }

    @DisplayName("addArticle: 블로그 글 추가에 성공한다.")
    @Test
    public void addArticle() throws Exception {
        // given
        final String url ="/api/articles";
        final String title = "테스트";
        final String content = "블로그 글 첫 번째 입니다.";
        final AddArticleRequest article = new AddArticleRequest(title, content);
        final String requestBody = objectMapper.writeValueAsString(article);

        // when
        ResultActions result = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON_VALUE).content(requestBody)); // Http Request 보내는 것을 흉내낸다.

        // then
        result.andExpect(status().isCreated());
        List<Article> articles = blogRepository.findAll();
        assertThat(articles.size()).isEqualTo(1);
        assertThat(articles.get(0).getTitle()).isEqualTo(title);
        assertThat(articles.get(0).getContent()).isEqualTo(content);
    }

    @DisplayName("findAllArticles: 블로글 글 목록 조회에 성공한다.")
    @Test
    public void findAllArticles() throws Exception {
        // given : 데이터를 하나 삽입
//        blogRepository.save(new Article("title", "content"));
        final String url = "/api/articles";
        blogRepository.save(Article.builder().title("title").content("content").build());

        // when : get방식으로 /api/articles
        final ResultActions resultActions = mockMvc.perform(get(url).accept(MediaType.APPLICATION_JSON));

        // then : status ok이고 읽어온 데이터의 내용이 내가 삽입한 내용과 동일함.
        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("content"))
                .andExpect(jsonPath("$[0].title").value("title"));
        // -> jsonPath("$.title"), jsonPath("$.content");
        /*
        {
            "title":"안녕하세요",
            "content":"반갑습니다."
        }
        */
    }

    @DisplayName("findArticle: 블로그 글 조회에 성공한다.")
    @Test
    public void findArticle() throws Exception {
        // given (데이터 준비: 블로그글 하나 생성)
        final String url = "/api/articles/{id}";
        final String title = "블로그 제목";
        final String content = "블로그 내용";

        Article savedarticle = blogRepository.save(Article.builder().title(title).content(content).build());

        // when (실행: 위에서 생성된 블로그글을 조회)
        final ResultActions resultActions = mockMvc.perform(
                get(url, savedarticle.getId())
        );

        // then (검증: status가 200이고 조회한 블로그글 제목과 내용이 위에서
        // 삽입한 그것과 동일한지 확인
        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.content").value(content)); // 반환된 JSON 객체의 content 값이 변수 content와 동일하고
        // 반환된 JSON 객체의 title 값이 변수 title과 동일한지 확인
    }

    @DisplayName("deleteArticle : 블로그 글 삭제에 성공한다")
    @Test
    public void deleteArticle() throws Exception {
        // given
        final String url = "/api/articles/{id}";
        final String title = "4월 16일";
        final String content = "백엔드 프로그래밍(II) 수업";
        Article article = blogRepository.save(Article.builder().title(title).content(content).build());

        // when
        mockMvc.perform(delete(url, article.getId())).andExpect(status().isOk());

        // then
        List<Article> articles = blogRepository.findAll();
        assertThat(articles).isEmpty();
    }

    @DisplayName("updateArticle : 블로그 글 수정에 성공한다.")
    @Test
    public  void updateArticle() throws Exception {
        // given: 레코드 생성, 변경내용 작성
        final String url = "/api/articles/{id}";
        final String title = "title";
        final String content = "content";
        Article savedArticle = blogRepository.save(Article.builder()
                .title(title).content(content).build());
        final String newTitle = "JUnit에서 제목 변경";
        final String newContent = "JUnit에서 내용 변경";
        UpdateArticleRequest request = new UpdateArticleRequest(newTitle, newContent);

        // when: /api/articles/생성된 레코드 id -> put 방식 요청
        ResultActions result = mockMvc.perform(put(url, savedArticle.getId())
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(request)));

        // then: staus code가 200 검증, repository에서 변경된 내용 검증
        result.andExpect(status().isOk());
        Article article = blogRepository.findById(savedArticle.getId()).get();
        assertThat(article.getTitle()).isEqualTo(newTitle);
        assertThat(article.getContent()).isEqualTo(newContent);
    }
}
