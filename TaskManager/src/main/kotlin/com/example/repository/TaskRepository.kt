package com.example.repository

import com.example.model.Task
import java.io.File
import java.time.LocalDateTime

class TaskRepository {

    private val tasks = mutableListOf<Task>()
    private var nextId = 1

    fun addTask(title: String, description: String, priority: Int): Task {
        val task = Task(
            id = nextId++,
            title = title,
            description = description,
            priority = priority,
            isDone = false,
            createdAt = LocalDateTime.now()
        )
        tasks.add(task)
        return task
    }

    fun getAllTasks(): List<Task> {
        return tasks.toList()
    }

    fun findById(id: Int): Task? {
        return tasks.find { it.id == id }
    }

    fun searchByTitle(keyword: String): List<Task> {
        return tasks.filter { it.title.contains(keyword, ignoreCase = true) }
    }

    fun searchByPriority(priority: Int): List<Task> {
        return tasks.filter { it.priority == priority }
    }

    fun searchByDoneStatus(isDone: Boolean): List<Task> {
        return tasks.filter { it.isDone == isDone }
    }

    fun editTask(
        id: Int,
        newTitle: String?,
        newDescription: String?,
        newPriority: Int?,
        newIsDone: Boolean?
    ): Boolean {
        val task = findById(id) ?: return false

        if (!newTitle.isNullOrBlank()) {
            task.title = newTitle
        }

        if (!newDescription.isNullOrBlank()) {
            task.description = newDescription
        }

        if (newPriority != null && newPriority in 1..5) {
            task.priority = newPriority
        }

        if (newIsDone != null) {
            task.isDone = newIsDone
        }

        return true
    }

    fun deleteTask(id: Int): Boolean {
        val task = findById(id) ?: return false
        return tasks.remove(task)
    }

    fun sortByCreatedAtAscending(): List<Task> {
        return tasks.sortedBy { it.createdAt }
    }

    fun sortByCreatedAtDescending(): List<Task> {
        return tasks.sortedByDescending { it.createdAt }
    }

    fun sortByPriorityAscending(): List<Task> {
        return tasks.sortedBy { it.priority }
    }

    fun sortByPriorityDescending(): List<Task> {
        return tasks.sortedByDescending { it.priority }
    }

    fun sortByTitleAscending(): List<Task> {
        return tasks.sortedBy { it.title.lowercase() }
    }

    fun sortByTitleDescending(): List<Task> {
        return tasks.sortedByDescending { it.title.lowercase() }
    }

    fun saveToFile(fileName: String) {
        val file = File(fileName)
        file.printWriter().use { writer ->
            writer.println("id;title;description;priority;isDone;createdAt")
            for (task in tasks) {
                writer.println(
                    "${task.id};${task.title.replace(";", ",")};${task.description.replace(";", ",")};${task.priority};${task.isDone};${task.createdAt}"
                )
            }
        }
    }

    fun loadFromFile(fileName: String): Boolean {
        val file = File(fileName)

        if (!file.exists()) {
            return false
        }

        val lines = file.readLines()

        tasks.clear()

        if (lines.size <= 1) {
            nextId = 1
            return true
        }

        for (i in 1 until lines.size) {
            val parts = lines[i].split(";")
            if (parts.size < 6) continue

            val task = Task(
                id = parts[0].toInt(),
                title = parts[1],
                description = parts[2],
                priority = parts[3].toInt(),
                isDone = parts[4].toBoolean(),
                createdAt = LocalDateTime.parse(parts[5])
            )

            tasks.add(task)
        }

        nextId = if (tasks.isEmpty()) 1 else tasks.maxOf { it.id } + 1
        return true
    }
}