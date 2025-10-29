package com.example.diagboxclone.data.model

data class Pid(
    val id: String,
    val name: String,
    val unit: String? = null,
    val formula: String? = null,
    val source: String? = null
)