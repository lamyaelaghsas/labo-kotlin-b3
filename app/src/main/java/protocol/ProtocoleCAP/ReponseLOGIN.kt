package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Reponse
import java.io.Serializable

class ReponseLOGIN : Reponse, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private var valide: Boolean
    private var doctorId: Int

    constructor(v: Boolean, docId: Int) {
        valide = v
        doctorId = docId
    }

    fun isValide(): Boolean {
        return valide
    }

    fun getDoctorId(): Int {
        return doctorId
    }
}