package com.example.agendaapp

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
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
import java.util.Locale

class PendienteActivity : AppCompatActivity(), OnItemClickListener {

    private lateinit var tareaDao: TareaDAO
    private lateinit var recyclerView: RecyclerView
    private lateinit var ivFondoAnimado: ImageView // Variable para el fondo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pendiente)

        // 1. CONFIGURAR TOOLBAR
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "CHECKLIST (Pendientes)"

        // 2. ENLAZAR VISTAS
        ivFondoAnimado = findViewById(R.id.ivFondoAnimado)
        recyclerView = findViewById(R.id.rv_items_list)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3. CARGAR FONDO ANIMADO
        Glide.with(this)
            .load(R.drawable.lluvia_halloween) // El GIF debe estar en res/drawable
            .into(ivFondoAnimado)

        // 4. INICIALIZACIÓN DE LA BASE DE DATOS
        val dbHelper = AgendaDBHelper(this)
        tareaDao = TareaDAO(dbHelper)

        // 5. Configurar FAB
        findViewById<FloatingActionButton>(R.id.fab_add_pendiente).setOnClickListener {
            showPendienteDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        loadPendientes()
    }

    // --- El resto del código es idéntico al que ya tenías ---

    private fun loadPendientes() {
        val pendientes = tareaDao.listar().filter { !it.isCompleted }
        recyclerView.adapter = TareaAdapter(pendientes, this)
    }

    override fun onCompleteClick(tarea: Tarea) {
        tarea.id?.let { id ->
            val completedTarea = Tarea(id, tarea.titulo, tarea.descripcion, tarea.fecha, true)
            tareaDao.actualizar(completedTarea)
            loadPendientes()
            Toast.makeText(this, "Tarea '${tarea.titulo}' completada.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDeleteClick(tarea: Tarea) {
        tarea.id?.let { id ->
            tareaDao.eliminar(id)
            loadPendientes()
            Toast.makeText(this, "Tarea '${tarea.titulo}' eliminada.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onEditClick(tarea: Tarea) {
        Toast.makeText(this, "Edición no permitida desde Checklist.", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_navegacion, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return when (item.itemId) {
            R.id.menu_tareas_activas -> { startActivity(Intent(this, MainActivity::class.java)); finish(); true }
            R.id.menu_checklist -> { loadPendientes(); true }
            R.id.menu_finalizadas -> { startActivity(Intent(this, CompletadaActivity::class.java)); finish(); true }
            else -> super.onOptionsItemSelected(item)
        }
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

    private fun showPendienteDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_pendiente_crud, null)
        val etDescripcion = dialogView.findViewById<TextInputEditText>(R.id.et_descripcion_pendiente)
        val etFecha = dialogView.findViewById<TextInputEditText>(R.id.et_fecha_pendiente)
        val btnGuardar = dialogView.findViewById<Button>(R.id.btn_guardar_pendiente)

        etFecha.setOnClickListener { showDatePicker(etFecha) }
        val dialog = AlertDialog.Builder(this).setView(dialogView).setTitle("Nuevo Pendiente").create()

        btnGuardar.setOnClickListener {
            val descripcion = etDescripcion.text.toString()
            val fecha = etFecha.text.toString()
            if (descripcion.isBlank()) {
                Toast.makeText(this, "La descripción es obligatoria.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val fechaFinal = if (fecha.isBlank()) SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time) else fecha
            tareaDao.insertar(Tarea(null, descripcion, "Pendiente de Checklist", fechaFinal, false))
            loadPendientes()
            dialog.dismiss()
        }
        dialogView.findViewById<Button>(R.id.btn_cancelar_pendiente).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}