package com.creative.aiquiz.data.repo.question

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

// Sample questions for testing
private val sampleQuestions = listOf(
    // Easy questions (1-5)
    QuizData(
        id = 1,
        question = "What is the capital of Vietnam?",
        options = listOf("Hanoi", "Ho Chi Minh City", "Da Nang", "Hai Phong"),
        correctOption = "Hanoi",
        category = "Geography",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Hanoi is the capital city of Vietnam, located in the northern part of the country. It has been the capital since 1976.",
            explainForWrongAnswers = mapOf(
                "Ho Chi Minh City" to "Ho Chi Minh City is the largest city in Vietnam but not the capital.",
                "Da Nang" to "Da Nang is a major port city in central Vietnam, but not the capital.",
                "Hai Phong" to "Hai Phong is an important port city in northern Vietnam, but not the capital."
            ),
            aiHintMessage = "Think about the political center of Vietnam, located in the north."
        ),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    ),
    QuizData(
        id = 2,
        question = "How many continents are there on Earth?",
        options = listOf("5", "6", "7", "8"),
        correctOption = "7",
        category = "Geography",
        language = "en",
        difficulty = QuestionDifficulty.EASY,
        explanation = QuestionExplanation(
            explainForTrueAnswer = "There are 7 continents: Africa, Antarctica, Asia, Europe, North America, Australia (Oceania), and South America.",
            explainForWrongAnswers = mapOf(
                "5" to "This is incorrect. Some models combine continents, but the standard count is 7.",
                "6" to "This might combine Europe and Asia into Eurasia, but the standard count is 7.",
                "8" to "There are only 7 recognized continents on Earth."
            ),
            aiHintMessage = "Count the major landmasses: Africa, Antarctica, Asia, Europe, North America, South America, and one more..."
        )
    ),
    QuizData(
        id = 3,
        question = "What is 2 + 2?",
        options = listOf("3", "4", "5", "6"),
        correctOption = "4",
        category = "Mathematics",
        language = "en",
        difficulty = QuestionDifficulty.EASY,
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Basic addition: 2 + 2 equals 4. This is one of the fundamental arithmetic operations.",
            explainForWrongAnswers = mapOf(
                "3" to "This would be the result of 1 + 2, not 2 + 2.",
                "5" to "This would be the result of 2 + 3, not 2 + 2.",
                "6" to "This would be the result of 2 × 3 or 3 + 3, not 2 + 2."
            ),
            aiHintMessage = "This is basic addition. What do you get when you combine two groups of two?"
        )
    ),
    QuizData(
        id = 4,
        question = "What color is the sky on a clear day?",
        options = listOf("Red", "Blue", "Green", "Yellow"),
        correctOption = "Blue",
        category = "Science",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "The sky appears blue due to Rayleigh scattering of sunlight in Earth's atmosphere. Shorter blue wavelengths scatter more than other colors.",
            explainForWrongAnswers = mapOf(
                "Red" to "The sky can appear red during sunrise or sunset, but not on a clear day.",
                "Green" to "The sky is not typically green. This color might appear during certain weather phenomena.",
                "Yellow" to "The sun appears yellow, but the sky itself is blue on a clear day."
            ),
            aiHintMessage = "Think about what you see when you look up on a sunny day."
        ),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    ),
    QuizData(
        id = 5,
        question = "How many days are there in a week?",
        options = listOf("5", "6", "7", "8"),
        correctOption = "7",
        category = "General Knowledge",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "A week consists of 7 days: Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, and Sunday.",
            explainForWrongAnswers = mapOf(
                "5" to "This is the number of weekdays (work days), but a full week has 7 days.",
                "6" to "This is incorrect. A week has 7 days total.",
                "8" to "This is one day too many. A week has exactly 7 days."
            ),
            aiHintMessage = "Count from Monday to Sunday. How many days is that?"
        ),
        language = "en",
        difficulty = QuestionDifficulty.EASY
    ),

    QuizData(
        id = 6,
        question = "Who wrote 'Romeo and Juliet'?",
        options = listOf("Charles Dickens", "William Shakespeare", "Mark Twain", "Jane Austen"),
        correctOption = "William Shakespeare",
        category = "Literature",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "William Shakespeare wrote Romeo and Juliet around 1594-1596. It's one of his most famous tragedies.",
            explainForWrongAnswers = mapOf(
                "Charles Dickens" to "Charles Dickens was a Victorian novelist who wrote works like 'A Tale of Two Cities' and 'Great Expectations'.",
                "Mark Twain" to "Mark Twain was an American writer known for 'The Adventures of Tom Sawyer' and 'Adventures of Huckleberry Finn'.",
                "Jane Austen" to "Jane Austen was an English novelist known for 'Pride and Prejudice' and 'Sense and Sensibility'."
            ),
            aiHintMessage = "This famous playwright lived in Elizabethan England and wrote many tragedies."
        ),
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    ),
    QuizData(
        id = 7,
        question = "What is the chemical symbol for gold?",
        options = listOf("Go", "Gd", "Au", "Ag"),
        correctOption = "Au",
        category = "Chemistry",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Au comes from the Latin word 'aurum' meaning gold. Gold is element 79 on the periodic table.",
            explainForWrongAnswers = mapOf(
                "Go" to "There is no element with the symbol Go in the periodic table.",
                "Gd" to "Gd is the symbol for Gadolinium, a rare earth element.",
                "Ag" to "Ag is the symbol for silver, from the Latin word 'argentum'."
            ),
            aiHintMessage = "Think about the Latin origin of this precious metal's name."
        ),
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    ),
    QuizData(
        id = 8,
        question = "In which year did World War II end?",
        options = listOf("1943", "1944", "1945", "1946"),
        correctOption = "1945",
        category = "History",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "World War II ended in 1945. Germany surrendered in May, and Japan surrendered in September after the atomic bombings.",
            explainForWrongAnswers = mapOf(
                "1943" to "The war was still ongoing in 1943 with major battles in Europe and the Pacific.",
                "1944" to "1944 saw the D-Day invasion, but the war continued into 1945.",
                "1946" to "The war had already ended by 1946. Post-war reconstruction had begun."
            ),
            aiHintMessage = "Think about when the atomic bombs were dropped on Japan."
        ),
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    ),
    QuizData(
        id = 9,
        question = "What is the largest planet in our solar system?",
        options = listOf("Earth", "Saturn", "Jupiter", "Neptune"),
        correctOption = "Jupiter",
        category = "Astronomy",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Jupiter is the largest planet in our solar system with a mass about 318 times that of Earth and a diameter of about 143,000 km.",
            explainForWrongAnswers = mapOf(
                "Earth" to "Earth is relatively small compared to the gas giants. It's the fifth largest planet.",
                "Saturn" to "Saturn is the second largest planet, famous for its rings, but smaller than Jupiter.",
                "Neptune" to "Neptune is the fourth largest planet and the farthest from the Sun."
            ),
            aiHintMessage = "This gas giant is known for its Great Red Spot storm and has the most moons."
        ),
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    ),
    QuizData(
        id = 10,
        question = "Who painted the Mona Lisa?",
        options = listOf("Vincent van Gogh", "Pablo Picasso", "Leonardo da Vinci", "Michelangelo"),
        correctOption = "Leonardo da Vinci",
        category = "Art",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Leonardo da Vinci painted the Mona Lisa between 1503 and 1519. It's now housed in the Louvre Museum in Paris.",
            explainForWrongAnswers = mapOf(
                "Vincent van Gogh" to "Van Gogh was a Dutch post-impressionist painter known for 'Starry Night' and 'Sunflowers'.",
                "Pablo Picasso" to "Picasso was a Spanish painter and sculptor, co-founder of Cubism, who lived much later than the Mona Lisa.",
                "Michelangelo" to "Michelangelo was a contemporary of da Vinci but is more famous for the Sistine Chapel ceiling."
            ),
            aiHintMessage = "This Renaissance polymath was also an inventor and scientist."
        ),
        language = "en",
        difficulty = QuestionDifficulty.MEDIUM
    ),

    QuizData(
        id = 11,
        question = "What is the speed of light in vacuum?",
        options = listOf("299,792 km/s", "150,000 km/s", "1,000,000 km/s", "99,792 km/s"),
        correctOption = "299,792 km/s",
        category = "Physics",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "The speed of light in vacuum is approximately 299,792,458 meters per second (or 299,792 km/s). It's a fundamental constant of nature.",
            explainForWrongAnswers = mapOf(
                "150,000 km/s" to "This is exactly half the speed of light, but the actual value is about 300,000 km/s.",
                "1,000,000 km/s" to "This is more than three times faster than the actual speed of light.",
                "99,792 km/s" to "This is only about one-third of the actual speed of light."
            ),
            aiHintMessage = "It's approximately 300,000 km/s, a fundamental constant denoted by 'c'."
        ),
        language = "en",
        difficulty = QuestionDifficulty.HARD
    ),
    QuizData(
        id = 12,
        question = "Who developed the theory of relativity?",
        options = listOf("Isaac Newton", "Albert Einstein", "Niels Bohr", "Stephen Hawking"),
        correctOption = "Albert Einstein",
        category = "Physics",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Albert Einstein developed both the special theory of relativity (1905) and general theory of relativity (1915), revolutionizing our understanding of space, time, and gravity.",
            explainForWrongAnswers = mapOf(
                "Isaac Newton" to "Newton developed classical mechanics and the law of universal gravitation, which Einstein's theory later expanded upon.",
                "Niels Bohr" to "Niels Bohr made major contributions to quantum mechanics, not relativity theory.",
                "Stephen Hawking" to "Stephen Hawking worked on black holes and cosmology, building on Einstein's work but didn't develop relativity."
            ),
            aiHintMessage = "This German-born physicist's equation E=mc² is one of the most famous in science."
        ),
        language = "en",
        difficulty = QuestionDifficulty.HARD
    ),
    QuizData(
        id = 13,
        question = "What is the capital of Kazakhstan?",
        options = listOf("Almaty", "Astana", "Nur-Sultan", "Shymkent"),
        correctOption = "Astana",
        category = "Geography",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "The capital is currently named Astana (as of 2022). It was previously called Nur-Sultan (2019-2022) and Astana before that (1997-2019).",
            explainForWrongAnswers = mapOf(
                "Almaty" to "Almaty was the capital until 1997 and remains Kazakhstan's largest city and cultural hub.",
                "Nur-Sultan" to "This was the name from 2019-2022, but the city was renamed back to Astana in 2022.",
                "Shymkent" to "Shymkent is the third-largest city in Kazakhstan but has never been the capital."
            ),
            aiHintMessage = "This city's name has changed multiple times in recent decades. Check the current name as of 2022."
        ),
        language = "en",
        difficulty = QuestionDifficulty.HARD
    ),
    QuizData(
        id = 14,
        question = "In which year was the first iPhone released?",
        options = listOf("2005", "2006", "2007", "2008"),
        correctOption = "2007",
        category = "Technology",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "Apple released the first iPhone on June 29, 2007. Steve Jobs unveiled it at Macworld in January 2007, revolutionizing the smartphone industry.",
            explainForWrongAnswers = mapOf(
                "2005" to "In 2005, the iPod was popular, but the iPhone hadn't been developed yet.",
                "2006" to "Apple was still developing the iPhone in 2006. It wasn't announced until January 2007.",
                "2008" to "By 2008, the iPhone 3G (second generation) was released. The original came out in 2007."
            ),
            aiHintMessage = "Think about when touchscreen smartphones became mainstream. Steve Jobs called it 'revolutionary'."
        ),
        language = "en",
        difficulty = QuestionDifficulty.HARD
    ),
    QuizData(
        id = 15,
        question = "What is the smallest prime number?",
        options = listOf("0", "1", "2", "3"),
        correctOption = "2",
        category = "Mathematics",
        explanation = QuestionExplanation(
            explainForTrueAnswer = "2 is the smallest prime number and the only even prime number. A prime number has exactly two divisors: 1 and itself.",
            explainForWrongAnswers = mapOf(
                "0" to "0 is not a prime number. It has infinitely many divisors.",
                "1" to "1 is not considered prime because it has only one divisor (itself), not two.",
                "3" to "3 is a prime number, but not the smallest. 2 is smaller and is also prime."
            ),
            aiHintMessage = "Remember, prime numbers must have exactly two divisors. What's the smallest number that fits this rule?"
        ),
        language = "en",
        difficulty = QuestionDifficulty.HARD
    )
)

