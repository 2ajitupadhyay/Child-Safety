package com.android.ajit.childsafety.data.model

data class Category(
    val id: String,
    val name: String,
    val packageNames: List<String>
) {
    companion object {
        val predefinedCategories = listOf(
            Category(
                id = "social_media",
                name = "Social Media",
                packageNames = listOf(
                    "com.instagram.android",
                    "com.facebook.katana",
                    "com.snapchat.android"
                )
            ),
            Category(
                id = "entertainment",
                name = "Entertainment",
                packageNames = listOf(
                    "com.google.android.youtube",
                    "com.netflix.mediaclient",
                    "in.startv.hotstar"
                )
            ),
            Category(
                id = "education",
                name = "Education",
                packageNames = listOf(
                    "com.google.android.apps.classroom",
                    "org.khanacademy.android"
                )
            )
        )
    }
}
