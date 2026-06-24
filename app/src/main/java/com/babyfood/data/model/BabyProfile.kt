package com.babyfood.data.model

data class BabyProfile(
    val id: Long = 0,
    val name: String,
    val birthDate: String,
    val gender: Int,
    val createdAt: Long,
    val updatedAt: Long
)
