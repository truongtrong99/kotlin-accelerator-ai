package com.creative.kta.data.repo.question

import com.creative.kta.domain.config.QuizGameConfig
import com.creative.kta.domain.model.question.QuestionDifficulty
import com.creative.kta.domain.model.question.QuizData
import com.creative.kta.domain.repository.question.QuestionRepository

class MockQuestionRepository : QuestionRepository {

    internal fun getQuestionsByDifficulty(
        difficulty: QuestionDifficulty,
        count: Int,
    ): List<QuizData> {
        return SampleQuestions
            .filter { it.difficulty == difficulty }
            .shuffled()
            .take(count)
    }

    override suspend fun newGameQuestions(): List<QuizData> {
        val questions = mutableListOf<QuizData>()
        QuizGameConfig.QUESTION_DIFFICULTIES.forEach { (difficulty, count) ->
            questions.addAll(getQuestionsByDifficulty(difficulty, count))
        }
        return questions
    }
}
