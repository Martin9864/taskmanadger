package com.example

import com.example.controller.MenuController
import com.example.repository.TaskRepository

fun main() {
    val repository = TaskRepository()
    val menuController = MenuController(repository)
    menuController.start()
}