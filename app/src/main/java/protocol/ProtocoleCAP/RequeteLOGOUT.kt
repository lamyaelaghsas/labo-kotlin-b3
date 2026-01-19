package protocol.ProtocoleCAP

import ServeurGeneriqueTCP.Requete
import java.io.Serializable

class RequeteLOGOUT : Requete, Serializable
{
    companion object
    {
        private const val serialVersionUID: Long = 1L
    }

    var login: String? = null

    constructor()

    constructor(l: String) {
        login = l
    }
}