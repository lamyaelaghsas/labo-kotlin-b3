package com.example.labokotlin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import protocol.ProtocoleCAP.RequeteLOGIN
import protocol.ProtocoleCAP.ReponseLOGIN
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.net.Socket

class MainActivity : AppCompatActivity() {

    private lateinit var editTextLogin: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var buttonLogin: Button
    private val serverHost = "10.0.2.2"
    private val serverPort = 50002


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextLogin = findViewById(R.id.editTextLogin)
        editTextPassword = findViewById(R.id.editTextPassword)
        buttonLogin = findViewById(R.id.buttonLogin)

        buttonLogin.setOnClickListener {
            val login = editTextLogin.text.toString()
            val password = editTextPassword.text.toString()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            } else {
                loginToServer(login, password)
            }
        }
    }

    private fun loginToServer(login: String, password: String) {
        CoroutineScope(Dispatchers.IO).launch {
            var socket: Socket? = null
            var oos: ObjectOutputStream? = null
            var ois: ObjectInputStream? = null

            try {

                socket = Socket(serverHost, serverPort)
                val requete = RequeteLOGIN(login, password)
                oos = ObjectOutputStream(socket.getOutputStream())
                ois = ObjectInputStream(socket.getInputStream())
                oos.writeObject(requete)
                val reponse = ois.readObject() as ReponseLOGIN

                withContext(Dispatchers.Main) {
                    if (reponse.isValide())
                    {
                        Toast.makeText(this@MainActivity, "Connexion réussie !", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@MainActivity, ConsultationsActivity::class.java)
                        intent.putExtra("doctorId", reponse.getDoctorId())
                        intent.putExtra("login", login)
                        startActivity(intent)
                    }
                    else
                    {
                        Toast.makeText(this@MainActivity, "Login ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
                }
            } finally {
                try {
                    ois?.close()
                    oos?.close()
                    socket?.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}