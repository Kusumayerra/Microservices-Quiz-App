package com.example.quiz_service.Service;

import com.example.quiz_service.DAO.QuizDao;
import com.example.quiz_service.feign.QuizInterface;
import com.example.quiz_service.model.QuestionWrapper;
import com.example.quiz_service.model.Quiz;
import com.example.quiz_service.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    @Autowired
    private QuizDao quizDao;

    @Autowired
    private QuizInterface quizInterface;

    // Create Quiz
    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

        ResponseEntity<List<Integer>> response =
                quizInterface.getQuestionsForQuiz(category, numQ);

        List<Integer> questionIds = response.getBody();

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questionIds);

        quizDao.save(quiz);

        return new ResponseEntity<>("Quiz Created Successfully", HttpStatus.CREATED);
    }

    // Get Quiz Questions
    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {

        Quiz quiz = quizDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id : " + id));

        List<Integer> questionIds = quiz.getQuestionIds();

        ResponseEntity<List<QuestionWrapper>> response =
                quizInterface.getQuestionsFromId(questionIds);

        return new ResponseEntity<>(response.getBody(), HttpStatus.OK);
    }

    // Calculate Score
    public ResponseEntity<Integer> calculateResult(Integer id, List<Response> responses) {

        quizDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found with id : " + id));

        ResponseEntity<Integer> score =
                quizInterface.getScore(responses);

        return new ResponseEntity<>(score.getBody(), HttpStatus.OK);
    }
}