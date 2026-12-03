package ru.watercolor.academy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeProjectsTest {
    @Test
    fun courseContainsSixStructuredProjects() {
        assertEquals(6, PracticeProjects.all.size)
        PracticeProjects.all.forEach { project ->
            assertTrue(project.title.isNotBlank())
            assertTrue(project.focus.isNotBlank())
            assertTrue(project.objective.length >= 30)
            assertTrue(project.materials.length >= 20)
            assertTrue(project.stages.size >= 4)
            assertTrue(project.selfCheck.length >= 40)
        }
    }

    @Test
    fun projectsProgressFromFoundationsToIndependentPortfolio() {
        assertTrue(PracticeProjects.all.first().title.contains("Геометрические"))
        assertTrue(PracticeProjects.all.last().title.contains("портфолио", ignoreCase = true))
    }
}
