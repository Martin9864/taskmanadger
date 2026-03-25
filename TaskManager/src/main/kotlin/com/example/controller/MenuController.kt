package com.example.controller

import com.example.repository.TaskRepository
import com.example.util.ConsoleTable

class MenuController(
    private val repository: TaskRepository
) {

    fun start() {
        while (true) {
            printMenu()
            when (readLine()?.trim()) {
                "1" -> createTask()
                "2" -> showAllTasks()
                "3" -> searchTasks()
                "4" -> editTask()
                "5" -> deleteTask()
                "6" -> sortTasks()
                "7" -> saveTasksToFile()
                "8" -> loadTasksFromFile()
                "9" -> {
                    println("Выход из программы.")
                    return
                }
                else -> println("Неверный пункт меню. Попробуйте снова.")
            }
        }
    }

    private fun printMenu() {
        println()
        println("1 - Создать задачу")
        println("2 - Показать все задачи")
        println("3 - Найти задачу")
        println("4 - Редактировать задачу")
        println("5 - Удалить задачу")
        println("6 - Сортировка")
        println("7 - Сохранить в файл")
        println("8 - Загрузить из файла")
        println("9 - Выход")
        print("Выберите пункт меню: ")
    }

    private fun createTask() {
        println()
        println("=== Создание задачи ===")

        print("Введите title: ")
        val title = readLine()?.trim().orEmpty()

        print("Введите description: ")
        val description = readLine()?.trim().orEmpty()

        val priority = readPriority() ?: run {
            println("Некорректный приоритет. Задача не создана.")
            return
        }

        val task = repository.addTask(title, description, priority)
        println("Задача создана. ID = ${task.id}")
    }

    private fun showAllTasks() {
        println()
        println("=== Список всех задач ===")
        val tasks = repository.getAllTasks()
        ConsoleTable.printTasks(tasks)
    }

    private fun searchTasks() {
        println()
        println("=== Поиск задач ===")
        println("1 - По названию")
        println("2 - По приоритету")
        println("3 - По статусу выполнения")
        print("Выберите вариант поиска: ")

        when (readLine()?.trim()) {
            "1" -> {
                print("Введите часть названия: ")
                val keyword = readLine()?.trim().orEmpty()
                val result = repository.searchByTitle(keyword)
                ConsoleTable.printTasks(result)
            }

            "2" -> {
                print("Введите приоритет (1-5): ")
                val priority = readLine()?.trim()?.toIntOrNull()
                if (priority == null) {
                    println("Некорректный приоритет.")
                    return
                }
                val result = repository.searchByPriority(priority)
                ConsoleTable.printTasks(result)
            }

            "3" -> {
                print("Введите статус (true/false): ")
                val isDone = readLine()?.trim()?.toBooleanStrictOrNull()
                if (isDone == null) {
                    println("Некорректный статус.")
                    return
                }
                val result = repository.searchByDoneStatus(isDone)
                ConsoleTable.printTasks(result)
            }

            else -> println("Неверный вариант поиска.")
        }
    }

    private fun editTask() {
        println()
        println("=== Редактирование задачи ===")

        print("Введите ID задачи: ")
        val id = readLine()?.trim()?.toIntOrNull()
        if (id == null) {
            println("Некорректный ID.")
            return
        }

        val task = repository.findById(id)
        if (task == null) {
            println("Задача не найдена.")
            return
        }

        println("Оставьте поле пустым, если не хотите менять значение.")

        print("Новый title [${task.title}]: ")
        val newTitleInput = readLine()

        print("Новый description [${task.description}]: ")
        val newDescriptionInput = readLine()

        print("Новый priority [${task.priority}] (1-5): ")
        val newPriorityInput = readLine()?.trim()

        print("Новый статус isDone [${task.isDone}] (true/false): ")
        val newIsDoneInput = readLine()?.trim()

        val newTitle = if (newTitleInput.isNullOrBlank()) null else newTitleInput.trim()
        val newDescription = if (newDescriptionInput.isNullOrBlank()) null else newDescriptionInput.trim()

        val newPriority = if (newPriorityInput.isNullOrBlank()) null else newPriorityInput.toIntOrNull()

        val newIsDone = if (newIsDoneInput.isNullOrBlank()) null else newIsDoneInput.toBooleanStrictOrNull()

        val updated = repository.editTask(id, newTitle, newDescription, newPriority, newIsDone)

        if (updated) {
            println("Задача обновлена.")
        } else {
            println("Не удалось обновить задачу.")
        }
    }

    private fun deleteTask() {
        println()
        println("=== Удаление задачи ===")

        print("Введите ID задачи: ")
        val id = readLine()?.trim()?.toIntOrNull()
        if (id == null) {
            println("Некорректный ID.")
            return
        }

        val task = repository.findById(id)
        if (task == null) {
            println("Задача не найдена.")
            return
        }

        print("Вы уверены, что хотите удалить? (y/n): ")
        val confirm = readLine()?.trim()?.lowercase()

        if (confirm != "y") {
            println("Удаление отменено.")
            return
        }

        val deleted = repository.deleteTask(id)

        if (deleted) {
            println("Задача удалена.")
        } else {
            println("Не удалось удалить задачу.")
        }
    }

    private fun sortTasks() {
        println()
        println("=== Сортировка ===")
        println("1 - По дате создания (по возрастанию)")
        println("2 - По дате создания (по убыванию)")
        println("3 - По приоритету (по возрастанию)")
        println("4 - По приоритету (по убыванию)")
        println("5 - По названию (по возрастанию)")
        println("6 - По названию (по убыванию)")
        print("Выберите вариант сортировки: ")

        val result = when (readLine()?.trim()) {
            "1" -> repository.sortByCreatedAtAscending()
            "2" -> repository.sortByCreatedAtDescending()
            "3" -> repository.sortByPriorityAscending()
            "4" -> repository.sortByPriorityDescending()
            "5" -> repository.sortByTitleAscending()
            "6" -> repository.sortByTitleDescending()
            else -> {
                println("Неверный вариант сортировки.")
                return
            }
        }

        ConsoleTable.printTasks(result)
    }

    private fun saveTasksToFile() {
        println()
        println("=== Сохранение в файл ===")
        print("Введите имя файла, например tasks.csv: ")
        val fileName = readLine()?.trim().orEmpty()

        if (fileName.isBlank()) {
            println("Имя файла не может быть пустым.")
            return
        }

        repository.saveToFile(fileName)
        println("Задачи сохранены в файл: $fileName")
    }

    private fun loadTasksFromFile() {
        println()
        println("=== Загрузка из файла ===")
        print("Введите имя файла, например tasks.csv: ")
        val fileName = readLine()?.trim().orEmpty()

        if (fileName.isBlank()) {
            println("Имя файла не может быть пустым.")
            return
        }

        val loaded = repository.loadFromFile(fileName)
        if (loaded) {
            println("Задачи успешно загружены из файла: $fileName")
        } else {
            println("Файл не найден.")
        }
    }

    private fun readPriority(): Int? {
        print("Введите priority (1-5): ")
        val priority = readLine()?.trim()?.toIntOrNull()
        return if (priority != null && priority in 1..5) priority else null
    }
}