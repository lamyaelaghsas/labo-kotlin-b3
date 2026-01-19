package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Reponse
import java.io.Serializable

class ReponseADD_PATIENT : Reponse, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val succes: Boolean
    private val message: String
    private val patientId: Int?

    constructor(s: Boolean, m: String, id: Int?) {
        succes = s
        message = m
        patientId = id
    }

    fun isSucces(): Boolean = succes
    fun getMessage(): String = message
    fun getPatientId(): Int? = patientId
}