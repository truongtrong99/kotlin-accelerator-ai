package com.creative.aiquiz.data.repo.question

import com.creative.aiquiz.data.QuizGameConfig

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
