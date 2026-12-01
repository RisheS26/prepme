package com.example.data.curriculum

object CurriculumRepository {

    val subjects: List<Subject> = listOf(
        Subject(
            id = "subj_1",
            number = 1,
            title = "Thinking Like a Programmer",
            subtitle = "Logic before code — build confidence from zero",
            moduleIds = listOf("mod_1", "mod_2")
        ),
        Subject(
            id = "subj_2",
            number = 2,
            title = "Python Core & OOP",
            subtitle = "Functions, blueprints, and real-world systems",
            moduleIds = listOf("mod_3", "mod_4")
        ),
        Subject(
            id = "subj_3",
            number = 3,
            title = "Data Structures & Patterns",
            subtitle = "Pre-LeetCode bridge — HashMaps, Two Pointers & more",
            moduleIds = listOf("mod_5", "mod_6")
        )
    )

    val modules: List<LearningModule> = listOf(
        Module1Curriculum.module,
        Module2Curriculum.module,
        FutureModulesCurriculum.module3,
        FutureModulesCurriculum.module4,
        FutureModulesCurriculum.module5,
        FutureModulesCurriculum.module6
    )

    val allLessons: List<Lesson> = modules.flatMap { it.lessons }

    fun getModulesForSubject(subjectId: String): List<LearningModule> =
        modules.filter { it.subjectId == subjectId }

    fun getModule(moduleId: String): LearningModule? =
        modules.firstOrNull { it.id == moduleId }

    fun getLesson(lessonId: String): Lesson? =
        allLessons.firstOrNull { it.id == lessonId }

    fun getBossTest(moduleId: String): BossTest? =
        getModule(moduleId)?.bossTest

    fun getNextLesson(currentLessonId: String): Lesson? {
        val playable = allLessons.filter { it.isPlayable }
        val idx = playable.indexOfFirst { it.id == currentLessonId }
        return if (idx >= 0 && idx + 1 < playable.size) playable[idx + 1] else null
    }
}
