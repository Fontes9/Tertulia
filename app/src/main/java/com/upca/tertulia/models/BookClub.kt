package com.upca.tertulia.models

data class BookClub(
    var id: String? = null,
    var name: String? = null,
    var description: String? = null,
    var owners: List<String>? = null
)
