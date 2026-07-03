package com.example.quiz_service.DAO;

import java.util.List;

public interface QuizRepository {
    List<Object> findById(Integer id);
}
