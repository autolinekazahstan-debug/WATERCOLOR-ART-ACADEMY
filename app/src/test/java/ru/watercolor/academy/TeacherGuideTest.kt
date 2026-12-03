package ru.watercolor.academy

import org.junit.Assert.assertTrue
import org.junit.Test

class TeacherGuideTest {
    @Test
    fun everyOfflineTopicHasExplanationPracticeAndReflection() {
        assertTrue(TeacherGuide.topics.size >= 6)
        TeacherGuide.topics.forEach { topic ->
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.explanation.length >= 80)
            assertTrue(topic.practice.size >= 3)
            assertTrue(topic.commonMistakes.length >= 40)
            assertTrue(topic.reviewQuestions.size >= 2)
        }
    }
}
