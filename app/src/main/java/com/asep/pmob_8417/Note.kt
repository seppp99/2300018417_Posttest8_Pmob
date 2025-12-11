package com.asep.pmob_8417

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class Note(
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var deadline: String? = null,

    @get:PropertyName("isCompleted")
    @set:PropertyName("isCompleted")
    var isCompleted: Boolean = false
) {
    constructor() : this(null, null, null, null, false)
}