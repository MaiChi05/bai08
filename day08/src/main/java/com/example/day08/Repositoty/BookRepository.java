package com.example.day08.Repositoty;

import com.example.day08.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BookRepository extends JpaRepository <Book, Long> {

}