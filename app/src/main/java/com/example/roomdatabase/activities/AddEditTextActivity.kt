package com.example.roomdatabase.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.roomdatabase.R
import com.example.roomdatabase.constants.Constants
import com.google.android.material.appbar.MaterialToolbar

class AddEditText : AppCompatActivity() {
    private lateinit var editTextTitle: EditText
    private lateinit var editTextDescription: EditText
    private lateinit var numberPickerPriority: NumberPicker
    private lateinit var toolbar: MaterialToolbar
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_text)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_add_edit_text)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editTextTitle = findViewById(R.id.et_title)
        editTextDescription = findViewById(R.id.et_description)
        numberPickerPriority = findViewById(R.id.num_picker_priority)

        toolbar = findViewById(R.id.toolbar_add_edit_note)
        setSupportActionBar(toolbar)

        numberPickerPriority.minValue = 0
        numberPickerPriority.maxValue = 10

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
//      supportActionBar?.setHomeAsUpIndicator(R.drawable.close)

        if(intent.hasExtra(Constants.EXTRA_ID)){
            title = "Edit Note"
            editTextTitle.setText(intent.getStringExtra(Constants.EXTRA_TITLE))
            editTextDescription.setText(intent.getStringExtra(Constants.EXTRA_DESCRIPTION))
            numberPickerPriority.value = intent.getIntExtra(Constants.EXTRA_PRIORITY, 1)

        } else {
            title = "Add Note"
        }

    }

    private fun saveNote() {
        val title = editTextTitle.text.toString()
        val description = editTextDescription.text.toString()
        val priority = numberPickerPriority.value

        if (title.trim().isEmpty() || description.trim().isEmpty()) {
            Toast.makeText(this, "Please insert title and description", Toast.LENGTH_SHORT).show()
            return
        }

        val data = Intent().apply {
            putExtra(Constants.EXTRA_TITLE, title)
            putExtra(Constants.EXTRA_DESCRIPTION, description)
            putExtra(Constants.EXTRA_PRIORITY, priority)
        }

        val id = intent.getIntExtra(Constants.EXTRA_ID, -1)

        if (id != -1) {
            data.putExtra(Constants.EXTRA_ID, id)
        }

        setResult(RESULT_OK, data)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.save_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
            R.id.save_menu_item -> {
                saveNote()
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }
}