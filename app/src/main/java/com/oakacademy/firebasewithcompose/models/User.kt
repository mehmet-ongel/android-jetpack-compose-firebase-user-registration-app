package com.oakacademy.firebasewithcompose.models

data class User(
    var userId : String = "",
    val userName : String = "",
    val userEmail : String = "",
    val userAge : Int = 0,
    var userPhotoUrl : String = "",
    var userPhotoName : String = ""

)