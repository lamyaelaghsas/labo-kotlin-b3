package com.example.labokotlin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.net.Socket
import model.entity.*
import model.viewmodel.*
import protocol.ProtocoleCAP.*

class ConsultationsActivity : AppCompatActivity() {

    private lateinit var textViewDoctorName: TextView
    private lateinit var buttonAddPatient: Button
    private lateinit var buttonAddConsultation: Button
    private lateinit var buttonSearch: Button
    private lateinit var buttonLogout: ImageButton
    private lateinit var linearLayoutConsultations: LinearLayout
    private var doctorId: Int = -1
    private var login: String = ""

    data class ConsultationData(
        val id: Int,
        val patientName: String,
        val raison: String,
        val date: String,
        val heure: String,
        val isReserved: Boolean
    )

    private val consultations = mutableListOf<ConsultationData>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consultations)

        doctorId = intent.getIntExtra("doctorId", -1)
        login = intent.getStringExtra("login") ?: ""

        textViewDoctorName = findViewById(R.id.textViewDoctorName)
        buttonAddPatient = findViewById(R.id.buttonAddPatient)
        buttonAddConsultation = findViewById(R.id.buttonAddConsultation)
        buttonSearch = findViewById(R.id.buttonSearch)
        buttonLogout = findViewById(R.id.buttonLogout)
        linearLayoutConsultations = findViewById(R.id.linearLayoutConsultations)

        textViewDoctorName.text = "Consultations du Dr $login"

        chargerConsultations()

        buttonAddPatient.setOnClickListener { showDialogAddPatient() }
        buttonAddConsultation.setOnClickListener { showDialogAddConsultation() }
        buttonSearch.setOnClickListener { showDialogSearch() }
        buttonLogout.setOnClickListener { logout() }
    }

    /* ================= SOCKET ================= */

    private suspend fun envoyerRequete(req: Any): Any? {
        return try {
            val socket = Socket("10.0.2.2", 50002)
            val oos = ObjectOutputStream(socket.getOutputStream())
            val ois = ObjectInputStream(socket.getInputStream())

            oos.writeObject(req)
            oos.flush()

            val rep: Any?
            if (req is RequeteLOGOUT) {
                rep = null
            } else {
                rep = ois.readObject()
            }

            ois.close()
            oos.close()
            socket.close()

            return rep
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /* ================= CONSULTATIONS ================= */

    private fun chargerConsultations() {
        CoroutineScope(Dispatchers.IO).launch {
            val vm = ConsultationSearchVM().apply {
                doctorId = this@ConsultationsActivity.doctorId
            }

            val rep = envoyerRequete(RequeteSEARCH_CONSULTATIONS(vm)) as? ReponseSEARCH_CONSULTATIONS

            consultations.clear()

            rep?.getConsultations()?.forEach {
                consultations.add(
                    ConsultationData(
                        id = it.id ?: -1,
                        patientName = "${it.patientLastName ?: ""} ${it.patientFirstName ?: ""}",
                        raison = it.reason ?: "",
                        date = it.dateStr ?: it.date?.toString() ?: "",
                        heure = it.timeStr ?: it.time?.toString()?.substring(0,5) ?: "",
                        isReserved = it.patientId != null
                    )
                )
            }

            withContext(Dispatchers.Main) {
                afficherConsultations()
            }
        }
    }

    private fun afficherConsultations() {
        linearLayoutConsultations.removeAllViews()
        consultations.forEach {
            linearLayoutConsultations.addView(createRow(it))
        }
    }

    private fun createRow(c: ConsultationData): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 12, 8, 12)
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.white))
        }

        row.addView(tv(c.id.toString(), 0.7f))
        row.addView(tv(c.patientName, 2f))
        row.addView(tv(c.raison, 2f))
        row.addView(tv(c.date, 1.3f))
        row.addView(tv(c.heure, 1f))

        row.setOnClickListener { showDialogChoice(c) }

        return row
    }

    private fun tv(text: String, weight: Float): TextView {
        val textView = TextView(this)
        textView.text = text
        textView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight)
        textView.gravity = android.view.Gravity.CENTER
        textView.textSize = 12f
        return textView
    }

    /* ================= DIALOGS ================= */

    private fun showDialogChoice(c: ConsultationData) {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_choice, null)
        val d = AlertDialog.Builder(this).setView(v).create()

        v.findViewById<Button>(R.id.buttonModifier).setOnClickListener {
            d.dismiss(); showDialogModifier(c)
        }
        v.findViewById<Button>(R.id.buttonReserver).setOnClickListener {
            d.dismiss(); showDialogReserver(c)
        }
        v.findViewById<Button>(R.id.buttonSupprimer).setOnClickListener {
            d.dismiss(); supprimerConsultation(c.id)
        }
        v.findViewById<Button>(R.id.buttonAnnuler).setOnClickListener { d.dismiss() }

        d.show()
    }

    private fun showDialogModifier(c: ConsultationData) {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_update_consultation, null)
        val d = AlertDialog.Builder(this).setView(v).create()

        v.findViewById<Button>(R.id.buttonValider).setOnClickListener {
            val date = v.findViewById<EditText>(R.id.editTextDate).text.toString()
            val heure = v.findViewById<EditText>(R.id.editTextHeure).text.toString()

            CoroutineScope(Dispatchers.IO).launch {
                val cons = Consultation().apply {
                    id = c.id
                    dateStr = date
                    timeStr = heure
                }

                val rep = envoyerRequete(RequeteUPDATE_CONSULTATION(cons)) as? ReponseUPDATE_CONSULTATION

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ConsultationsActivity, rep?.getMessage(), Toast.LENGTH_SHORT).show()
                    if (rep?.isSucces() == true) chargerConsultations()
                }
            }
            d.dismiss()
        }

        v.findViewById<Button>(R.id.buttonAnnuler).setOnClickListener { d.dismiss() }
        d.show()
    }

    private fun showDialogReserver(c: ConsultationData) {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_reserve_consultation, null)
        val d = AlertDialog.Builder(this).setView(v).create()

        v.findViewById<Button>(R.id.buttonValider).setOnClickListener {
            val idStr = v.findViewById<EditText>(R.id.editTextIdPatient).text.toString()
            val raison = v.findViewById<EditText>(R.id.editTextRaison).text.toString()

            if (idStr.isBlank()) {
                Toast.makeText(this, "ID patient obligatoire", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                val cons = Consultation().apply {
                    id = c.id
                    patientId = idStr.toInt()
                    reason = raison
                    dateStr = c.date
                    timeStr = c.heure
                }

                val rep = envoyerRequete(RequeteUPDATE_CONSULTATION(cons)) as? ReponseUPDATE_CONSULTATION

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ConsultationsActivity, rep?.getMessage(), Toast.LENGTH_SHORT).show()
                    if (rep?.isSucces() == true) chargerConsultations()
                }
            }
            d.dismiss()
        }

        v.findViewById<Button>(R.id.buttonAnnuler).setOnClickListener { d.dismiss() }
        d.show()
    }

    private fun supprimerConsultation(id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val rep = envoyerRequete(RequeteDELETE_CONSULTATION(id)) as? ReponseDELETE_CONSULTATION
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ConsultationsActivity, rep?.getMessage(), Toast.LENGTH_SHORT).show()
                if (rep?.isSucces() == true) chargerConsultations()
            }
        }
    }

    private fun showDialogAddPatient() {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_add_patient, null)
        val d = AlertDialog.Builder(this).setView(v).create()

        v.findViewById<Button>(R.id.buttonAjouter).setOnClickListener {
            val nom = v.findViewById<EditText>(R.id.editTextNom).text.toString()
            val prenom = v.findViewById<EditText>(R.id.editTextPrenom).text.toString()

            CoroutineScope(Dispatchers.IO).launch {
                val rep = envoyerRequete(
                    RequeteADD_PATIENT(Patient(null, nom, prenom, null))
                ) as? ReponseADD_PATIENT

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ConsultationsActivity, rep?.getMessage(), Toast.LENGTH_SHORT).show()
                }
            }
            d.dismiss()
        }

        v.findViewById<Button>(R.id.buttonAnnuler).setOnClickListener { d.dismiss() }
        d.show()
    }

    private fun showDialogAddConsultation() {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_add_consultation, null)
        val d = AlertDialog.Builder(this).setView(v).create()

        v.findViewById<Button>(R.id.buttonAjouter).setOnClickListener {
            val date = v.findViewById<EditText>(R.id.editTextDate).text.toString()
            val heure = v.findViewById<EditText>(R.id.editTextHeure).text.toString()

            CoroutineScope(Dispatchers.IO).launch {
                val cons = Consultation().apply {
                    doctorId = this@ConsultationsActivity.doctorId
                    dateStr = date
                    timeStr = heure
                }

                val rep = envoyerRequete(RequeteADD_CONSULTATION(cons)) as? ReponseADD_CONSULTATION

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ConsultationsActivity, rep?.getMessage(), Toast.LENGTH_SHORT).show()
                    if (rep?.isSucces() == true) chargerConsultations()
                }
            }
            d.dismiss()
        }

        v.findViewById<Button>(R.id.buttonAnnuler).setOnClickListener { d.dismiss() }
        d.show()
    }

    private fun showDialogSearch() {
        val v = LayoutInflater.from(this).inflate(R.layout.dialog_search_patient, null)
        val d = AlertDialog.Builder(this).setView(v).create()

        v.findViewById<Button>(R.id.buttonRechercher).setOnClickListener {
            val nom = v.findViewById<EditText>(R.id.editTextNom).text.toString()
            val prenom = v.findViewById<EditText>(R.id.editTextPrenom).text.toString()
            val dateDebut = v.findViewById<EditText>(R.id.editTextDateDebut).text.toString()
            val dateFin = v.findViewById<EditText>(R.id.editTextDateFin).text.toString()


            CoroutineScope(Dispatchers.IO).launch {
                val vm = ConsultationSearchVM().apply {
                    doctorId = this@ConsultationsActivity.doctorId

                    if (nom.isNotBlank()) {
                        patientLastName = nom
                    }
                    if (prenom.isNotBlank()) {
                        patientFirstName = prenom
                    }
                    if (dateDebut.isNotBlank()) {
                        dateMinStr = dateDebut
                    }
                    if (dateFin.isNotBlank()) {
                        dateMaxStr = dateFin
                    }
                }

                val rep = envoyerRequete(RequeteSEARCH_CONSULTATIONS(vm)) as? ReponseSEARCH_CONSULTATIONS

                consultations.clear()
                rep?.getConsultations()?.forEach {
                    consultations.add(
                        ConsultationData(
                            it.id ?: -1,
                            "${it.patientLastName ?: ""} ${it.patientFirstName ?: ""}",
                            it.reason ?: "",
                            it.dateStr ?: it.date?.toString() ?: "",
                            it.timeStr ?: it.time?.toString()?.substring(0,5) ?: "",
                            it.patientId != null
                        )
                    )
                }

                withContext(Dispatchers.Main) {
                    afficherConsultations()
                }
            }
            d.dismiss()
        }

        v.findViewById<Button>(R.id.buttonAnnuler).setOnClickListener { d.dismiss() }
        d.show()
    }

    private fun logout() {
        CoroutineScope(Dispatchers.IO).launch {
            envoyerRequete(RequeteLOGOUT(login))
            withContext(Dispatchers.Main) {
                startActivity(Intent(this@ConsultationsActivity, MainActivity::class.java))
                finish()
            }
        }
    }
}
