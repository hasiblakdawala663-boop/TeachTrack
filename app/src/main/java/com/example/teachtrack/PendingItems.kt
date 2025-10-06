package com.example.teachtrack

sealed class UserItem {
    abstract val id: String
    abstract val name: String
    abstract val role: String
    abstract val date: String

    data class Student(
        override val id: String,
        override val name: String,
        override val role: String,
        override val date: String
    ) : UserItem()

    data class Teacher(
        override val id: String,
        override val name: String,
        override val role: String,
        override val date: String
    ) : UserItem()

    data class Parent(
        override val id: String,
        override val name: String,
        override val role: String,
        override val date: String
    ):UserItem()
}
