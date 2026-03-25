package com.example.util

import com.example.model.Task
import java.time.format.DateTimeFormatter

object ConsoleTable {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun printTasks(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            println("Список задач пуст.")
            return
        }

        println("................................................................................................")
        println(String.format("%-5s %-20s %-10s %-10s %-20s", "ID", "Title", "Priority", "Done", "CreatedAt"))
        println("...................................................................................................")

        for (task in tasks) {
            println(
                String.format(
                    "%-5d %-20s %-10d %-10s %-20s",
                    task.id,
                    shorten(task.title, 20),
                    task.priority,
                    if (task.isDone) "Yes" else "No",
                    task.createdAt.format(formatter)
                )
            )
        }

        println("..................................................................................................")
    }

    private fun shorten(text: String, maxLength: Int): String {
        return if (text.length <= maxLength) text else text.substring(0, maxLength - 3) + "..."
    }
}