package com.example.backend.post;

import org.springframework.data.jpa.repository.JpaRepository;

// Post를 DB에 저장·조회하는 창구. <엔티티 타입, id 타입>
// 구현 코드가 없어도 Spring Data JPA가 save, findById, findAll, deleteById 등을 자동으로 만들어 준다.
public interface PostRepository extends JpaRepository<Post, Long> {
}
