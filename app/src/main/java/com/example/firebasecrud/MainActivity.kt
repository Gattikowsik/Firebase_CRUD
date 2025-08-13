package com.example.firebasecrud

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var editUserId: EditText
    private lateinit var editUserName: EditText
    private lateinit var editUserEmail: EditText
    private lateinit var btnCreate: Button
    private lateinit var btnRead: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button

    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editUserId = findViewById(R.id.editUserId)
        editUserName = findViewById(R.id.editUserName)
        editUserEmail = findViewById(R.id.editUserEmail)

        btnCreate = findViewById(R.id.btnCreate)
        btnRead = findViewById(R.id.btnRead)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)

        dbRef = FirebaseDatabase.getInstance().getReference("Users")

        btnCreate.setOnClickListener { createUser() }
        btnRead.setOnClickListener { readUser() }
        btnUpdate.setOnClickListener { updateUser() }
        btnDelete.setOnClickListener { deleteUser() }
    }

    private fun createUser() {
        val id = editUserId.text.toString().trim()
        val name = editUserName.text.toString().trim()
        val email = editUserEmail.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
            toast("Please fill all fields")
            return
        }

        val user = User(name, email)
        dbRef.child(id).setValue(user)
            .addOnSuccessListener { toast("User Created") }
            .addOnFailureListener { toast("Error: ${it.message}") }
    }

    private fun readUser() {
        val id = editUserId.text.toString().trim()
        if (id.isEmpty()) {
            toast("Enter User ID")
            return
        }

        dbRef.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = snapshot.getValue(User::class.java)
                    editUserName.setText(user?.name)
                    editUserEmail.setText(user?.email)
                    toast("User Found")
                } else {
                    toast("User Not Found")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                toast("Error: ${error.message}")
            }
        })
    }

    private fun updateUser() {
        val id = editUserId.text.toString().trim()
        val name = editUserName.text.toString().trim()
        val email = editUserEmail.text.toString().trim()

        if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
            toast("Fill all fields")
            return
        }

        val user = User(name, email)
        dbRef.child(id).setValue(user)
            .addOnSuccessListener { toast("User Updated") }
            .addOnFailureListener { toast("Error: ${it.message}") }
    }

    private fun deleteUser() {
        val id = editUserId.text.toString().trim()
        if (id.isEmpty()) {
            toast("Enter User ID")
            return
        }

        dbRef.child(id).removeValue()
            .addOnSuccessListener {
                editUserName.setText("")
                editUserEmail.setText("")
                toast("User Deleted")
            }
            .addOnFailureListener { toast("Error: ${it.message}") }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
