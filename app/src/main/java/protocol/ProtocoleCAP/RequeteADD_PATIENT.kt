package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Requete
import model.entity.Patient
import java.io.Serializable

class RequeteADD_PATIENT : Requete, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val patient: Patient

    constructor(p: Patient) {
        patient = p
    }

    fun getPatient(): Patient = patient
}