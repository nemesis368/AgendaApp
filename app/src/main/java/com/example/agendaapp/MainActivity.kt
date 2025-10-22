package com.example.agendaapp

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide // Importación de Glide
import com.example.agendaapp.dao.TareaDAO
import com.example.agendaapp.db.AgendaDBHelper
import com.example.agendaapp.model.Tarea
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), OnItemClickListener {

    private val TAG = "AgendaApp"
    private val NOTIFICATION_PERMISSION = "android.permission.POST_NOTIFICATIONS"
    private lateinit var tareaDao: TareaDAO
    private lateinit var recyclerView: RecyclerView
    private lateinit var ivFondoAnimado: ImageView // Variable para el fondo

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(this, "Permiso de notificaciones concedido.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permiso de notificaciones denegado.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. CONFIGURAR TOOLBAR Y PERMISOS
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        askNotificationPermission()

        // 2. ENLAZAR VISTAS
        ivFondoAnimado = findViewById(R.id.ivFondoAnimado)
        recyclerView = findViewById(R.id.rv_items_list)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3. CARGAR FONDO ANIMADO CON GLIDE
        Glide.with(this)
            .load(R.drawable.lluvia_halloween) // El GIF debe estar en res/drawable
            .into(ivFondoAnimado)

        // 4. INICIALIZAR DB y DAO
        val dbHelper = AgendaDBHelper(this)
        tareaDao = TareaDAO(dbHelper)

        // 5. INSERTAR TAREA INICIAL (Si la DB está vacía)
        if (tareaDao.listar().isEmpty()) {
            tareaDao.insertar(Tarea(null, "Bienvenido", "Presiona '+' para agregar más tareas.", "2025-10-15", false))
        }

        // 6. CONFIGURAR FAB
        findViewById<FloatingActionButton>(R.id.fab_add).setOnClickListener { showTareaDialog() }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    // --- El resto del código es idéntico al que ya tenías ---

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_navegacion, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_tareas_activas -> {
                loadTasks(); true
            }
            R.id.menu_checklist -> {
                startActivity(Intent(this, PendienteActivity::class.java)); true
            }
            R.id.menu_finalizadas -> {
                startActivity(Intent(this, CompletadaActivity::class.java)); true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadTasks() {
        val allTasks = tareaDao.listar()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = sdf.format(Date())
        val activeAndNotOverdueTasks = allTasks.filter { tarea ->
            val isNotCompleted = !tarea.isCompleted
            val isNotOverdue = try {
                val taskDate = sdf.parse(tarea.fecha)
                val todayDate = sdf.parse(today)
                taskDate != null && !taskDate.before(todayDate)
            } catch (e: Exception) { false }
            isNotCompleted && isNotOverdue
        }
        recyclerView.adapter = TareaAdapter(activeAndNotOverdueTasks, this)
    }

    override fun onCompleteClick(tarea: Tarea) {
        tarea.id?.let { id ->
            tareaDao.actualizar(Tarea(id, tarea.titulo, tarea.descripcion, tarea.fecha, true))
            loadTasks()
            Toast.makeText(this, "Tarea '${tarea.titulo}' movida a 'Finalizadas'.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDeleteClick(tarea: Tarea) {
        tarea.id?.let { id ->
            tareaDao.eliminar(id)
            loadTasks()
            Toast.makeText(this, "Tarea '${tarea.titulo}' eliminada.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onEditClick(tarea: Tarea) {
        showTareaDialog(tarea)
    }

    private fun showDatePicker(editText: TextInputEditText) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val formattedDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day)
                editText.setText(formattedDate)
            },
            calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTareaDialog(tarea: Tarea? = null) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_tarea_crud, null)
        val etTitulo = dialogView.findViewById<TextInputEditText>(R.id.et_titulo)
        val etDescripcion = dialogView.findViewById<TextInputEditText>(R.id.et_descripcion)
        val etFecha = dialogView.findViewById<TextInputEditText>(R.id.et_fecha)
        val btnGuardar = dialogView.findViewById<Button>(R.id.btn_guardar)
        val btnEliminar = dialogView.findViewById<Button>(R.id.btn_eliminar)

        etFecha.setOnClickListener { showDatePicker(etFecha) }
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        if (tarea != null) {
            etTitulo.setText(tarea.titulo)
            etDescripcion.setText(tarea.descripcion)
            etFecha.setText(tarea.fecha)
            btnEliminar.visibility = View.VISIBLE
        } else {
            btnEliminar.visibility = View.GONE
        }

        btnGuardar.setOnClickListener {
            val titulo = etTitulo.text.toString()
            val descripcion = etDescripcion.text.toString()
            val fecha = etFecha.text.toString()
            if (titulo.isBlank() || fecha.isBlank()) {
                Toast.makeText(this, "Título y fecha obligatorios.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (tarea == null) {
                tareaDao.insertar(Tarea(null, titulo, descripcion, fecha, false))
            } else {
                tareaDao.actualizar(Tarea(tarea.id, titulo, descripcion, fecha, tarea.isCompleted))
            }
            loadTasks()
            dialog.dismiss()
        }
        btnEliminar.setOnClickListener {
            if (tarea != null) onDeleteClick(tarea)
            dialog.dismiss()
        }
        dialogView.findViewById<Button>(R.id.btn_cancelar).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, NOTIFICATION_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(NOTIFICATION_PERMISSION)
            }
        }
    }
}