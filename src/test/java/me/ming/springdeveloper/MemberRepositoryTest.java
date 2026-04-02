package me.ming.springdeveloper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest // @Transactional
public class MemberRepositoryTest {
    @Autowired
    MemberRepository memberRepository;

    @Sql("/insert-members.sql")
    @Test
    void getAllMembers() {
        // given(준비)

        // when(실행)
        List<Member> members = memberRepository.findAll(); // select * from member;

        // then(검증)
        assertThat(members.size()).isEqualTo(3);
    }
    @Sql("/insert-members.sql")
    @Test
    void getMemberById() {
        // given

        // when
        Member member = memberRepository.findById(2L).get();

        // then
        assertThat(member.getName()).isEqualTo("B");
    }
    @Sql("/insert-members.sql")
    @Test
    void getMemberByName() {
        // given

        // when
        // 이름이 'C'인  member 검색 : select * from member where name=:name;
        Member member = memberRepository.findByName("C").get();

        // then
        assertThat(member.getName()).isEqualTo("C");
    }

    @DisplayName("레코드 삽입 테스트")
    @Test
    void saveMember() {
        // given
        Member m = new Member(null, "minseo");

        //when : 레코드 삽입 테스트
        Member saved = memberRepository.save(m);
        // 1. Member 객체 m에 primary key인 id가 없으면 : insert into member(name) values("minseo")
        // 2. Member 객체 m에 primary key가 이미 설정되어 있으면
        // update Member set name = "minseo" where id = 1;
        // save 메서드가 성공하면 삽입된 또는 update된 레코드를 member 객체로 반환
        // 3. return new Member(부여된 id, "minseo");

        // then
        // optional<Member>
        assertThat(saved.getId()).isNotNull();
        // MemberRepository의 findById() 메서드는
        // 1. select * from member where id = :id
        // 2. return new optional<Member>(1L, "minseo");
        Long id = saved.getId();
        Optional<Member> result = memberRepository.findById(id);
        // select * from member where id = :id
        Member member = result.get();
        String name = member.getName();
        assertThat(name).isEqualTo("minseo");
//        assertThat(memberRepository.findById(saved.getId()).get().getName()).isEqualTo("minseo");
    }

    @DisplayName("2개의 레코드를 한 번에 삽입하는 테스트")
    @Test
    void saveMembers() {
        // given
        List<Member> members = List.of(new Member("HongGilDong"),
                new Member("Park MunSu"));

        // when
        memberRepository.saveAll(members);

        // then
        assertThat(memberRepository.findAll().size()).isEqualTo(2);
    }

    @Sql("/insert-members.sql")
    @DisplayName("레코드 삭제 테스트")
    @Test
    void deleteAll() {
        // given

        // when
        memberRepository.deleteAll();

        // then
        assertThat(memberRepository.findAll().size()).isZero();
    }

    @Sql("/insert-members.sql")
    @DisplayName("Update Test")
    @Test
    void update() {
        // given
        Member member = memberRepository.findById(2L).get();

        // when
        member.changeName("minseo");
        // memberRepository.save(member);

        // then
        assertThat(memberRepository.findById(2L).get().getName()).isEqualTo("minseo");
    }
}