package com.example.roomdatabase.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.roomdatabase.R
import com.example.roomdatabase.adaptors.NoteAdaptor
import com.example.roomdatabase.constants.Constants
import com.example.roomdatabase.room.Note
import com.example.roomdatabase.room.NoteViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity(), NoteAdaptor.OnClickListener {
    private lateinit var noteViewModel: NoteViewModel
    private lateinit var adapter: NoteAdaptor
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddNote: FloatingActionButton
    private lateinit var toolbar: MaterialToolbar

    private lateinit var getResult: ActivityResultLauncher<Intent>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recyclerView = findViewById(R.id.recycler_view)
        adapter = NoteAdaptor(this)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
        btnAddNote = findViewById(R.id.btn_add_note)

        toolbar = findViewById(R.id.toolbar_main_activity)
        setSupportActionBar(toolbar)

        noteViewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[NoteViewModel::class.java]

        noteViewModel.allNotes.observe(this) {
            // we can add data to our recycler view
            adapter.submitList(it.toList())
        }

        getResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data

                    val title = data?.getStringExtra(Constants.EXTRA_TITLE)
                    val description = data?.getStringExtra(Constants.EXTRA_DESCRIPTION)
                    val priority = data?.getIntExtra(Constants.EXTRA_PRIORITY, -1) ?: 1
                    val id = data?.getIntExtra(Constants.EXTRA_ID, -1) ?: -1

                    if (title != null && description != null) {
                        val note = Note(title, description, priority)

                        if (id != -1) {
                            // UPDATE
                            note.id = id
                            noteViewModel.updateNote(note)
                            Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show()
                        } else {
                            // INSERT
                            noteViewModel.addNote(note)
                            Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

        btnAddNote.setOnClickListener {
            val intent = Intent(this, AddEditText::class.java)
            getResult.launch(intent)
        }

        ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.bindingAdapterPosition
                val removedItem = adapter.getNote(position)
                if (position != RecyclerView.NO_POSITION) {
                    noteViewModel.deleteNote(removedItem)
                }
                Snackbar.make(this@MainActivity, recyclerView, "Deleted note", Snackbar.LENGTH_LONG)
                    .setAction("Undo") {
                        noteViewModel.addNote(removedItem)
                    }.show()
            }

        }).attachToRecyclerView(recyclerView)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        Log.d("MENU_CLICK", "Clicked item ID: ${item.itemId}")
        when (item.itemId) {
            R.id.delete_all_notes -> {
                noteViewModel.deleteAllNotes()
                Toast.makeText(this, "All notes deleted", Toast.LENGTH_SHORT).show()
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }

    override fun onClickItem(note: Note) {
        val title = note.title
        val description = note.description
        val priority = note.priority
        val id = note.id

        val intent = Intent(this, AddEditText::class.java)
        intent.putExtra(Constants.EXTRA_TITLE, title)
        intent.putExtra(Constants.EXTRA_DESCRIPTION, description)
        intent.putExtra(Constants.EXTRA_PRIORITY, priority)
        intent.putExtra(Constants.EXTRA_ID, id)
        getResult.launch(intent)
    }
}