package com.example.firebaseproject

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.firebaseproject.databinding.ActivityMainBinding
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions


class MainActivity : AppCompatActivity() {

    private val binding: ActivityMainBinding by lazy{
        ActivityMainBinding.inflate(layoutInflater)
    }


    private var db = FirebaseFirestore.getInstance()

    private lateinit var listener: ListenerRegistration

    private var databaseRef = db.collection("Notebooks").document("My First Notebook")

    private var KEY_TITLE = "title"
    private var KEY_DESCRIPTION = "description"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        binding.button.setOnClickListener {
            saveNote()
        }

        binding.button2.setOnClickListener {
            loadNote()
        }

        binding.update.setOnClickListener {
            updateNote()
        }

        binding.deleteNote.setOnClickListener {
            deleteNote()
        }

        binding.deleteDescription.setOnClickListener {
            deleteDescription()
        }

    }

    private fun deleteDescription() {
        var note = mutableMapOf<String, Any>()

        note[KEY_DESCRIPTION]= FieldValue.delete()

        databaseRef.set(note, SetOptions.merge())
    }

    private fun deleteNote() {
       databaseRef.delete()
    }

    private fun updateNote() {
        var title = binding.editTextText.text.toString()
//        databaseRef.update(KEY_TITLE, title)
//        OR
        val note = mutableMapOf<String, Any>()
        note[KEY_TITLE] = title

        databaseRef.set(note, SetOptions.merge())
    }

    override fun onStart() {
        super.onStart()
        listener = databaseRef.addSnapshotListener(this) { document, error->
            if (error != null) {
                Toast.makeText(this, "Error fetching data", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }
            document?.let{
                binding.textView.setText("Title: ${it.get(KEY_TITLE).toString()} \nDescription:${it.get(KEY_DESCRIPTION).toString()}")
            }
        }
    }

//    override fun onStop() {
//        super.onStop()
//        listener.remove()
//    }

    fun loadNote() {
        databaseRef.get().addOnSuccessListener {
            binding.textView.setText("Title: ${it.get(KEY_TITLE).toString()} \nDescription:${it.get(KEY_DESCRIPTION).toString()}")
        }.addOnFailureListener {
            Toast.makeText(this, "Note not found", Toast.LENGTH_SHORT).show()
        }
    }


    fun saveNote() {
        val title = binding.editTextText.text.toString()
        val description = binding.editTextText2.text.toString()
        val note = mutableMapOf<String, Any>()
        note[KEY_TITLE] = title
        note[KEY_DESCRIPTION] = description

        databaseRef.set(note).addOnSuccessListener {
            if (it != null) {
                Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Note not saved", Toast.LENGTH_SHORT).show()
        }
    }
}