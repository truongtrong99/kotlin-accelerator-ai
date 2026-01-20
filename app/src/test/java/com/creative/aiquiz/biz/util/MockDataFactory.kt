package com.creative.aiquiz.biz.util

import com.creative.aiquiz.biz.manage.local.UserProfileLocal
import com.creative.aiquiz.biz.manage.local.UserSettingLocal
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionExplanation
import com.creative.aiquiz.biz.repo.question.QuizData
import com.creative.aiquiz.biz.service.auth.AuthState
import com.creative.aiquiz.biz.service.auth.AuthUser

/**
 * Factory object for creating mock test data.
 * Provides consistent, reusable test fixtures across all test files.
 *
 * Created by dan on 14/01/26
 * Copyright © 2026 Dan Tech. All rights reserved.
 */
object MockDataFactory {

    // ========== User Profile ==========

    fun createUserProfileLocal(
        name: String = "TestUser",
        level: Long = 1L,
        currentExp: Long = 0L,
        totalGamesPlayed: Long = 0L,
        totalQuestionCount: Long = 0L,
        totalMoneyWon: Long = 0L,
        avatarUrl: String = ""
    ) = UserProfileLocal(
        name = name,
        level = level,
        currentExp = currentExp,
        totalGamesPlayed = totalGamesPlayed,
        totalQuestionCount = totalQuestionCount,
        totalMoneyWon = totalMoneyWon,
        avatarUrl = avatarUrl
    )

    // ========== User Settings ==========

    fun createUserSettingLocal(
        soundEnabled: Boolean = true,
        musicEnabled: Boolean = true,
        notificationEnabled: Boolean = true
    ) = UserSettingLocal(
        soundEnabled = soundEnabled,
        musicEnabled = musicEnabled,
        notificationEnabled = notificationEnabled
    )

    // ========== Auth ==========

    fun createAuthUser(
        uid: String = "user_123",
        email: String = "test@example.com",
        displayName: String = "Test User",
        photoUrl: String = "https://example.com/avatar.jpg"
    ) = AuthUser(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl
    )

    fun createAuthenticatedState(user: AuthUser = createAuthUser()) =
        AuthState.Authenticated(user)

    val guestState: AuthState = AuthState.Guest

    // ========== Questions ==========

    fun createQuestionExplanation(
        explainForTrueAnswer: String = "This is the correct answer.",
        explainForWrongAnswers: Map<String, String> = mapOf(
            "B" to "Wrong answer B explanation",
            "C" to "Wrong answer C explanation",
            "D" to "Wrong answer D explanation"
        ),
        aiHintMessage: String = "Think about the answer."
    ) = QuestionExplanation(
        explainForTrueAnswer = explainForTrueAnswer,
        explainForWrongAnswers = explainForWrongAnswers,
        aiHintMessage = aiHintMessage
    )

    fun createQuizData(
        id: Int = 1,
        question: String = "Test question?",
        options: List<String> = listOf("A", "B", "C", "D"),
        correctOption: String = "A",
        category: String = "Test",
        explanation: QuestionExplanation = createQuestionExplanation(),
        language: String = "en",
        difficulty: QuestionDifficulty = QuestionDifficulty.EASY
    ) = QuizData(
        id = id,
        question = question,
        options = options,
        correctOption = correctOption,
        category = category,
        explanation = explanation,
        language = language,
        difficulty = difficulty
    )

    /**
     * Creates a list of questions with sequential IDs and specified difficulty.
     */
    fun createQuestionList(
        count: Int = 5,
        difficulty: QuestionDifficulty = QuestionDifficulty.EASY,
        startId: Int = 1
    ): List<QuizData> = (0 until count).map { index ->
        createQuizData(
            id = startId + index,
            question = "Question ${startId + index}?",
            difficulty = difficulty
        )
    }

    // ========== Default Test Data ==========

    val defaultUserProfile = createUserProfileLocal()
    val defaultUserSetting = createUserSettingLocal()
    val defaultAuthUser = createAuthUser()
    val defaultQuestion = createQuizData()
}
