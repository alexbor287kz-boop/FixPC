package com.example.fixpc.repository

import com.example.fixpc.model.Category
import com.example.fixpc.model.DiagnosisStep
import com.example.fixpc.model.Problem

class KnowledgeRepository {

    fun getCategories(): List<Category> {
        return listOf(
            Category("c1", "Интернет и сеть", "Проблемы с Wi-Fi, кабелем, доступом", "ic_network"),
            Category("c2", "Производительность", "Тормозит, зависает", "ic_performance"),
            Category("c3", "Запуск Windows", "Синий экран, не включается", "ic_startup"),
            Category("c4", "Звук", "Нет звука, треск", "ic_sound"),
            Category("c5", "Перегрев", "Шумит, выключается", "ic_temperature")
        )
    }

    fun getProblemsByCategory(categoryId: String): List<Problem> {
        return getAllProblems().filter { it.categoryId == categoryId }
    }

    fun getProblemById(id: String): Problem? {
        return getAllProblems().find { it.id == id }
    }

    private fun getAllProblems(): List<Problem> {
        return listOf(
            Problem(
                id = "p1",
                title = "Пропал интернет",
                categoryId = "c1",
                description = "Компьютер не открывает сайты, хотя подключен к сети.",
                causes = listOf("Отключен кабель", "Сбой роутера", "Проблемы у провайдера", "Сбились настройки DNS"),
                difficulty = "Легкая",
                diagnosisSteps = listOf(
                    DiagnosisStep(
                        id = "s1",
                        question = "Подключен ли сетевой кабель или Wi-Fi?",
                        yesNextStepId = "s2",
                        noNextStepId = "end_connect_network",
                        unknownNextStepId = "s2",
                        explanation = "Проверьте значок сети в правом нижнем углу экрана."
                    ),
                    DiagnosisStep(
                        id = "s2",
                        question = "Работает ли интернет на других устройствах (например, на телефоне через тот же Wi-Fi)?",
                        yesNextStepId = "s4",
                        noNextStepId = "s3",
                        unknownNextStepId = "s3",
                        explanation = "Это поможет понять, проблема в компьютере или в роутере/провайдере."
                    ),
                    DiagnosisStep(
                        id = "s3",
                        question = "Попробуйте перезагрузить роутер. Помогло?",
                        yesNextStepId = "end_resolved",
                        noNextStepId = "end_provider",
                        unknownNextStepId = "end_provider",
                        explanation = "Отключите роутер из розетки на 10 секунд и включите снова."
                    ),
                    DiagnosisStep(
                        id = "s4",
                        question = "Попробуйте перезагрузить компьютер. Помогло?",
                        yesNextStepId = "end_resolved",
                        noNextStepId = "end_dns",
                        unknownNextStepId = "end_dns",
                        explanation = "Часто простой сбой исправляется перезагрузкой ОС."
                    )
                ),
                solutions = listOf(
                    "Убедитесь, что сетевой кабель плотно вставлен.",
                    "Перезагрузите роутер.",
                    "Выполните сброс настроек сети в Windows.",
                    "Пропишите DNS-серверы 8.8.8.8 в настройках адаптера."
                )
            ),
            Problem(
                id = "p2",
                title = "Компьютер сильно тормозит",
                categoryId = "c2",
                description = "Windows работает медленно, программы открываются долго.",
                causes = listOf("Недостаточно оперативной памяти", "Перегрев", "Много программ в автозагрузке", "Вирусы", "Медленный HDD диск"),
                difficulty = "Средняя",
                diagnosisSteps = listOf(
                    DiagnosisStep(
                        id = "s1",
                        question = "Включен ли антивирус?",
                        yesNextStepId = "s2",
                        noNextStepId = "end_virus",
                        unknownNextStepId = "s2",
                        explanation = "Проверьте систему на вирусы."
                    )
                ),
                solutions = listOf(
                    "Проверьте компьютер антивирусом.",
                    "Отключите лишние программы в Диспетчере задач (вкладка Автозагрузка).",
                    "Очистите диск C: от мусора (например, с помощью встроенной утилиты очистки дисков).",
                    "Замените жесткий диск (HDD) на твердотельный накопитель (SSD)."
                )
            )
        )
    }
}
