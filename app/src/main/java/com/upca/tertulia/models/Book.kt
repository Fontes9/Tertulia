package com.upca.tertulia.models

data class Book(
    var id: String? = null,
    var title: String? = null,
    var author: String? = null,
    var pages: Int? = null,
    var suggestedBy: String? = null,
    var finished: Boolean? = null
)
