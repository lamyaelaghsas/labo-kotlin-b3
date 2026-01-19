package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Reponse
import java.io.Serializable

class ReponseUPDATE_CONSULTATION : Reponse, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    private val succes: Boolean
    private val message: String

    constructor(s: Boolean, m: String) {
        succes = s
        message = m
    }

    fun isSucces(): Boolean = succes
    fun getMessage(): String = message
}