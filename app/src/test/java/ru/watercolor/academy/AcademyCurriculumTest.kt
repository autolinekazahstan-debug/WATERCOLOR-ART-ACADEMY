package ru.watercolor.academy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademyCurriculumTest {
    @Test
    fun courseContainsTwelveWeeks() {
        assertEquals(24, AcademyCurriculum.lessons.size)
        assertEquals((1..12).toSet(), AcademyCurriculum.lessons.map { it.week }.toSet())
    }

    @Test
    fun everyWeekHasTwoStructuredLessons() {
        val lessonsByWeek = AcademyCurriculum.lessons.groupBy { it.week }
        assertEquals(12, lessonsByWeek.size)
        (1..12).forEach { week ->
            assertEquals("Неделя $week должна содержать два занятия", 2, lessonsByWeek[week]?.size)
        }
    }

    @Test
    fun everyLessonHasPracticalTaskAndSelfCheck() {
        assertTrue(AcademyCurriculum.lessons.isNotEmpty())
        AcademyCurriculum.lessons.forEach { lesson ->
            assertTrue("Пустое название", lesson.title.isNotBlank())
            assertTrue("Нет теории: ${lesson.title}", lesson.body.length >= 120)
            assertTrue("Нет практики: ${lesson.title}", lesson.task.length >= 40)
            assertTrue("Нет критериев: ${lesson.title}", lesson.selfCheck.length >= 30)
            assertFalse("Нет длительности: ${lesson.title}", lesson.duration.isBlank())
        }
    }

    @Test
    fun lessonOrderFollowsTheTwelveWeekSequence() {
        assertEquals(
            AcademyCurriculum.lessons.sortedBy { it.week }.map { it.title },
            AcademyCurriculum.lessons.map { it.title }
        )
    }
}
