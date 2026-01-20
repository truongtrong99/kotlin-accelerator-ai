package com.creative.aiquiz.biz.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.creative.aiquiz.LauncherActivity
import com.creative.aiquiz.R
import com.creative.aiquiz.biz.repo.question.QuestionDifficulty
import com.creative.aiquiz.biz.repo.question.QuestionRepository
import com.creative.aiquiz.biz.repo.question.QuizData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * WorkManager worker that displays daily quiz notifications with question content.
 * Clicking the notification opens LauncherActivity.
 *
 * @see DailyNotificationScheduler
 */
class DailyQuizWorker(
    private val questionRepository: QuestionRepository,
    private val context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "DailyQuizWorker"
        const val NOTIFICATION_ID = 8888
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.Main) {
        Timber.tag(TAG).d("doWork() called")
        try {
            if (!hasNotificationPermission(context)) {
                Timber.tag(TAG).w("Notification permission not granted, skipping")
                return@withContext Result.success()
            }

            val difficulties = listOf(
                QuestionDifficulty.EASY,
                QuestionDifficulty.MEDIUM,
                QuestionDifficulty.HARD
            )
            val randomDifficulty = difficulties.random()
            Timber.tag(TAG).d("Selected difficulty: $randomDifficulty")

            val questions = questionRepository.getQuestionsByDifficulty(
                difficulty = randomDifficulty,
                count = 1
            )

            if (questions.isEmpty()) {
                Timber.tag(TAG).w("No questions available for difficulty: $randomDifficulty")
                return@withContext Result.retry()
            }

            val question = questions.first()
            Timber.tag(TAG).d("Fetched question id=${question.id}")

            showNotification(question)

            Timber.tag(TAG).d("doWork() completed - notification sent for question id=${question.id}")
            Result.success()
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "doWork() failed with exception")
            Result.retry()
        }
    }

    private fun showNotification(question: QuizData) {
        Timber.tag(TAG).d("showNotification() called - questionId=${question.id}")

        val launchIntent = Intent(context, LauncherActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Format options as A) B) C) D)
        val optionsText = question.options.mapIndexed { index, option ->
            "${('A' + index)}) $option"
        }.joinToString("\n")

        val notification = NotificationCompat.Builder(
            context,
            NotificationChannelManager.DAILY_QUIZ_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(question.question)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("${question.question}\n\n$optionsText"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            Timber.tag(TAG).d("showNotification() completed - posted notificationId=$NOTIFICATION_ID")
        } catch (e: SecurityException) {
            Timber.tag(TAG).e(e, "SecurityException posting notification - permission missing")
        }
    }
}