class MockQuestionRepository(
    private val dispatchers: QzDispatchers
) : QuestionRepository {

    override suspend fun getQuestionsByDifficulty(
        difficulty: QuestionDifficulty,
        count: Int,
        excludeIds: List<Int>,
        category: String?
    ): List<QuizData> = withContext(dispatchers.io) {
        val questionIds = when (difficulty) {
            QuestionDifficulty.EASY -> 1..5
            QuestionDifficulty.MEDIUM -> 6..10
            QuestionDifficulty.HARD -> 11..15
        }
        sampleQuestions
            .filter { it.id in questionIds && it.id !in excludeIds }
            .let { questions ->
                if (category != null) questions.filter { it.category == category }
                else questions
            }
            .shuffled()
            .take(count)
    }

    override suspend fun getQuestionsBySeed(
        seed: Int,
        questionsPerDifficulty: Map<QuestionDifficulty, Int>
    ): List<QuizData> = withContext(dispatchers.io) {
        val random = Random(seed)
        val questions = mutableListOf<QuizData>()
        questionsPerDifficulty.forEach { (difficulty, count) ->
            val pool = sampleQuestions.filter { it.difficulty == difficulty }
            questions.addAll(pool.shuffled(random).take(count))
        }
        questions.shuffled(random)
    }

    override suspend fun getAvailableCategories(): List<String> = withContext(dispatchers.io) {
        sampleQuestions.map { it.category }.distinct().sorted()
    }
}
