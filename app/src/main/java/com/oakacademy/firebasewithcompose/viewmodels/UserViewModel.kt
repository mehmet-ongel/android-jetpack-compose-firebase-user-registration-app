package com.oakacademy.firebasewithcompose.viewmodels

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.oakacademy.firebasewithcompose.models.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UserViewModel : ViewModel() {

    val firebaseDatabase = FirebaseDatabase.getInstance()
    val myReference = firebaseDatabase.reference.child("MyUsers")

    val firebaseStorage = FirebaseStorage.getInstance()
    val storageReference = firebaseStorage.reference

    //MutableSharedFlow
    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val _userList = mutableStateListOf<User>()
    val userList : List<User> = _userList

    private var _isLoading = mutableStateOf(false)
    val isLoading = _isLoading

    private var _isAllDeleted = mutableStateOf(false)
    val isAllDeleted = _isAllDeleted

    var selectedUser = mutableStateOf<User?>(null)

    fun addUserToDatabase(
        user: User,
        onUserAdded:()-> Unit
    ){
        val id = myReference.push().key

        id?.let { uniqueId->
            user.userId = uniqueId
            myReference.child(uniqueId).setValue(user).addOnCompleteListener { task ->

                if (task.isSuccessful){
                    viewModelScope.launch {
                        _uiEvent.emit("User successfully added")
                    }
                    _isLoading.value = false
                    onUserAdded()
                }else{
                    viewModelScope.launch {
                        _uiEvent.emit(task.exception.toString())
                    }
                    _isLoading.value = false
                }

            }
        }
    }

    fun retrieveDataFromDatabase(){

        _isLoading.value = true

        //ChildEventListener
        myReference.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {

                _userList.clear()

                for (eachUser in snapshot.children){
                    val user = eachUser.getValue(User::class.java)

                    user?.let {notNullUser ->
                        println("userId: ${notNullUser.userId}")
                        println("userName: ${notNullUser.userName}")
                        println("userEmail: ${notNullUser.userEmail}")
                        println("userAge: ${notNullUser.userAge}")
                        println("**************************************")

                        _userList.add(notNullUser)
                    }

                }

                _isLoading.value = false

            }

            override fun onCancelled(error: DatabaseError) {
                viewModelScope.launch {
                    _uiEvent.emit(error.message)
                }
                _isLoading.value = false
            }
        })

    }

    fun updateUser(
        user: User,
        onUserUpdated:()-> Unit
    ){

        //setValue()
        //updateChildren()->Map<Key,Value>

        myReference.child(user.userId).setValue(user).addOnCompleteListener { task ->

            if (task.isSuccessful){
                viewModelScope.launch {
                    _uiEvent.emit("User updated successfully")
                }
                _isLoading.value = false
                onUserUpdated()
            }else{
                viewModelScope.launch {
                    _uiEvent.emit(task.exception.toString())
                }
                _isLoading.value = false
            }

        }

    }

    fun deleteUser(id : String, imageName : String){

        //delete()

        myReference.child(id).removeValue().addOnCompleteListener { task ->

            if (task.isSuccessful){

                storageReference.child("images").child(imageName).delete().addOnCompleteListener { task ->

                    if (task.isSuccessful){
                        viewModelScope.launch {
                            _uiEvent.emit("User deleted successfully")
                        }
                    }

                }


            }else{
                viewModelScope.launch {
                    _uiEvent.emit(task.exception.toString())
                }
            }

        }

    }

    fun deleteAllUsers(){

        _isAllDeleted.value = true

        myReference.removeValue().addOnCompleteListener { task ->

            if (task.isSuccessful){

                //storageReference.child("images").delete()

                viewModelScope.launch {

                    try {
                        val result = storageReference.child("images").listAll().await()

                        result.items.forEach { eachImageRef ->

                            eachImageRef.delete().await()

                        }

                        _uiEvent.emit("All users deleted successfully")


                    }catch (e: Exception){
                        _uiEvent.emit(e.toString())
                    }finally {
                        _isAllDeleted.value = false
                    }

                }
            }else{
                viewModelScope.launch {
                    _uiEvent.emit(task.exception.toString())
                }
                _isAllDeleted.value = false
            }

        }
    }

    fun uploadPhoto(
        user: User,
        onUserAdded: () -> Unit
    ){

        _isLoading.value = true

        //Current time in millis
        //UUID

        val imageName = "IMG_${UUID.randomUUID()}"

        val imageReference = storageReference.child("images").child(imageName)

        imageReference.putFile(user.userPhotoUrl.toUri()).addOnSuccessListener {

            viewModelScope.launch {
                _uiEvent.emit("Image uploaded")
            }

            val uploadedImageReference = storageReference.child("images").child(imageName)

            uploadedImageReference.downloadUrl.addOnSuccessListener { url ->

                val imageUrl = url.toString()

                user.userPhotoUrl = imageUrl
                user.userPhotoName = imageName

                addUserToDatabase(user,onUserAdded)

            }

        }.addOnFailureListener { exception ->

            viewModelScope.launch {
                _uiEvent.emit(exception.toString())
            }

        }

    }

    fun updateUploadedPhoto(
        user: User,
        onUserUpdated:()-> Unit
    ){

        _isLoading.value = true

        //putFile()->takes uri
        //content
        //https

        if (user.userPhotoUrl.startsWith("https://")){
            updateUser(user,onUserUpdated)
            return
        }

        val imageReference = storageReference.child("images").child(user.userPhotoName)

        imageReference.putFile(user.userPhotoUrl.toUri()).addOnSuccessListener {

            viewModelScope.launch {
                _uiEvent.emit("Image Updated")
            }

            val updatedImageReference = storageReference.child("images").child(user.userPhotoName)

            updatedImageReference.downloadUrl.addOnSuccessListener { url ->

                user.userPhotoUrl = url.toString()

                updateUser(user,onUserUpdated)

            }

        }.addOnFailureListener {exception ->

            viewModelScope.launch {
                _uiEvent.emit(exception.toString())
            }

        }

    }

}













